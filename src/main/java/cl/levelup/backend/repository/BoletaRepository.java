package cl.levelup.backend.repository;

import cl.levelup.backend.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    Optional<Boleta> findByNumero(String numero);
    long countByNumeroStartingWith(String prefijo);
    List<Boleta> findAllByOrderByFechaDesc();
    List<Boleta> findByUsuarioCorreoIgnoreCaseOrderByFechaDesc(String correo);
}
