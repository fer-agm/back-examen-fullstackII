package cl.levelup.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boleta")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Boleta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** AAAAMMDD + correlativo del día (ej: 2026111901). */
    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String clienteNombre;
    private String clienteApellidos;
    private String clienteCorreo;

    private String calle;
    private String departamento;
    private String region;
    private String comuna;
    @Column(length = 500)
    private String indicaciones;

    private int subtotal;
    private int descuento;
    private int impuesto;
    private int total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoBoleta estado;

    @Builder.Default
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleBoleta> detalles = new ArrayList<>();
}
