package cl.levelup.backend.service;

import cl.levelup.backend.dto.PerfilRequest;
import cl.levelup.backend.dto.UsuarioDto;
import cl.levelup.backend.dto.UsuarioRequest;
import cl.levelup.backend.exception.ConflictoException;
import cl.levelup.backend.exception.RecursoNoEncontradoException;
import cl.levelup.backend.exception.SolicitudInvalidaException;
import cl.levelup.backend.model.Usuario;
import cl.levelup.backend.repository.UsuarioRepository;
import cl.levelup.backend.util.RunUtil;
import cl.levelup.backend.util.Validaciones;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {
        return repo.findAll().stream().map(UsuarioMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtener(Long id) {
        return UsuarioMapper.toDto(buscar(id));
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtenerPorCorreo(String correo) {
        return UsuarioMapper.toDto(repo.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado")));
    }

    public UsuarioDto crear(UsuarioRequest r) {
        String run = RunUtil.normalizar(r.run());
        Validaciones.validarRun(run);
        Validaciones.validarMayorDeEdad(r.fechaNacimiento());
        String correo = r.correo().trim().toLowerCase();
        if (repo.existsByCorreoIgnoreCase(correo)) throw new ConflictoException("Ya existe un usuario con ese correo");
        if (repo.findByRun(run).isPresent()) throw new ConflictoException("Ya existe un usuario con ese RUN");
        Validaciones.validarClave(r.password());
        Usuario u = Usuario.builder()
                .run(run).nombre(r.nombre().trim()).apellidos(r.apellidos().trim()).correo(correo)
                .password(encoder.encode(r.password())).fechaNacimiento(r.fechaNacimiento())
                .rol(r.rol()).puntos(r.puntos() == null ? 0 : r.puntos()).duoc(Validaciones.esDuoc(correo))
                .region(r.region()).comuna(r.comuna()).direccion(r.direccion().trim()).build();
        return UsuarioMapper.toDto(repo.save(u));
    }

    public UsuarioDto actualizar(Long id, UsuarioRequest r) {
        Usuario u = buscar(id);
        String run = RunUtil.normalizar(r.run());
        Validaciones.validarRun(run);
        Validaciones.validarMayorDeEdad(r.fechaNacimiento());
        String correo = r.correo().trim().toLowerCase();
        if (!u.getCorreo().equalsIgnoreCase(correo) && repo.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un usuario con ese correo");
        }
        repo.findByRun(run).ifPresent(otro -> {
            if (!otro.getId().equals(id)) throw new ConflictoException("Ya existe un usuario con ese RUN");
        });
        u.setRun(run);
        u.setNombre(r.nombre().trim());
        u.setApellidos(r.apellidos().trim());
        u.setCorreo(correo);
        u.setFechaNacimiento(r.fechaNacimiento());
        u.setRol(r.rol());
        u.setDuoc(Validaciones.esDuoc(correo));
        u.setRegion(r.region());
        u.setComuna(r.comuna());
        u.setDireccion(r.direccion().trim());
        if (r.puntos() != null) u.setPuntos(r.puntos());
        if (r.password() != null && !r.password().isBlank()) {
            Validaciones.validarClave(r.password());
            u.setPassword(encoder.encode(r.password()));
        }
        return UsuarioMapper.toDto(u);
    }

    public void eliminar(Long id, String correoActual) {
        Usuario u = buscar(id);
        if (u.getCorreo().equalsIgnoreCase(correoActual)) {
            throw new ConflictoException("No puedes eliminar tu propia cuenta");
        }
        repo.delete(u);
    }

    public UsuarioDto actualizarPerfil(String correo, PerfilRequest r) {
        Usuario u = repo.findByCorreoIgnoreCase(correo).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        Validaciones.validarMayorDeEdad(r.fechaNacimiento());
        boolean quiereCambiarClave = (r.passwordNueva() != null && !r.passwordNueva().isBlank())
                || (r.passwordActual() != null && !r.passwordActual().isBlank());
        if (quiereCambiarClave) {
            if (r.passwordActual() == null || !encoder.matches(r.passwordActual(), u.getPassword())) {
                throw new SolicitudInvalidaException("La contraseña actual no es correcta");
            }
            Validaciones.validarClave(r.passwordNueva());
            u.setPassword(encoder.encode(r.passwordNueva()));
        }
        u.setNombre(r.nombre().trim());
        u.setApellidos(r.apellidos().trim());
        u.setFechaNacimiento(r.fechaNacimiento());
        u.setRegion(r.region());
        u.setComuna(r.comuna());
        u.setDireccion(r.direccion().trim());
        return UsuarioMapper.toDto(u);
    }

    private Usuario buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
}
