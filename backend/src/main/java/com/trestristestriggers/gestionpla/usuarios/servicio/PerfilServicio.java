package com.trestristestriggers.gestionpla.usuarios.servicio;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.usuarios.dto.FichaMandoDto;
import com.trestristestriggers.gestionpla.usuarios.dto.FichaPropiaDto;
import com.trestristestriggers.gestionpla.usuarios.dto.FichaPublicaDto;
import com.trestristestriggers.gestionpla.usuarios.dto.GrupoDto;
import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class PerfilServicio {

    private final UsuarioRepository usuarios;
    private final GrupoRepository grupos;

    public PerfilServicio(UsuarioRepository usuarios, GrupoRepository grupos) {
        this.usuarios = usuarios;
        this.grupos = grupos;
    }

    public byte[] obtenerFoto(Long usuarioId){
        return usuarios.buscarFoto(usuarioId)
                .orElseThrow(ApiException::noEncontrado);
    }

    private GrupoDto obtenerGrupo(Usuario usuario) {
        if (usuario.getGrupoId() == null) {
            return null;
        }

        return grupos.findById(usuario.getGrupoId())
                .map(grupo -> new GrupoDto(grupo.getId(), grupo.getNombre()))
                .orElseThrow(() -> new IllegalStateException("Grupo no encontrado"));
    }

    private FichaPublicaDto crearFichaPublica(Usuario usuario, boolean tieneFoto){
        return new FichaPublicaDto(
                usuario.getId(),
                usuario.getNip(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getRango().valor(),
                usuario.getFuncion() == null ? null : usuario.getFuncion().valor(),
                obtenerGrupo(usuario),
                tieneFoto
        );
    }

    private FichaPropiaDto crearFichaPropia(Usuario usuario, boolean tieneFoto) {
        return new FichaPropiaDto(
                usuario.getId(),
                usuario.getNip(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getRango().valor(),
                usuario.getFuncion() == null ? null : usuario.getFuncion().valor(),
                obtenerGrupo(usuario),
                tieneFoto,
                usuario.getCorreo()
        );
    }

    private FichaMandoDto crearFichaMando(Usuario usuario, boolean tieneFoto) {
        return new FichaMandoDto(
                usuario.getId(),
                usuario.getNip(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getRango().valor(),
                usuario.getFuncion() == null ? null : usuario.getFuncion().valor(),
                obtenerGrupo(usuario),
                tieneFoto,
                usuario.getCorreo(),
                usuario.isActivo(),
                usuario.isAvisarSinPreaviso()
        );
    }

    public Object obtenerFicha(Long usuarioId, Long solicitanteId) {
        Usuario solicitante = usuarios.findById(solicitanteId)
                .orElseThrow(ApiException::noAutenticado);

        Usuario usuario = usuarios.findById(usuarioId)
                .orElseThrow(ApiException::noEncontrado);

        boolean tieneFoto = usuarios.tieneFoto(usuarioId).orElse(false);

        if (solicitante.getRango() == Rango.INSPECTOR
                || solicitante.getRango() == Rango.INTENDENTE){
            return crearFichaMando(usuario, tieneFoto);
        }

        if (solicitanteId.equals(usuarioId)) {
            return crearFichaPropia(usuario, tieneFoto);
        }
        return crearFichaPublica(usuario, tieneFoto);
    }
}
