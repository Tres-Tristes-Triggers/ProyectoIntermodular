package com.trestristestriggers.gestionpla.usuarios.modelo;

import com.trestristestriggers.gestionpla.comun.ValorBd;

/** usuario.rango (ck_usuario_rango). Solo el agente va en un grupo que no es de Administración. */
public enum Rango implements ValorBd {
    AGENTE("agente"),
    INSPECTOR("inspector"),
    INTENDENTE("intendente"),
    JEFATURA("jefatura");

    private final String valor;

    Rango(String valor) {
        this.valor = valor;
    }

    @Override
    public String valor() {
        return valor;
    }
}
