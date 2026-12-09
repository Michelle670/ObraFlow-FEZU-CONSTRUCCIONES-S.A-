package cr.fezu.obraflow.cor;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ReporteAvanceRepository extends JpaRepository<ReporteAvance,Long> {
    List<ReporteAvance> findByTicket_IdOrderByIdDesc(Long ticket);
}
