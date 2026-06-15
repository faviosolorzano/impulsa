package com.tecsup.impulsa.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "imagenes_generadas")
public class ImagenGenerada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campana_id", nullable = false)
    private Campana campana;

    @Column(name = "url_cloudinary", nullable = false, length = 500)
    private String urlCloudinary;

    @Column(name = "tipo_publicacion", length = 100)
    private String tipoPublicacion;

    @Column(name = "prompt_usado", columnDefinition = "TEXT")
    private String promptUsado;

    @Column(name = "red_social", length = 50)
    private String redSocial;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}