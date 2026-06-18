package es.udc.asi.servipro_rest.model.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resenas")
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "servicio_id", nullable = false, unique = true)
    private Servicio servicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_id", nullable = false)
    private PerfilProfesional perfil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(nullable = false)
    private int puntuacion; // 1-5

    @Column(length = 1000)
    private String comentario;

    @Column(length = 1000)
    private String respuestaProfesional;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(length = 20)
    private String estadoModeracion = "APROBADO";

    public Resena() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }

    public PerfilProfesional getPerfil() { return perfil; }
    public void setPerfil(PerfilProfesional perfil) { this.perfil = perfil; }

    public Usuario getAutor() { return autor; }
    public void setAutor(Usuario autor) { this.autor = autor; }

    public int getPuntuacion() { return puntuacion; }
    public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public String getRespuestaProfesional() { return respuestaProfesional; }
    public void setRespuestaProfesional(String respuestaProfesional) { this.respuestaProfesional = respuestaProfesional; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getEstadoModeracion() { return estadoModeracion; }
    public void setEstadoModeracion(String estadoModeracion) { this.estadoModeracion = estadoModeracion; }
}
