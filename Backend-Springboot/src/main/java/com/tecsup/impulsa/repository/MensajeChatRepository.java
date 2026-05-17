package com.tecsup.impulsa.repository;

import com.tecsup.impulsa.model.MensajeChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MensajeChatRepository extends JpaRepository<MensajeChat, Long> {

    List<MensajeChat> findByCampanaIdOrderByCreatedAtAsc(Long campanaId);

    List<MensajeChat> findByCampanaIdAndHitoNumeroOrderByCreatedAtAsc(
            Long campanaId, Integer hitoNumero
    );

    List<MensajeChat> findByCampanaIdAndEsInternoFalseOrderByCreatedAtAsc(
            Long campanaId
    );
}