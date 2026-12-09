package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EventoCoreRepository extends JpaRepository<EventoCore,Long> {
    List<EventoCore> findByTicket_IdOrderByIdDesc(Long ticket);
}
