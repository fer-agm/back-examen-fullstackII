package cl.levelup.backend.service;

import cl.levelup.backend.dto.CategoriaDto;
import cl.levelup.backend.dto.CategoriaRequest;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.model.Categoria;
import cl.levelup.backend.repository.CategoriaRepository;
import cl.levelup.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository repo;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository repo, ProductoRepository productos) {
        this.repo = repo;
        this.productos = productos;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> listar() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public CategoriaDto crear(CategoriaRequest r) {
        String nombre = r.nombre().trim();
        if (repo.existsByNombreIgnoreCase(nombre)) throw new ConflictoException("Ya existe una categoría con ese nombre");
        return toDto(repo.save(Categoria.builder().nombre(nombre).build()));
    }

    public CategoriaDto renombrar(Long id, CategoriaRequest r) {
        Categoria c = buscar(id);
        String nombre = r.nombre().trim();
        repo.findByNombreIgnoreCase(nombre).ifPresent(otra -> {
            if (!otra.getId().equals(id)) throw new ConflictoException("Ya existe una categoría con ese nombre");
        });
        c.setNombre(nombre); // los productos apuntan por id, así que se actualizan solos
        return toDto(c);
    }

    public void eliminar(Long id) {
        Categoria c = buscar(id);
        long n = productos.countByCategoriaId(id);
        if (n > 0) throw new ConflictoException("No se puede eliminar \"" + c.getNombre() + "\": tiene " + n + " producto(s) asociados");
        repo.delete(c);
    }

    private Categoria buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada"));
    }

    private CategoriaDto toDto(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre(), productos.countByCategoriaId(c.getId()));
    }
}
