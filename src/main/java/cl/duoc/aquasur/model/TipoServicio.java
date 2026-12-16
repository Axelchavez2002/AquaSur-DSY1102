package cl.duoc.aquasur.model;

public enum TipoServicio {
    PESO("Lavado por peso"), SECO("Lavado en seco");
    private final String texto;
    TipoServicio(String texto) { this.texto = texto; }
    @Override public String toString() { return texto; }
}
