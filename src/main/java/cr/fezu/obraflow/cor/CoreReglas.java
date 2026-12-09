package cr.fezu.obraflow.cor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
public final class CoreReglas {
    private CoreReglas() {}
    public static String texto(String valor,int max,String campo,boolean obligatorio){
        String limpio=valor==null?"":valor.strip();
        if((obligatorio&&limpio.isEmpty())||limpio.length()>max)throw new IllegalArgumentException(campo+": longitud inválida (máximo "+max+").");
        return limpio;
    }
    public static void fechas(LocalDate inicio,LocalDate fin){
        if(inicio==null||fin==null||fin.isBefore(inicio))throw new IllegalArgumentException("Las fechas previstas no son válidas.");
    }
    public static BigDecimal porcentaje(BigDecimal p){
        if(p==null||p.compareTo(BigDecimal.ZERO)<0||p.compareTo(new BigDecimal("100"))>0||p.scale()>2)throw new IllegalArgumentException("El avance debe estar entre 0 y 100, con hasta dos decimales.");
        return p;
    }
    public static void criteriosCompletos(int total,List<Integer> marcados){
        Set<Integer> requeridos=new HashSet<>();
        for(int i=0;i<total;i++)requeridos.add(i);
        if(total<1||marcados==null||!requeridos.equals(new HashSet<>(marcados)))throw new IllegalArgumentException("Marque todos los criterios antes de aceptar.");
    }
    public static void estado(EstadoTicket actual,EstadoTicket... permitidos){
        if(!Arrays.asList(permitidos).contains(actual))throw new IllegalArgumentException("Esta operación no está permitida en el estado actual.");
    }
}
