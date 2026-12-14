package cl.levelup.backend.service;

import cl.levelup.backend.dto.BoletaDtos.*;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.model.*;
import cl.levelup.backend.repository.BoletaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import cl.levelup.backend.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BoletaService {

    private static final int PUNTOS_POR_COMPRA = 50;

    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PagoService pagos;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos, UsuarioRepository usuarios, PagoService pagos) {
        this.boletas = boletas;
        this.productos = productos;
        this.usuarios = usuarios;
        this.pagos = pagos;
    }

    /**
     * Checkout: los precios se toman SIEMPRE desde la BD (no del cliente), se calculan descuento + IVA,
     * se procesa el pago y, si fue aprobado, se descuenta stock y se suman puntos.
     * Un pago rechazado también genera boleta (estado FALLIDA) y no toca el stock.
     */
    public BoletaDto checkout(String correoUsuario, CheckoutRequest req) {
        Usuario usuario = usuarios.findByCorreoIgnoreCase(correoUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // Se juntan códigos repetidos
        Map<String, Integer> cantidades = new LinkedHashMap<>();
        req.items().forEach(i -> cantidades.merge(i.codigo(), i.cantidad(), Integer::sum));

        Boleta boleta = Boleta.builder()
                .fecha(LocalDateTime.now())
                .usuario(usuario)
                .clienteNombre(req.cliente().nombre().trim())
                .clienteApellidos(req.cliente().apellidos().trim())
                .clienteCorreo(req.cliente().correo().trim())
                .calle(req.direccion().calle().trim())
                .departamento(req.direccion().departamento())
                .region(req.direccion().region())
                .comuna(req.direccion().comuna())
                .indicaciones(req.direccion().indicaciones())
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (var e : cantidades.entrySet()) {
            Producto p = productos.findByCodigo(e.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + e.getKey()));
            if (p.getStock() < e.getValue()) {
                throw new ConflictoException("Stock insuficiente para \"" + p.getNombre() + "\" (disponible: " + p.getStock() + ")");
            }
            BigDecimal precio = p.precioEfectivo();
            subtotal = subtotal.add(precio.multiply(BigDecimal.valueOf(e.getValue())));
            boleta.getDetalles().add(DetalleBoleta.builder()
                    .boleta(boleta).producto(p).codigoProducto(p.getCodigo()).nombreProducto(p.getNombre())
                    .imagen(p.getImagen()).precioUnitario(precio).cantidad(e.getValue()).build());
        }

        var t = CalculadoraTotales.calcular(subtotal.setScale(0, RoundingMode.HALF_UP).intValueExact(), usuario.isDuoc());
        boleta.setSubtotal(t.subtotal());
        boleta.setDescuento(t.descuento());
        boleta.setImpuesto(t.impuesto());
        boleta.setTotal(t.total());
        boleta.setNumero(siguienteNumero());

        boolean aprobado = pagos.procesar(t.total());
        boleta.setEstado(aprobado ? EstadoBoleta.EXITOSA : EstadoBoleta.FALLIDA);

        if (aprobado) {
            boleta.getDetalles().forEach(d -> d.getProducto().setStock(d.getProducto().getStock() - d.getCantidad()));
            usuario.setPuntos(usuario.getPuntos() + PUNTOS_POR_COMPRA);
        }
        return toDto(boletas.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaDto> listar(String correoFiltro) {
        var lista = (correoFiltro == null || correoFiltro.isBlank())
                ? boletas.findAllByOrderByFechaDesc()
                : boletas.findByUsuarioCorreoIgnoreCaseOrderByFechaDesc(correoFiltro.trim());
        return lista.stream().map(BoletaService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaDto> mias(String correo) {
        return boletas.findByUsuarioCorreoIgnoreCaseOrderByFechaDesc(correo).stream().map(BoletaService::toDto).toList();
    }

    /** ADMIN y VENDEDOR ven cualquier boleta; un CLIENTE solo las suyas. */
    @Transactional(readOnly = true)
    public BoletaDto obtener(String numero, String correo, boolean esStaff) {
        Boleta b = boletas.findByNumero(numero).orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada"));
        boolean esDueno = b.getUsuario() != null && b.getUsuario().getCorreo().equalsIgnoreCase(correo);
        if (!esStaff && !esDueno) throw new AccessDeniedException("Boleta de otro usuario");
        return toDto(b);
    }

    private String siguienteNumero() {
        String prefijo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return prefijo + String.format("%02d", boletas.countByNumeroStartingWith(prefijo) + 1);
    }

    static BoletaDto toDto(Boleta b) {
        var items = b.getDetalles().stream().map(d -> new DetalleDto(
                d.getCodigoProducto(), d.getNombreProducto(), d.getImagen(), d.getPrecioUnitario(), d.getCantidad(),
                d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))).toList();
        return new BoletaDto(b.getId(), b.getNumero(), b.getFecha(), b.getEstado().name(),
                b.getUsuario() == null ? null : b.getUsuario().getCorreo(),
                new ClienteDto(b.getClienteNombre(), b.getClienteApellidos(), b.getClienteCorreo()),
                new DireccionDto(b.getCalle(), b.getDepartamento(), b.getRegion(), b.getComuna(), b.getIndicaciones()),
                items, b.getSubtotal(), b.getDescuento(), b.getImpuesto(), b.getTotal());
    }
}
