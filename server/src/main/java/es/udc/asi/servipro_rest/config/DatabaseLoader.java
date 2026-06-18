package es.udc.asi.servipro_rest.config;

import es.udc.asi.servipro_rest.model.domain.Categoria;
import es.udc.asi.servipro_rest.model.domain.Usuario;
import es.udc.asi.servipro_rest.model.repository.CategoriaDao;
import es.udc.asi.servipro_rest.model.repository.UsuarioDao;
import es.udc.asi.servipro_rest.model.repository.ServicioDao;
import es.udc.asi.servipro_rest.model.repository.ResenaDao;
import es.udc.asi.servipro_rest.model.domain.Servicio;
import es.udc.asi.servipro_rest.model.domain.Resena;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DatabaseLoader implements CommandLineRunner {

    @Autowired private CategoriaDao categoriaDao;
    @Autowired private UsuarioDao usuarioDao;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ServicioDao servicioDao;
    @Autowired private ResenaDao resenaDao;

    private static final List<String[]> CATEGORIAS = List.of(
        new String[]{"Fontanería", "Instalación y reparación de tuberías, grifos y sistemas de agua"},
        new String[]{"Electricidad", "Instalación y mantenimiento de sistemas eléctricos"},
        new String[]{"Informática", "Reparación de equipos, redes y soporte técnico"},
        new String[]{"Carpintería", "Muebles, puertas, ventanas y trabajos en madera"},
        new String[]{"Pintura", "Pintura de interiores y exteriores"},
        new String[]{"Mudanzas", "Transporte y traslado de enseres"},
        new String[]{"Jardinería", "Mantenimiento y diseño de jardines y zonas verdes"},
        new String[]{"Limpieza", "Servicios de limpieza doméstica y de oficinas"},
        new String[]{"Clases particulares", "Apoyo educativo en diversas materias"},
        new String[]{"Climatización", "Instalación y mantenimiento de aires acondicionados y calefacción"}
    );

    @Override
    public void run(String... args) {
        // Seed categories
        CATEGORIAS.forEach(c -> {
            if (!categoriaDao.existsByNombre(c[0])) {
                categoriaDao.save(new Categoria(c[0], c[1]));
            }
        });

        // Seed default admin
        if (!usuarioDao.existsByEmail("admin@servipro.es")) {
            Usuario admin = new Usuario(
                "Administrador ServiPro",
                "admin@servipro.es",
                passwordEncoder.encode("Admin1234!"),
                Usuario.Rol.ADMIN
            );
            usuarioDao.save(admin);
        }

        // Seed default client
        if (!usuarioDao.existsByEmail("cliente@servipro.es")) {
            Usuario client = new Usuario(
                "Cliente Test",
                "cliente@servipro.es",
                passwordEncoder.encode("password123"),
                Usuario.Rol.CLIENTE
            );
            client.setTelefono("+34 655 443 322");
            usuarioDao.save(client);
        }

        // Seed professionals helper
        seedProfessional("Carlos Fontanero", "carlos@servipro.es", "password123", "Fontanería",
            "Servicios de fontanería general. Desatascos, reparación de tuberías y fugas de agua. Rápido y económico.",
            28.00, "Plaza de Pontevedra, A Coruña", 43.3683, -8.4069);

        seedProfessional("Pedro Fontanería Rápida", "pedro@servipro.es", "password123", "Fontanería",
            "Especialista en instalación de sanitarios, grifería, termos eléctricos y calefacción. Urgencias 24h.",
            32.50, "Cuatro Caminos, A Coruña", 43.3562, -8.4038);

        seedProfessional("Juan Electricista", "juan@servipro.es", "password123", "Electricidad",
            "Instalaciones eléctricas residenciales y comerciales. Boletines, resolución de apagones y reformas eléctricas.",
            30.00, "Los Mallos, A Coruña", 43.3535, -8.4115);

        seedProfessional("Elena Voltios", "elena@servipro.es", "password123", "Electricidad",
            "Ingeniera técnica eléctrica. Automatismos, cuadros eléctricos complejos, iluminación LED y ahorro energético.",
            35.00, "Matogrande, A Coruña", 43.3458, -8.3970);

        seedProfessional("Sonia Tech", "sonia@servipro.es", "password123", "Informática",
            "Soporte informático para particulares y empresas. Eliminación de virus, reinstalación de sistemas y redes Wifi.",
            40.00, "Riazor, A Coruña", 43.3695, -8.4150);

        seedProfessional("Miguel Sistemas", "miguel@servipro.es", "password123", "Informática",
            "Desarrollador y administrador de sistemas. Configuración de servidores, copias de seguridad en la nube y seguridad.",
            45.00, "Cantón Grande, A Coruña", 43.3688, -8.4011);

        seedProfessional("Pinturas Hércules", "hercules@servipro.es", "password123", "Pintura",
            "Pintor profesional de interiores y fachadas. Alisado de paredes, gotelé y colocación de papel pintado.",
            22.00, "Torre de Hércules, A Coruña", 43.3858, -8.4065);

        seedProfessional("Ana Pincelada", "ana@servipro.es", "password123", "Pintura",
            "Pintura decorativa y creativa. Habitaciones infantiles, murales, y lacado de puertas y armarios a domicilio.",
            25.00, "Ciudad Vieja, A Coruña", 43.3718, -8.3932);

        seedProfessional("Manuel Lago Tielas", "manuel@servipro.es", "password123", "Jardinería",
            "Mantenimiento integral de jardines. Poda de setos, césped, sistemas de riego automático y control de plagas.",
            20.00, "Parque de Santa Margarita, A Coruña", 43.3610, -8.4120);

        seedProfessional("Lucía Limpieza", "lucia@servipro.es", "password123", "Limpieza",
            "Servicio de limpieza y plancha para hogares, oficinas y locales comerciales. Responsabilidad y máxima confianza.",
            15.00, "Os Castros, A Coruña", 43.3524, -8.3892);

        seedProfessional("Roberto Academia", "roberto@servipro.es", "password123", "Clases particulares",
            "Clases de apoyo de Matemáticas, Física y Química para ESO, Bachillerato y preparación de Selectividad.",
            18.00, "Elviña, A Coruña", 43.3392, -8.4102);

        seedProfessional("Carpintería López", "lopez@servipro.es", "password123", "Carpintería",
            "Especialistas en muebles a medida, armarios empotrados, puertas y reparación de suelos de madera.",
            28.50, "Sagrada Familia, A Coruña", 43.3601, -8.4172);

        seedProfessional("Clima Norte", "clima@servipro.es", "password123", "Climatización",
            "Instalación y mantenimiento de aire acondicionado, bombas de calor y calderas. Presupuestos sin compromiso.",
            38.00, "Novo Mesoiro, A Coruña", 43.3156, -8.4239);

        seedProfessional("Mudanzas Rápidas", "mudanzas@servipro.es", "password123", "Mudanzas",
            "Portes económicos, montaje y desmontaje de muebles, elevador por fachada. Máximo cuidado de sus enseres.",
            45.00, "Bens, A Coruña", 43.3678, -8.4350);

        seedProfessional("Fontanería Urgente 24h", "urgencias@servipro.es", "password123", "Fontanería",
            "Servicio ininterrumpido 24 horas. Roturas, atascos severos y averías urgentes en toda el área metropolitana.",
            60.00, "Eirís, A Coruña", 43.3385, -8.3912);

        seedProfessional("Limpiezas Coruña", "limpiezas@servipro.es", "password123", "Limpieza",
            "Equipos profesionales de limpieza para fin de obra, locales comerciales y comunidades de vecinos.",
            16.50, "O Ventorrillo, A Coruña", 43.3615, -8.4215);

        seedProfessional("Jardines del Pasatiempo", "pasatiempo@servipro.es", "password123", "Jardinería",
            "Diseño paisajístico, plantación de frutales, sistemas de riego e iluminación de exteriores.",
            24.00, "Betanzos, A Coruña", 43.2825, -8.2111);

        // Additional 10 professionals
        seedProfessional("Electricidad Avanzada", "avanzada@servipro.es", "password123", "Electricidad",
            "Mantenimiento de redes de alta y baja tensión, domótica, certificación de instalaciones.",
            40.00, "Arteixo, A Coruña", 43.3039, -8.5083);

        seedProfessional("Clínica del Ordenador", "clinica@servipro.es", "password123", "Informática",
            "Reparación de hardware y software para Mac y PC. Recuperación de datos de discos duros.",
            35.00, "Ronda de Nelle, A Coruña", 43.3631, -8.4110);

        seedProfessional("Servicios Limpieza Eco", "eco@servipro.es", "password123", "Limpieza",
            "Uso de productos ecológicos y seguros. Limpieza profunda con máquinas de vapor.",
            18.00, "Culleredo, A Coruña", 43.2872, -8.3888);

        seedProfessional("Clases Inglés Nativo", "ingles@servipro.es", "password123", "Clases particulares",
            "Profesor nativo con experiencia. Preparación de exámenes oficiales de Cambridge y Trinity.",
            22.00, "Plaza de Lugo, A Coruña", 43.3664, -8.4055);

        seedProfessional("Fontanería Océano", "oceano@servipro.es", "password123", "Fontanería",
            "Especialistas en sistemas de purificación de agua, descalcificadores y osmosis inversa.",
            35.00, "O Burgo, Culleredo", 43.3150, -8.3650);

        seedProfessional("Pinturas Galaicas", "galaicas@servipro.es", "password123", "Pintura",
            "Pintura epoxi para garajes, impermeabilización de terrazas, y trabajos verticales.",
            28.00, "Sada, A Coruña", 43.3619, -8.2575);

        seedProfessional("Clima Ideal", "climaideal@servipro.es", "password123", "Climatización",
            "Expertos en suelo radiante y aerotermia. Calidad y eficiencia garantizadas.",
            45.00, "Oleiros, A Coruña", 43.3325, -8.3158);

        seedProfessional("Mudanzas Seguras", "mudanzasseguras@servipro.es", "password123", "Mudanzas",
            "Transporte de muebles frágiles, pianos, y embalaje profesional. Rutas nacionales.",
            55.00, "Polígono Pocomaco, A Coruña", 43.3283, -8.4208);

        seedProfessional("Carpintería del Noroeste", "noroeste@servipro.es", "password123", "Carpintería",
            "Restauración de muebles antiguos, talla en madera, y diseño de interiores.",
            30.00, "Cambre, A Coruña", 43.2922, -8.3444);

        seedProfessional("Jardinería Atlántica", "atlantica@servipro.es", "password123", "Jardinería",
            "Creación de huertos urbanos, muros verdes, y jardines sostenibles de bajo consumo de agua.",
            26.00, "Miño, A Coruña", 43.3481, -8.2047);
    }

    @Autowired private es.udc.asi.servipro_rest.model.repository.PerfilProfesionalDao perfilDao;

    private void seedProfessional(String nombre, String email, String pass, String catName, String desc,
                                  double tarifa, String dir, double lat, double lng) {
        if (!usuarioDao.existsByEmail(email)) {
            Usuario u = new Usuario(nombre, email, passwordEncoder.encode(pass), Usuario.Rol.PROFESIONAL);
            u.setTelefono("+34 600 000 " + (100 + (int)(Math.random() * 899)));
            u = usuarioDao.save(u);

            Categoria cat = categoriaDao.findByNombre(catName)
                .orElseThrow(() -> new IllegalStateException("Categoría no encontrada: " + catName));

            es.udc.asi.servipro_rest.model.domain.PerfilProfesional p = new es.udc.asi.servipro_rest.model.domain.PerfilProfesional();
            p.setUsuario(u);
            p.setCategoria(cat);
            p.setDescripcion(desc);
            p.setTarifaHora(java.math.BigDecimal.valueOf(tarifa));
            p.setDireccion(dir);
            p.setLatitud(lat);
            p.setLongitud(lng);
            p.setActivo(true);
            p = perfilDao.save(p);

            // Create 3 fake finished services and reviews to generate ratings
            Usuario client = usuarioDao.findByEmail("cliente@servipro.es").orElse(null);
            if (client != null) {
                for (int i = 1; i <= 3; i++) {
                    Servicio s = new Servicio();
                    s.setCliente(client);
                    s.setProfesional(p);
                    s.setDescripcion("Servicio de prueba " + i + " para " + nombre);
                    s.setFechaPropuesta(LocalDateTime.now().minusDays(10 + i));
                    s.setFechaInicio(LocalDateTime.now().minusDays(5 + i));
                    s.setFechaFin(LocalDateTime.now().minusDays(1 + i));
                    s.setEstado(Servicio.Estado.FINALIZADO);
                    s = servicioDao.save(s);

                    Resena r = new Resena();
                    r.setServicio(s);
                    r.setPerfil(p);
                    r.setAutor(client);
                    r.setPuntuacion(3 + (int)(Math.random() * 3)); // 3, 4 or 5 stars
                    r.setComentario("Reseña de prueba " + i + ". Trabajo realizado correctamente.");
                    resenaDao.save(r);
                }
            }
        }
    }
}
