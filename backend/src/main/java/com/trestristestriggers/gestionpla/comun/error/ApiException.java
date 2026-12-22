package com.trestristestriggers.gestionpla.comun.error;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Un error previsto en el contrato. Lánzala desde el servicio y {@link ManejadorErrores} la convierte en
 * la respuesta: {@code throw ApiException.conflicto("SOLAPE", "Ya tienes otra solicitud esos días")}.
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    public ApiException(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    /** 400: falta un dato o no tiene sentido. */
    public static ApiException datosInvalidos(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", mensaje);
    }

    /** 401: sin token, o el token ya no vale. */
    public static ApiException noAutenticado() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO", "Vuelve a iniciar sesión");
    }

    /** 403: por su rango o función no puede hacerlo. */
    public static ApiException sinPermiso() {
        return new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "No tienes permiso para hacer esto");
    }

    /** 404: no existe, o esa persona no debe saber que existe. */
    public static ApiException noEncontrado() {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "No se ha encontrado");
    }

    /** 409: choca con una regla o con el estado actual. El código es el de cada contrato. */
    public static ApiException conflicto(String codigo, String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, codigo, mensaje);
    }
}
