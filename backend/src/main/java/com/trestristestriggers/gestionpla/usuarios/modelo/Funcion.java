package com.trestristestriggers.gestionpla.usuarios.modelo;

import com.trestristestriggers.gestionpla.comun.ValorBd;

/** usuario.funcion (ck_usuario_funcion): la ejerce un agente; como mucho uno de cada en su grupo. */
public enum Funcion implements ValorBd {
    OFICIAL("oficial"),
    SUBOFICIAL("suboficial");

    private final String valor;

    Funcion(String valor) {
        this.valor = valor;
    }

    @Override
    public String valor() {
        return valor;
    }
}
