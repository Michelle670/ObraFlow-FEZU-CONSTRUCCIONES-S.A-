package cr.fezu.obraflow.cor;

public enum EstadoTicket {
    PENDIENTE("Pendiente"), EN_PROCESO("En proceso"), BLOQUEADO("Bloqueada"), PENDIENTE_REVISION("Pendiente de revisión"), COMPLETADO("Completada");
    private final String etiqueta;
    EstadoTicket(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
