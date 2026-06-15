package com.tecsup.impulsa.repository;

import com.tecsup.impulsa.model.Negocio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NegocioRepository extends JpaRepository<Negocio, Long> {

    List<Negocio> findByUsuarioId(Long usuarioId);

    boolean existsByNombreAndUsuarioId(String nombre, Long usuarioId);
}