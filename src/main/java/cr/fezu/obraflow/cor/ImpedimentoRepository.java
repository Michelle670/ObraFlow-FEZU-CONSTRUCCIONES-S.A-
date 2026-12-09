package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ImpedimentoRepository extends JpaRepository<Impedimento,Long> {
    List<Impedimento> findByTicket_IdOrderByIdAsc(Long ticket);
    boolean existsByTicket_IdAndResueltoFalse(Long ticket);
}
