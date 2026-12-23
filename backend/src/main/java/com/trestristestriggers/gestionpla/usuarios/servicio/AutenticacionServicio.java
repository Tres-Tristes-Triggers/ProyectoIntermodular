package com.trestristestriggers.gestionpla.usuarios.servicio;

import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.usuarios.dto.*;
import com.trestristestriggers.gestionpla.usuarios.modelo.Rango;
import com.trestristestriggers.gestionpla.usuarios.modelo.Sesion;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.SesionRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;

import com.trestristestriggers.gestionpla.usuarios.seguridad.UsuarioActual;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class AutenticacionServicio {

    private final UsuarioRepository usuarios;
    private final SesionRepository sesiones;
    private final BCryptPasswordEncoder codificador;
    private final Clock reloj;
    private final GrupoRepository grupos;

    public AutenticacionServicio(
            UsuarioRepository usuarios,
            SesionRepository sesiones,
            BCryptPasswordEncoder codificador,
            Clock reloj,
            GrupoRepository grupos
    ){
        this.usuarios = usuarios;
        this.sesiones = sesiones;
        this.codificador = codificador;
        this.reloj = reloj;
        this.grupos = grupos;
    }

    private void validarLogin(LoginPeticion peticion) {
        if (peticion == null
                || peticion.nip() == null
                || peticion.nip().isBlank()
                || peticion.contrasena() == null
                || peticion.contrasena().isBlank()
                || !("escritorio".equals(peticion.dispositivo())
                || "android".equals(peticion.dispositivo()))) {
            throw ApiException.datosInvalidos("Faltan datos o el dispositivo no es válido");
        }
    }

    private Usuario comprobarCredenciales(LoginPeticion peticion){
        Usuario usuario = usuarios.findByNip(peticion.nip()).orElse(null);

        if (usuario == null || !usuario.isActivo() || !codificador.matches(peticion.contrasena(), usuario.getHashContrasena())){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "NIP o contraseña incorrectos"
            );
        }
        return usuario;
    }

    private String generarToken(){
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().withoutPadding().encodeToString(bytes);
    }

    private String calcularHashToken(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException("SHA-256 no está disponible", excepcion);
        }
    }

    private UsuarioDto crearUsuarioDto(Usuario usuario){
        GrupoDto grupo = null;

        if (usuario.getGrupoId() != null){
            grupo = grupos.findById(usuario.getGrupoId())
                    .map(g -> new GrupoDto(g.getId(), g.getNombre()))
                    .orElseThrow(() -> new IllegalStateException("Grupo no encontrado"));
        }

        return new UsuarioDto(
                usuario.getId(),
                usuario.getNip(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getRango().valor(),
                usuario.getFuncion() == null ? null : usuario.getFuncion().valor(),
                grupo
        );
    }

    @Transactional
    public LoginRespuesta login(LoginPeticion peticion){
        validarLogin(peticion);
        Usuario usuario = comprobarCredenciales(peticion);

        Instant ahora = Instant.now(reloj);
        sesiones.deleteByUsuarioIdAndCaducaEnLessThanEqual(usuario.getId(), ahora);

        String token = generarToken();
        Duration duracion = peticion.dispositivo().equals("escritorio")
                ? Duration.ofHours(12)
                : Duration.ofDays(90);

        Sesion sesion = new Sesion();
        sesion.setUsuarioId(usuario.getId());
        sesion.setTokenHash(calcularHashToken(token));
        sesion.setCaducaEn(ahora.plus(duracion));
        sesiones.save(sesion);

        return new LoginRespuesta(
                token,
                sesion.getCaducaEn().atZone(reloj.getZone()).toOffsetDateTime(),
                usuario.isDebeCambiarContrasena(),
                crearUsuarioDto(usuario)
        );
    }

    public UsuarioActual identificar(String token) {
        if (token == null || token.isBlank()) {
            throw ApiException.noAutenticado();
        }

        Sesion sesion = sesiones.findByTokenHash(calcularHashToken(token))
                .orElseThrow(ApiException::noAutenticado);

        if (sesion.getUsuarioId() == null
                || !sesion.getCaducaEn().isAfter(Instant.now(reloj))) {
            throw ApiException.noAutenticado();
        }

        Usuario usuario = usuarios.findById(sesion.getUsuarioId())
                .orElseThrow(ApiException::noAutenticado);

        if (!usuario.isActivo()) {
            throw ApiException.noAutenticado();
        }

        return new UsuarioActual(usuario.getId(), sesion.getId());
    }

    public UsuarioActualRespuesta obtenerUsuarioActual(UsuarioActual actual) {
        Usuario usuario = usuarios.findById(actual.usuarioId())
                .orElseThrow(ApiException::noAutenticado);

        return new UsuarioActualRespuesta(
                usuario.isDebeCambiarContrasena(),
                crearUsuarioDto(usuario)
        );
    }

    @Transactional
    public void cambiarContrasena(UsuarioActual actual, CambioContrasenaPeticion peticion) {
        if (peticion == null || peticion.contrasenaActual() == null
                || peticion.contrasenaNueva() == null) {
            throw ApiException.datosInvalidos("Faltan datos");
        }

        String nueva = peticion.contrasenaNueva();

        if (nueva.length() < 8
                || nueva.equals(peticion.contrasenaActual())
                || nueva.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "CONTRASENA_NO_VALIDA",
                    "La contraseña nueva debe tener al menos 8 caracteres y ser distinta de la actual"
            );
        }

        Usuario usuario = usuarios.findById(actual.usuarioId())
                .orElseThrow(ApiException::noAutenticado);

        if (!codificador.matches(peticion.contrasenaActual(), usuario.getHashContrasena())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "CONTRASENA_ACTUAL_INCORRECTA",
                    "La contraseña actual no es correcta"
            );
        }

        usuario.setHashContrasena(codificador.encode(nueva));
        usuario.setDebeCambiarContrasena(false);
        usuarios.save(usuario);
        sesiones.deleteByUsuarioIdAndIdNot(usuario.getId(), actual.sesionId());
    }

    @Transactional
    public void cerrarSesion(UsuarioActual actual) {
        sesiones.deleteById(actual.sesionId());
    }

    public void comprobarCambioContrasena(UsuarioActual actual, String ruta) {
        Usuario usuario = usuarios.findById(actual.usuarioId())
                .orElseThrow(ApiException::noAutenticado);

        boolean rutaPermitida = ruta.equals("/api/auth/yo")
                || ruta.equals("/api/auth/contrasena")
                || ruta.equals("/api/auth/logout");

        if (usuario.isDebeCambiarContrasena() && !rutaPermitida) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "CAMBIO_CONTRASENA_REQUERIDO",
                    "Debes cambiar la contraseña"
            );
        }
    }

    public void comprobarAccesoJefatura(UsuarioActual actual, String ruta, String metodo){
        Usuario usuario = usuarios.findById(actual.usuarioId())
                .orElseThrow(ApiException::noAutenticado);

        if (usuario.getRango() != Rango.JEFATURA){
            return;
        }

        boolean permitida = perteneceA(ruta, "/api/auth")
                || perteneceA(ruta, "/api/etiquetas")
                || perteneceA(ruta, "/api/publicaciones")
                || perteneceA(ruta, "/api/adjuntos")
                || ("GET".equals(metodo) && ruta.equals("/api/grupos"));

        if (!permitida){
            throw ApiException.sinPermiso();
        }

    }

    private boolean perteneceA(String ruta, String base) {
        return ruta.equals(base) || ruta.startsWith(base + "/");
    }

    public void comprobarRangos(UsuarioActual actual, Rango[] rangosPermitidos){

        Usuario usuario = usuarios.findById(actual.usuarioId())
                .orElseThrow(ApiException::noAutenticado);

        boolean permitido = Arrays.asList(rangosPermitidos).contains(usuario.getRango());

        if(!permitido){
            throw ApiException.sinPermiso();
        }
    }
}
