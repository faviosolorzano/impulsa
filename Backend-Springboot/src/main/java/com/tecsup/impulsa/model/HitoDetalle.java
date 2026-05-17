package com.tecsup.impulsa.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "hitos_detalle", indexes = {
        @Index(name = "idx_hito_campana", columnList = "campana_id"),
        @Index(name = "idx_hito_campana_numero", columnList = "campana_id, numero_hito", unique = true)
})
public class HitoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campana_id", nullable = false)
    private Campana campana;

    @Column(name = "numero_hito", nullable = false)
    private Integer numeroHito;

    @Column(name = "nombre_hito", nullable = false, length = 100)
    private String nombreHito;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "prompt_mejorado", columnDefinition = "TEXT")
    private String promptMejorado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.PENDIENTE;

    @Column(name = "aprobado_por_usuario")
    private Boolean aprobadoPorUsuario = false;

    @Column(nullable = false)
    private Integer iteraciones = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum Estado {
        PENDIENTE, EN_PROGRESO, APROBADO
    }
}