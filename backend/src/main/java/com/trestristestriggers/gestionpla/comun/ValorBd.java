package com.trestristestriggers.gestionpla.comun;

import com.fasterxml.jackson.annotation.JsonValue;

/** Un enumerado de Java que se guarda en la base, y viaja en el JSON, como un texto concreto (por ejemplo, "cambio_turno"). */
public interface ValorBd {

    /** El texto exacto que hay en la base de datos (los CHECK de 01-esquema.sql). */
    @JsonValue
    String valor();
}
