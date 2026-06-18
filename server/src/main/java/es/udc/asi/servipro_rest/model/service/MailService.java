package es.udc.asi.servipro_rest.model.service;

import es.udc.asi.servipro_rest.model.domain.Servicio;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;
import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@servipro.es}")
    private String fromEmail;

    @Value("${app.pdf-service.url:http://localhost:3001}")
    private String pdfServiceUrl;

    public void sendWelcomeEmail(Usuario usuario) {
        String subject = "¡Bienvenido a ServiPro, " + usuario.getNombre() + "!";
        String htmlContent = "<h2>¡Te damos la bienvenida a ServiPro!</h2>"
            + "<p>Tu cuenta ha sido creada con éxito.</p>"
            + "<ul>"
            + "  <li><strong>Nombre:</strong> " + usuario.getNombre() + "</li>"
            + "  <li><strong>Email:</strong> " + usuario.getEmail() + "</li>"
            + "  <li><strong>Rol:</strong> " + usuario.getRol() + "</li>"
            + "</ul>"
            + "<p>Ya puedes empezar a contratar o publicar servicios profesionales.</p>"
            + "<br><p>Atentamente,<br>El equipo de ServiPro</p>";

        sendEmail(usuario.getEmail(), subject, htmlContent, null);
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        String subject = "Recuperación de contraseña - ServiPro";
        // En frontend tendremos una vista para resetear /reset-password?token=
        String resetLink = "http://localhost:3030/reset-password?token=" + token;
        String htmlContent = "<h2>Recuperación de contraseña</h2>"
            + "<p>Has solicitado restablecer tu contraseña en ServiPro.</p>"
            + "<p>Haz clic en el siguiente enlace para crear una nueva contraseña. El enlace expirará en 1 hora.</p>"
            + "<p><a href='" + resetLink + "'>Restablecer Contraseña</a></p>"
            + "<br><p>Si no has solicitado este cambio, ignora este correo.</p>"
            + "<br><p>Atentamente,<br>El equipo de ServiPro</p>";

        sendEmail(toEmail, subject, htmlContent, null);
    }

    public void sendServiceNotification(Servicio servicio, String subject, String messageText) {
        String clienteEmail = servicio.getCliente().getEmail();
        String profEmail = servicio.getProfesional().getUsuario().getEmail();

        String htmlContent = "<h2>Notificación de Servicio #" + servicio.getId() + "</h2>"
            + "<p>" + messageText + "</p>"
            + "<ul>"
            + "  <li><strong>Descripción:</strong> " + servicio.getDescripcion() + "</li>"
            + "  <li><strong>Cliente:</strong> " + servicio.getCliente().getNombre() + "</li>"
            + "  <li><strong>Profesional:</strong> " + servicio.getProfesional().getUsuario().getNombre() + "</li>"
            + "  <li><strong>Estado actual:</strong> " + servicio.getEstado() + "</li>"
            + "</ul>"
            + "<br><p>Atentamente,<br>El equipo de ServiPro</p>";

        // Send to both client and professional
        sendEmail(clienteEmail, subject, htmlContent, null);
        sendEmail(profEmail, subject, htmlContent, null);
    }

    public void sendInvoiceEmail(Servicio servicio, String pdfRelativePath) {
        String subject = "Factura de tu servicio ServiPro #" + servicio.getId();
        String pdfLinkHtml = (pdfRelativePath != null)
            ? "<p><a href='http://localhost:3020" + pdfRelativePath + "'>Descargar Factura PDF</a></p>"
            : "";
        String htmlContent = "<h2>Tu servicio ha finalizado con éxito</h2>"
            + "<p>Tu factura está disponible en la plataforma ServiPro.</p>"
            + "<ul>"
            + "  <li><strong>Servicio:</strong> " + servicio.getDescripcion() + "</li>"
            + "  <li><strong>Profesional:</strong> " + servicio.getProfesional().getUsuario().getNombre() + "</li>"
            + "  <li><strong>Total tarifa:</strong> " + servicio.getProfesional().getTarifaHora() + " €/h</li>"
            + "</ul>"
            + pdfLinkHtml
            + "<p>Gracias por confiar en ServiPro.</p>";

        sendEmail(servicio.getCliente().getEmail(), subject, htmlContent, null);
        sendEmail(servicio.getProfesional().getUsuario().getEmail(), subject, htmlContent, null);
    }

    private void sendEmail(String to, String subject, String htmlContent, File attachment) {
        log.info("------------------------------------------------------------");
        log.info("SIMULATING EMAIL SENDING:");
        log.info("TO: {}", to);
        log.info("FROM: {}", fromEmail);
        log.info("SUBJECT: {}", subject);
        log.info("CONTENT: \n{}", htmlContent);
        if (attachment != null) {
            log.info("ATTACHMENT: {}", attachment.getAbsolutePath());
        }
        log.info("------------------------------------------------------------");

        if (mailSender == null) {
            log.info("Real email sender not configured (spring.mail.host missing). Logging email.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            if (attachment != null) {
                helper.addAttachment(attachment.getName(), attachment);
            }

            mailSender.send(message);
            log.info("Email sent successfully to {}", to);
        } catch (Exception e) {
            log.error("Failed to send real email to {}: {}", to, e.getMessage());
        }
    }
}
