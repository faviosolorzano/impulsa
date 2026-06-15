package com.tecsup.impulsa.repository;

import com.tecsup.impulsa.model.HitoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface HitoDetalleRepository extends JpaRepository<HitoDetalle, Long> {

    List<HitoDetalle> findByCampanaIdOrderByNumeroHitoAsc(Long campanaId);

    Optional<HitoDetalle> findByCampanaIdAndNumeroHito(Long campanaId, Integer numeroHito);

    List<HitoDetalle> findByCampanaIdAndEstado(Long campanaId, HitoDetalle.Estado estado);
}