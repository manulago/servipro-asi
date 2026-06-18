package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.*;
import es.udc.asi.servipro_rest.model.exception.InstanceNotFoundException;
import es.udc.asi.servipro_rest.model.exception.UnauthorizedException;
import es.udc.asi.servipro_rest.model.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class RequestService {

    @Autowired private ServicioDao servicioDao;
    @Autowired private UsuarioDao usuarioDao;
    @Autowired private PerfilProfesionalDao perfilDao;
    @Autowired private FacturaDao facturaDao;
    @Autowired private MailService mailService;
    @Autowired private NotificacionService notificacionService;

    @Value("${app.pdf-service.url}")
    private String pdfServiceUrl;

    public Servicio createRequest(Long clienteId, Long profesionalId, String descripcion, LocalDateTime fechaPropuesta)
            throws InstanceNotFoundException {

        Usuario cliente = usuarioDao.findById(clienteId)
            .orElseThrow(() -> new InstanceNotFoundException("Usuario", clienteId));
        PerfilProfesional profesional = perfilDao.findById(profesionalId)
            .orElseThrow(() -> new InstanceNotFoundException("PerfilProfesional", profesionalId));

        Servicio servicio = new Servicio();
        servicio.setCliente(cliente);
        servicio.setProfesional(profesional);
        servicio.setDescripcion(descripcion);
        servicio.setFechaPropuesta(fechaPropuesta);
        servicio.setEstado(Servicio.Estado.PENDIENTE);
        
        Servicio saved = servicioDao.save(servicio);
        
        notificacionService.crearNotificacion(profesional.getUsuario(), 
            "Has recibido una nueva solicitud de servicio de " + cliente.getNombre(), 
            "/dashboard");

        try {
            mailService.sendServiceNotification(saved, "Nueva solicitud de servicio", "Has recibido una solicitud para un nuevo servicio.");
        } catch (Exception e) {
            System.err.println("Warning: Service request notification email failed: " + e.getMessage());
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public Servicio findById(Long id) throws InstanceNotFoundException {
        return servicioDao.findById(id)
            .orElseThrow(() -> new InstanceNotFoundException("Servicio", id));
    }

    @Transactional(readOnly = true)
    public List<Servicio> findAll() {
        return servicioDao.findAll();
    }

    @Transactional(readOnly = true)
    public List<Servicio> findByCliente(Long clienteId) {
        return servicioDao.findByClienteIdOrderByFechaPropuestaDesc(clienteId);
    }

    @Transactional(readOnly = true)
    public List<Servicio> findByProfesional(Long usuarioId) throws InstanceNotFoundException {
        PerfilProfesional perfil = perfilDao.findByUsuarioId(usuarioId)
            .orElseThrow(() -> new InstanceNotFoundException("PerfilProfesional", usuarioId));
        return servicioDao.findByProfesionalIdOrderByFechaPropuestaDesc(perfil.getId());
    }

    /** Professional accepts a pending service */
    public Servicio accept(Long servicioId, Long usuarioId) throws InstanceNotFoundException, UnauthorizedException {
        Servicio servicio = findById(servicioId);
        assertProfesionalOwns(servicio, usuarioId);
        assertEstado(servicio, Servicio.Estado.PENDIENTE);
        servicio.setEstado(Servicio.Estado.EN_CURSO);
        servicio.setFechaInicio(LocalDateTime.now());
        Servicio saved = servicioDao.save(servicio);
        
        notificacionService.crearNotificacion(saved.getCliente(), 
            "Tu solicitud de servicio ha sido aceptada por el profesional.", 
            "/dashboard");

        try {
            mailService.sendServiceNotification(saved, "Servicio Aceptado", "El profesional ha aceptado tu solicitud de servicio. El servicio está en curso.");
        } catch (Exception e) {
            System.err.println("Warning: Accept notification email failed: " + e.getMessage());
        }
        return saved;
    }

    /** Professional rejects a pending service */
    public Servicio reject(Long servicioId, Long usuarioId) throws InstanceNotFoundException, UnauthorizedException {
        Servicio servicio = findById(servicioId);
        assertProfesionalOwns(servicio, usuarioId);
        assertEstado(servicio, Servicio.Estado.PENDIENTE);
        servicio.setEstado(Servicio.Estado.RECHAZADO);
        Servicio saved = servicioDao.save(servicio);
        
        notificacionService.crearNotificacion(saved.getCliente(), 
            "Tu solicitud de servicio ha sido rechazada por el profesional.", 
            "/dashboard");

        try {
            mailService.sendServiceNotification(saved, "Servicio Rechazado", "El profesional ha rechazado tu solicitud de servicio.");
        } catch (Exception e) {
            System.err.println("Warning: Reject notification email failed: " + e.getMessage());
        }
        return saved;
    }

    /** Professional marks service as completed – triggers PDF generation */
    public Servicio complete(Long servicioId, Long usuarioId, double horasTrabajadas) throws InstanceNotFoundException, UnauthorizedException {
        Servicio servicio = findById(servicioId);
        assertProfesionalOwns(servicio, usuarioId);
        assertEstado(servicio, Servicio.Estado.EN_CURSO);
        servicio.setEstado(Servicio.Estado.FINALIZADO);
        servicio.setFechaFin(LocalDateTime.now());
        servicio = servicioDao.save(servicio);

        notificacionService.crearNotificacion(servicio.getCliente(), 
            "El profesional ha marcado el servicio como finalizado.", 
            "/dashboard");

        // Call PDF microservice
        triggerPdfGeneration(servicio, horasTrabajadas, false);

        return servicioDao.save(servicio);
    }

    @Transactional
    public Servicio pay(Long id, Long clienteId) throws InstanceNotFoundException, UnauthorizedException {
        Servicio s = findById(id);
        if (!s.getCliente().getId().equals(clienteId)) {
            throw new UnauthorizedException("Solo el cliente puede pagar este servicio");
        }
        if (!Servicio.Estado.FINALIZADO.equals(s.getEstado()) || s.getFactura() == null) {
            throw new IllegalStateException("El servicio no está finalizado o no tiene factura");
        }
        if (s.getFactura().getPagado()) {
            throw new IllegalStateException("El servicio ya ha sido pagado");
        }
        
        s.getFactura().setPagado(true);
        
        // Calcular horas trabajadas a partir del coste total y tarifa para regenerar pdf
        double tarifa = s.getProfesional().getTarifaHora().doubleValue();
        double horas = (tarifa > 0) ? s.getFactura().getCosteTotal() / tarifa : 1.0;
        
        triggerPdfGeneration(s, horas, true);
        
        facturaDao.save(s.getFactura());
        
        notificacionService.crearNotificacion(s.getProfesional().getUsuario(), 
            "El cliente " + s.getCliente().getNombre() + " ha pagado la factura de tu servicio.", 
            "/dashboard");
            
        return servicioDao.save(s);
    }

    /** Client or professional cancels the service */
    public Servicio cancel(Long servicioId, Long usuarioId) throws InstanceNotFoundException, UnauthorizedException {
        Servicio servicio = findById(servicioId);
        boolean isCliente = servicio.getCliente().getId().equals(usuarioId);
        boolean isProfesional = servicio.getProfesional().getUsuario().getId().equals(usuarioId);
        if (!isCliente && !isProfesional) {
            throw new UnauthorizedException("No tienes permiso para cancelar este servicio");
        }
        if (servicio.getEstado() == Servicio.Estado.FINALIZADO ||
            servicio.getEstado() == Servicio.Estado.RECHAZADO ||
            servicio.getEstado() == Servicio.Estado.CANCELADO) {
            throw new IllegalStateException("No se puede cancelar un servicio en estado " + servicio.getEstado());
        }
        servicio.setEstado(Servicio.Estado.CANCELADO);
        Servicio saved = servicioDao.save(servicio);
        try {
            mailService.sendServiceNotification(saved, "Servicio Cancelado", "El servicio ha sido cancelado.");
        } catch (Exception e) {
            System.err.println("Warning: Cancel notification email failed: " + e.getMessage());
        }
        return saved;
    }

    private void assertProfesionalOwns(Servicio servicio, Long usuarioId) throws UnauthorizedException {
        if (!servicio.getProfesional().getUsuario().getId().equals(usuarioId)) {
            throw new UnauthorizedException("Solo el profesional asignado puede gestionar este servicio");
        }
    }

    private void assertEstado(Servicio servicio, Servicio.Estado esperado) {
        if (servicio.getEstado() != esperado) {
            throw new IllegalStateException(
                "El servicio debe estar en estado " + esperado + " pero está en " + servicio.getEstado());
        }
    }

    private void triggerPdfGeneration(Servicio servicio, double horasTrabajadas, boolean pagado) {
        try {
            double tarifaHora = servicio.getProfesional().getTarifaHora() != null ?
                servicio.getProfesional().getTarifaHora().doubleValue() : 0.0;
            double costeTotal = tarifaHora * horasTrabajadas;

            WebClient client = WebClient.create(pdfServiceUrl);
            Map<String, Object> body = Map.of(
                "servicioId", servicio.getId(),
                "cliente", servicio.getCliente().getNombre(),
                "profesional", servicio.getProfesional().getUsuario().getNombre(),
                "descripcion", servicio.getDescripcion() != null ? servicio.getDescripcion() : "",
                "fecha", servicio.getFechaFin().toString(),
                "horasTrabajadas", horasTrabajadas,
                "tarifaHora", tarifaHora,
                "costeTotal", costeTotal,
                "pagado", pagado
            );
            Map<?, ?> responseMap = client.post()
                .uri("/generate")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

            String pdfUrl = responseMap != null ? (String) responseMap.get("url") : null;

            Factura factura = servicio.getFactura();
            if (factura == null) {
                factura = new Factura();
                factura.setServicio(servicio);
            }
            factura.setRutaPdf(pdfUrl);
            factura.setCosteTotal((float) costeTotal);
            factura.setPagado(pagado);
            Factura savedFactura = facturaDao.save(factura);
            servicio.setFactura(savedFactura);

            try {
                if (!pagado) {
                    mailService.sendInvoiceEmail(servicio, pdfUrl);
                }
            } catch (Exception e) {
                System.err.println("Warning: Invoice email dispatch failed: " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Warning: PDF generation failed for servicio " + servicio.getId() + ": " + e.getMessage());
        }
    }
}
