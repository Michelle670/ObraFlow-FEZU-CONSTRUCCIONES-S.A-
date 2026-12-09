package cr.fezu.obraflow.cor;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class CoreReglasTest {
    @Test void validaFechas(){LocalDate d=LocalDate.of(2026,12,7);assertDoesNotThrow(()->CoreReglas.fechas(d,d));assertThrows(IllegalArgumentException.class,()->CoreReglas.fechas(d,d.minusDays(1)));}
    @Test void validaAvance(){assertEquals(new BigDecimal("100.00"),CoreReglas.porcentaje(new BigDecimal("100.00")));assertThrows(IllegalArgumentException.class,()->CoreReglas.porcentaje(new BigDecimal("100.01")));assertThrows(IllegalArgumentException.class,()->CoreReglas.porcentaje(new BigDecimal("20.001")));}
    @Test void exigeCriterios(){assertDoesNotThrow(()->CoreReglas.criteriosCompletos(2,List.of(0,1)));assertThrows(IllegalArgumentException.class,()->CoreReglas.criteriosCompletos(2,List.of(0)));}
    @Test void controlaEstado(){assertDoesNotThrow(()->CoreReglas.estado(EstadoTicket.PENDIENTE,EstadoTicket.PENDIENTE));assertThrows(IllegalArgumentException.class,()->CoreReglas.estado(EstadoTicket.BLOQUEADO,EstadoTicket.EN_PROCESO));}
}
