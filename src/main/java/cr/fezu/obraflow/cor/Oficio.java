package cr.fezu.obraflow.cor;

public enum Oficio {
    AYUDANTE("Ayudante"), SOLDADOR("Soldador"), PINTOR("Pintor"), ELECTRICISTA("Electricista"), CERAMICA("Colocador de cerámica"), ACABADOS("Acabados");
    private final String etiqueta;
    Oficio(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
