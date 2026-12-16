package cl.duoc.aquasur.model;

public enum Estado {
    PENDIENTE("Pendiente"), ENTREGADA("Entregada");
    private final String texto;
    Estado(String texto) { this.texto = texto; }
    @Override public String toString() { return texto; }
}
