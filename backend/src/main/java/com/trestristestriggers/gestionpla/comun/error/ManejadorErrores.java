package com.trestristestriggers.gestionpla.comun.error;

import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Convierte cualquier excepción en {@code { codigo, mensaje }}. Ningún controlador captura errores. */
@Slf4j
@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    ResponseEntity<ErrorRespuesta> previsto(ApiException e) {
        return ResponseEntity.status(e.getEstado()).body(new ErrorRespuesta(e.getCodigo(), e.getMessage()));
    }

    /** Un fallo nuestro: el detalle va al registro, no a quien llama. */
    @ExceptionHandler
    ResponseEntity<ErrorRespuesta> inesperado(Exception e) {
        log.error("Error no previsto", e);
        return ResponseEntity.internalServerError()
                .body(new ErrorRespuesta("ERROR_INTERNO", "Ha ocurrido un error. Inténtalo de nuevo"));
    }

    /** Falla un {@code @Valid}: dice qué campos, pero no sus valores (podría ser una contraseña). */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders cabeceras, HttpStatusCode estado, WebRequest peticion) {
        String campos = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField).distinct().sorted().collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(new ErrorRespuesta("DATOS_INVALIDOS",
                campos.isEmpty() ? "Hay datos que no son válidos" : "Revisa estos datos: " + campos));
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException e, HttpHeaders cabeceras, HttpStatusCode estado, WebRequest peticion) {
        return ResponseEntity.badRequest()
                .body(new ErrorRespuesta("ARCHIVO_NO_VALIDO", "El archivo es demasiado grande"));
    }

    /** El resto de errores que detecta Spring: JSON mal escrito, parámetro que falta, ruta que no existe... */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object cuerpo, HttpHeaders cabeceras, HttpStatusCode estado, WebRequest peticion) {
        ErrorRespuesta error = switch (HttpStatus.valueOf(estado.value())) {
            case BAD_REQUEST -> new ErrorRespuesta("DATOS_INVALIDOS", "Falta algún dato o tiene mal formato");
            case NOT_FOUND -> new ErrorRespuesta("NO_ENCONTRADO", "No se ha encontrado");
            case METHOD_NOT_ALLOWED -> new ErrorRespuesta("METODO_NO_PERMITIDO", "Esa ruta no admite este método");
            case UNSUPPORTED_MEDIA_TYPE -> new ErrorRespuesta("FORMATO_NO_ADMITIDO", "La ruta no admite ese formato");
            default -> {
                log.error("Error de Spring {}", estado, e);
                yield new ErrorRespuesta("ERROR_INTERNO", "Ha ocurrido un error. Inténtalo de nuevo");
            }
        };
        return new ResponseEntity<>(error, cabeceras, estado);
    }
}
