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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import java.awt.Color;
import java.awt.Graphics2D;
import java.io.ByteArrayOutputStream;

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

    private BufferedImage leerImagen(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty() || archivo.getSize() > 10 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ARCHIVO_NO_VALIDO", "Imagen no válida");
        }

        try (InputStream entrada = archivo.getInputStream()) {
            BufferedImage imagen = ImageIO.read(entrada);

            if (imagen == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "ARCHIVO_NO_VALIDO", "Imagen no válida");
            }

            return imagen;
        } catch (IOException excepcion) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ARCHIVO_NO_VALIDO", "Imagen no válida");
        }
    }

    private byte[] convertirAJpeg(BufferedImage imagen) {
        BufferedImage imagenRgb = new BufferedImage(
                imagen.getWidth(),
                imagen.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graficos = imagenRgb.createGraphics();
        try {
            graficos.setColor(Color.WHITE);
            graficos.fillRect(0, 0, imagen.getWidth(), imagen.getHeight());
            graficos.drawImage(imagen, 0, 0, null);
        } finally {
            graficos.dispose();
        }

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            if (!ImageIO.write(imagenRgb, "jpeg", salida)) {
                throw new IllegalStateException("No se ha podido convertir la imagen a JPEG");
            }
            return salida.toByteArray();
        } catch (IOException excepcion) {
            throw new IllegalStateException("No se ha podido convertir la imagen a JPEG", excepcion);
        }
    }

    @Transactional
    public void cambiarFoto(Long usuarioId, MultipartFile archivo) {
        BufferedImage imagen = leerImagen(archivo);
        byte[] foto = convertirAJpeg(imagen);

        if (usuarios.guardarFoto(usuarioId, foto) == 0){
            throw ApiException.noAutenticado();
        }
    }
}
