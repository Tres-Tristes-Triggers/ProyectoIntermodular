package com.trestristestriggers.gestionpla.bandejas.servicio;

import com.trestristestriggers.gestionpla.bandejas.dto.AutorDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.EtiquetaDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PaginaDTO;
import com.trestristestriggers.gestionpla.bandejas.dto.PublicacionResumenDTO;
import com.trestristestriggers.gestionpla.bandejas.modelo.Publicacion;
import com.trestristestriggers.gestionpla.bandejas.repositorio.AdjuntoRepository;
import com.trestristestriggers.gestionpla.bandejas.repositorio.EtiquetaRepository;
import com.trestristestriggers.gestionpla.bandejas.repositorio.PublicacionRepository;
import com.trestristestriggers.gestionpla.comun.error.ApiException;
import com.trestristestriggers.gestionpla.horarios.repositorio.TrasladoRepository;
import com.trestristestriggers.gestionpla.usuarios.modelo.Usuario;
import com.trestristestriggers.gestionpla.usuarios.repositorio.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class PublicacionServicio {

    private final PublicacionRepository publicacionRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final AdjuntoRepository adjuntoRepository;
    private final UsuarioRepository usuarioRepository;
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

    @Transactional(readOnly = true)
    public PaginaDTO<PublicacionResumenDTO> findAll(Long usuarioId, Long etiquetaId, int pagina, int tamano) {
        if (pagina < 0 || tamano < 1 || tamano > 100) {
            throw ApiException.datosInvalidos("La página o el tamaño no son válidos");
        }
        Long grupoId = trasladoRepository.grupoActivo(usuarioId, LocalDate.now(reloj)).orElse(null);

        Page<PublicacionResumenDTO> resultado = publicacionRepository
                .findAllVisibles(usuarioId, grupoId, etiquetaId, PageRequest.of(pagina, tamano))
                .map(this::mapToDTO);

        return new PaginaDTO<>(resultado.getContent(), pagina, resultado.getTotalPages());
    }
}
