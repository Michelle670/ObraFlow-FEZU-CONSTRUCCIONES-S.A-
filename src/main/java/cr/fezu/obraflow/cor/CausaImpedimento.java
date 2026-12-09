package cr.fezu.obraflow.cor;

public enum CausaImpedimento {
    MATERIAL("Falta de material"), PERSONAL("Falta de personal"), DEPENDENCIA("Actividad previa pendiente"), CLIMA("Clima"), OTRA("Otra");
    private final String etiqueta;
    CausaImpedimento(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
