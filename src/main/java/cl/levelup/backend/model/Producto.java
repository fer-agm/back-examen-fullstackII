package cl.levelup.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    /** Opcional (máx. 500). */
    @Column(length = 500)
    private String descripcion;

    @Column(length = 150)
    private String origen;

    /** 0 = producto FREE. Admite decimales. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    /** Si es menor al precio normal, el producto está en oferta. */
    @Column(precision = 12, scale = 2)
    private BigDecimal precioOferta;

    @Column(nullable = false)
    private int stock;

    /** Umbral de alerta de stock crítico (opcional; si es null se usa 5). */
    private Integer stockCritico;

    @Column(length = 150)
    private String imagen;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public BigDecimal precioEfectivo() {
        return (precioOferta != null && precioOferta.signum() > 0 && precioOferta.compareTo(precio) < 0) ? precioOferta : precio;
    }
}
