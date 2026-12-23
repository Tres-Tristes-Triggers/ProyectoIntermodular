package com.trestristestriggers.gestionpla.bandejas.servicio;

import com.trestristestriggers.gestionpla.bandejas.dto.AdjuntoDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.AutorDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.EtiquetaDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PaginaDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionCreateDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionDetalleDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionResumenDTO;
import com.trestristestriggers.gestionpla.bandejas.modelo.Publicacion;
import com.trestristestriggers.gestionpla.bandejas.repositorio.AdjuntoRepository;
import com.trestristestriggers.gestionpla.bandejas.repositorio.EtiquetaRepository;
import com.trestristestriggers.gestionpla.bandejas.repositorio.PublicacionRepository;
import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.horarios.repositorio.TrasladoRepository;
import com.trestristestriggers.gestionpla.usuarios.dto.GrupoDto;
import com.trestristestriggers.gestionpla.usuarios.modelo.Grupo;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.GrupoRepository;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PublicacionServicio {
    private final PublicacionRepository publicacionRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final AdjuntoRepository adjuntoRepository;
    private final UsuarioRepository usuarioRepository;
    private final GrupoRepository grupoRepository;
    private final TrasladoRepository trasladoRepository;
    private final Clock reloj;

    private AutorDTO mapAutor(Publicacion p) {
        Usuario autor = usuarioRepository.findById(p.getAutorId()).orElseThrow();
        return new AutorDTO(autor.getNip(), autor.getRango().valor());
    }

    private EtiquetaDTO mapEtiqueta(Publicacion p) {
        if (p.getEtiquetaId() == null) {
            return null;
        }
        return etiquetaRepository.findById(p.getEtiquetaId())
                .map(e -> new EtiquetaDTO(e.getId(), e.getNombre()))
                .orElseThrow();
    }

    private OffsetDateTime mapFecha(Publicacion p) {
        return p.getPublicadaEn().atZone(reloj.getZone()).toOffsetDateTime();
    }

    private PublicacionResumenDTO mapToDTO(Publicacion p) {
        return new PublicacionResumenDTO(
                p.getId(), p.getTitulo(), mapAutor(p), mapFecha(p), mapEtiqueta(p),
                adjuntoRepository.existsByPublicacionId(p.getId())
        );
    }

    private List<GrupoDto> mapGrupos(Publicacion p) {
        return grupoRepository.findAllById(p.getGruposIds()).stream()
                .map(g -> new GrupoDto(g.getId(), g.getNombre()))
                .sorted(Comparator.comparing(GrupoDto::nombre))
                .toList();
    }

    private PublicacionDetalleDTO mapToDetalleDTO(Publicacion p) {
        List<AdjuntoDTO> adjuntos = adjuntoRepository.findAllSinContenido(p.getId());

        return new PublicacionDetalleDTO(
                p.getId(), p.getTitulo(), mapAutor(p), mapFecha(p), mapEtiqueta(p),
                !adjuntos.isEmpty(), p.getTexto(), mapGrupos(p), adjuntos
        );
    }

    private Long grupoDeHoy(Long usuarioId) {
        return trasladoRepository.grupoActivo(usuarioId, LocalDate.now(reloj)).orElse(null);
    }

    @Transactional(readOnly = true)
    public PaginaDTO<PublicacionResumenDTO> findAll(Long usuarioId, Long etiquetaId, int pagina, int tamano) {
        if (pagina < 0 || tamano < 1 || tamano > 100) {
            throw ApiException.datosInvalidos("La página o el tamaño no son válidos");
        }
        Page<PublicacionResumenDTO> resultado = publicacionRepository
                .findAllVisibles(usuarioId, grupoDeHoy(usuarioId), etiquetaId, PageRequest.of(pagina, tamano))
                .map(this::mapToDTO);

        return new PaginaDTO<>(resultado.getContent(), pagina, resultado.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PublicacionDetalleDTO findById(Long id, Long usuarioId) {
        return publicacionRepository.findVisibleById(id, usuarioId, grupoDeHoy(usuarioId))
                .map(this::mapToDetalleDTO)
                .orElseThrow(ApiException::noEncontrado);
    }

    @Transactional
    public PublicacionDetalleDTO create(Long usuarioId, PublicacionCreateDTO dto) {
        if (dto.etiquetaId() != null && !etiquetaRepository.existsById(dto.etiquetaId())) {
            throw ApiException.datosInvalidos("La etiqueta no existe");
        }

        Set<Long> grupoIds = dto.grupoIds() == null ? Set.of() : dto.grupoIds();
        List<Grupo> grupos = grupoRepository.findAllById(grupoIds);
        if (grupos.size() != grupoIds.size()) {
            throw ApiException.datosInvalidos("Alguno de los grupos no existe");
        }

        if (dto.texto() == null || dto.texto().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SIN_CONTENIDO", "Escribe el texto de la publicación");
        }

        if (!grupos.stream().allMatch(Grupo::isActivo)) {
            throw ApiException.conflicto("GRUPO_INACTIVO", "Alguno de los grupos está desactivado");
        }

        Publicacion publicacion = new Publicacion();
        publicacion.setAutorId(usuarioId);
        publicacion.setTitulo(dto.titulo());
        publicacion.setTexto(dto.texto());
        publicacion.setPublicadaEn(Instant.now(reloj));
        publicacion.setEtiquetaId(dto.etiquetaId());
        publicacion.getGruposIds().addAll(grupoIds);

        return mapToDetalleDTO(publicacionRepository.save(publicacion));
    }
}
