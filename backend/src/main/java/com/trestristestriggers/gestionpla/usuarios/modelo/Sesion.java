package com.trestristestriggers.gestionpla.usuarios.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sesión vigente de un usuario o de un administrador (exactamente uno de los dos: ck_sesion_titular).
 * Se guarda el SHA-256 del token, nunca el token. Cerrar sesión borra la fila.
 */
@Entity
@Table(name = "sesion")
@Getter
@Setter
@NoArgsConstructor
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", updatable = false)
    private Long usuarioId;

    @Column(name = "administrador_id", updatable = false)
    private Long administradorId;

    @Column(name = "token_hash", nullable = false, updatable = false)
    private String tokenHash;

    @Column(name = "caduca_en", nullable = false, updatable = false)
    private Instant caducaEn;

    /** Token de notificaciones push (solo móvil). Es lo único de la fila que se puede actualizar. */
    @Column(name = "token_push")
    private String tokenPush;
}
