package cl.levelup.backend.service;

import cl.levelup.backend.dto.ProductoDto;
import cl.levelup.backend.dto.ProductoRequest;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.SolicitudInvalidaException;
import cl.levelup.backend.model.Categoria;
import cl.levelup.backend.model.Producto;
import cl.levelup.backend.repository.CategoriaRepository;
import cl.levelup.backend.repository.DetalleBoletaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ProductoService {

    /** Umbral por defecto cuando el producto no define su propio stock crítico. */
    public static final int STOCK_CRITICO = 5;

    private final ProductoRepository repo;
    private final CategoriaRepository categorias;
    private final DetalleBoletaRepository detalles;

    public ProductoService(ProductoRepository repo, CategoriaRepository categorias, DetalleBoletaRepository detalles) {
        this.repo = repo;
        this.categorias = categorias;
        this.detalles = detalles;
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listar() {
        return repo.findAll().stream().map(ProductoService::toDto).toList();
    }

    /** Productos con stock igual o inferior a su umbral crítico (el propio o 5 por defecto), de menor a mayor stock. */
    @Transactional(readOnly = true)
    public List<ProductoDto> criticos() {
        return repo.findAll().stream()
                .filter(p -> p.getStock() <= (p.getStockCritico() != null ? p.getStockCritico() : STOCK_CRITICO))
                .sorted(Comparator.comparingInt(Producto::getStock))
                .map(ProductoService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDto obtener(String codigo) {
        return toDto(buscar(codigo));
    }

    public ProductoDto crear(ProductoRequest r) {
        String codigo = r.codigo().trim();
        if (repo.existsByCodigo(codigo)) throw new ConflictoException("El código de producto ya existe");
        Producto p = new Producto();
        p.setCodigo(codigo);
        aplicar(p, r);
        return toDto(repo.save(p));
    }

    public ProductoDto actualizar(String codigo, ProductoRequest r) {
        Producto p = buscar(codigo);
        aplicar(p, r); // el código no se modifica
        return toDto(p);
    }

    public void eliminar(String codigo) {
        Producto p = buscar(codigo);
        if (detalles.existsByProductoId(p.getId())) {
            throw new ConflictoException("No se puede eliminar: el producto tiene ventas asociadas. Déjalo sin stock en su lugar.");
        }
        repo.delete(p);
    }

    private void aplicar(Producto p, ProductoRequest r) {
        if (r.precioOferta() != null && r.precioOferta().compareTo(r.precio()) >= 0) {
            throw new SolicitudInvalidaException("El precio de oferta debe ser menor al precio normal");
        }
        Categoria c = categorias.findByNombreIgnoreCase(r.categoria().trim())
                .orElseThrow(() -> new SolicitudInvalidaException("La categoría \"" + r.categoria() + "\" no existe"));
        p.setNombre(r.nombre().trim());
        p.setDescripcion(r.descripcion() == null ? "" : r.descripcion().trim());
        p.setOrigen(r.origen() == null ? "" : r.origen().trim());
        p.setPrecio(r.precio());
        p.setPrecioOferta(r.precioOferta());
        p.setStock(r.stock());
        p.setStockCritico(r.stockCritico());
        p.setImagen(r.imagen() == null || r.imagen().isBlank() ? "default.png" : r.imagen().trim());
        p.setCategoria(c);
    }

    private Producto buscar(String codigo) {
        return repo.findByCodigo(codigo).orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + codigo));
    }

    static ProductoDto toDto(Producto p) {
        return new ProductoDto(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getOrigen(),
                p.getPrecio(), p.getPrecioOferta(), p.getStock(), p.getStockCritico(), p.getImagen(), p.getCategoria().getNombre());
    }
}
