package com.tecsup.impulsa.repository;

import com.tecsup.impulsa.model.ImagenGenerada;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImagenGeneradaRepository extends JpaRepository<ImagenGenerada, Long> {
    List<ImagenGenerada> findByCampanaIdOrderByCreatedAtDesc(Long campanaId);
}