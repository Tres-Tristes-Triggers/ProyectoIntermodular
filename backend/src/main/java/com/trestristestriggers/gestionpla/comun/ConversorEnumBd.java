package com.trestristestriggers.gestionpla.comun;

import jakarta.persistence.AttributeConverter;

/**
 * Convierte un enumerado en el texto que guarda la base y al revés. Cada enumerado tiene un
 * conversor de una línea que extiende esta clase (ver RangoConverter).
 */
public abstract class ConversorEnumBd<E extends Enum<E> & ValorBd> implements AttributeConverter<E, String> {

    private final Class<E> tipo;

    protected ConversorEnumBd(Class<E> tipo) {
        this.tipo = tipo;
    }

    @Override
    public String convertToDatabaseColumn(E atributo) {
        return atributo == null ? null : atributo.valor();
    }

    @Override
    public E convertToEntityAttribute(String dato) {
        if (dato == null) {
            return null;
        }
        for (E e : tipo.getEnumConstants()) {
            if (e.valor().equals(dato)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Valor desconocido para " + tipo.getSimpleName() + ": " + dato);
    }
}
