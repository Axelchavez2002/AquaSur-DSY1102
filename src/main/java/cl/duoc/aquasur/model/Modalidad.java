package cl.duoc.aquasur.model;

public enum Modalidad {
    NORMAL("Normal"), EXPRES("Exprés");
    private final String texto;
    Modalidad(String texto) { this.texto = texto; }
    @Override public String toString() { return texto; }
}
