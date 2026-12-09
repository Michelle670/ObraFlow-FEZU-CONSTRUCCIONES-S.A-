package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TicketRepository extends JpaRepository<Ticket,Long> {
    List<Ticket> findByObra_IdOrderByIdDesc(Long obra);
    List<Ticket> findByPadre_IdOrderByIdAsc(Long padre);
}
