package cl.levelup.backend.service;

import cl.levelup.backend.dto.UsuarioDto;
import cl.levelup.backend.model.Usuario;

public final class UsuarioMapper {
    private UsuarioMapper() {}
    public static UsuarioDto toDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getFechaNacimiento(),
                u.getRol().name(), u.getPuntos(), u.isDuoc(), u.getRegion(), u.getComuna(), u.getDireccion());
    }
}
