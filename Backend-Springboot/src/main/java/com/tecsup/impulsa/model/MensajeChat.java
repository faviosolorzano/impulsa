package com.tecsup.impulsa.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "mensajes_chat", indexes = {
        @Index(name = "idx_mensaje_campana", columnList = "campana_id"),
        @Index(name = "idx_mensaje_hito", columnList = "campana_id, hito_numero")
})
public class MensajeChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campana_id", nullable = false)
    private Campana campana;

    @Column(name = "hito_numero", nullable = false)
    private Integer hitoNumero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolMensaje rol;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "es_interno", nullable = false)
    private Boolean esInterno = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}