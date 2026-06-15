package com.tecsup.impulsa.repository;

import com.tecsup.impulsa.model.Campana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CampanaRepository extends JpaRepository<Campana, Long> {

    List<Campana> findByUsuarioId(Long usuarioId);

    List<Campana> findByNegocioId(Long negocioId);

    Optional<Campana> findFirstByUsuarioIdAndEstadoOrderByCreatedAtDesc(
            Long usuarioId, Campana.Estado estado
    );

    List<Campana> findByUsuarioIdAndEstado(Long usuarioId, Campana.Estado estado);
}