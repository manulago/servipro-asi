package es.udc.asi.servipro_rest.model.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "perfiles_profesionales")
public class PerfilProfesional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(length = 1000)
    private String descripcion;

    @Column(precision = 8, scale = 2)
    private BigDecimal tarifaHora;

    @Column(length = 300)
    private String direccion;

    private Double latitud;
    private Double longitud;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "profesional", cascade = CascadeType.ALL)
    private List<Servicio> servicios = new ArrayList<>();

    @OneToMany(mappedBy = "perfil", cascade = CascadeType.ALL)
    private List<Resena> resenas = new ArrayList<>();

    public PerfilProfesional() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getTarifaHora() { return tarifaHora; }
    public void setTarifaHora(BigDecimal tarifaHora) { this.tarifaHora = tarifaHora; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }

    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public List<Servicio> getServicios() { return servicios; }
    public List<Resena> getResenas() { return resenas; }

    public double getValoracionMedia() {
        if (resenas == null || resenas.isEmpty()) return 0;
        return resenas.stream()
            .mapToInt(Resena::getPuntuacion)
            .average()
            .orElse(0);
    }
}
