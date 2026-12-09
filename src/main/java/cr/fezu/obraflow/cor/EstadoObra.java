package cr.fezu.obraflow.cor;

public enum EstadoObra {
    PREPARACION("Preparación"), EJECUCION("En ejecución");
    private final String etiqueta;
    EstadoObra(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
