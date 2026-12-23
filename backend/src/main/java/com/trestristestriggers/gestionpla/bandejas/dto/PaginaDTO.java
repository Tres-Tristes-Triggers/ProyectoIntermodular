package com.trestristestriggers.gestionpla.bandejas.dto;

import java.util.List;

public record PaginaDTO<T>(
        List<T> contenido,
        int pagina,
        int totalPaginas
) {
}
