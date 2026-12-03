package com.unihousing.web;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.web.util.UriComponentsBuilder;

/** Una página de resultados lista para pintar con el fragmento fragments/paginacion. */
public record PaginaVista<T>(List<T> items, int pagina, int totalPaginas, long total, String base) {

    public static <T> PaginaVista<T> de(List<T> todos, int pagina, int tamano, String base) {
        int totalPag = Math.max(1, (int) Math.ceil(todos.size() / (double) tamano));
        int p = Math.min(Math.max(pagina, 1), totalPag);
        int desde = (p - 1) * tamano;
        int hasta = Math.min(desde + tamano, todos.size());
        return new PaginaVista<>(new ArrayList<>(todos.subList(desde, hasta)), p, totalPag, todos.size(), base);
    }

    public static <T> PaginaVista<T> de(Page<T> page, String base) {
        return new PaginaVista<>(page.getContent(), page.getNumber() + 1, Math.max(1, page.getTotalPages()), page.getTotalElements(), base);
    }

    /** Ruta con los filtros activos como query string (sin el número de página). Pares clave, valor; omite los vacíos. */
    public static String base(String ruta, String... pares) {
        UriComponentsBuilder b = UriComponentsBuilder.fromPath(ruta);
        for (int i = 0; i + 1 < pares.length; i += 2) {
            if (pares[i + 1] != null && !pares[i + 1].isBlank()) b.queryParam(pares[i], pares[i + 1]);
        }
        return b.build().encode().toUriString();
    }
}
