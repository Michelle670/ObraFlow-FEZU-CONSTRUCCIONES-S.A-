package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DependenciaTicketRepository extends JpaRepository<DependenciaTicket,Long> {
    List<DependenciaTicket> findByTicket_Id(Long ticket);
    boolean existsByTicket_IdAndPrevio_Id(Long ticket,Long previo);
}
