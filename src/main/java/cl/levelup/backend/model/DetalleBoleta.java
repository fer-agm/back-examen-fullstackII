package cl.levelup.backend.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "detalle_boleta")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetalleBoleta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "boleta_id")
    private Boleta boleta;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    // Copia del producto al momento de la compra
    private String codigoProducto;
    private String nombreProducto;
    private String imagen;
    @Column(precision = 12, scale = 2)
    private BigDecimal precioUnitario;
    private int cantidad;
}
