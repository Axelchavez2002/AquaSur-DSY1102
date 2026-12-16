package cl.duoc.aquasur.model;

public enum CategoriaPrenda {
    CAMISA("Camisa", 2500), PANTALON("Pantalón", 3000),
    CHAQUETA("Chaqueta", 5000), ABRIGO("Abrigo", 7000);

    private final String texto;
    private final int tarifa;
    CategoriaPrenda(String texto, int tarifa) {
        this.texto = texto;
        this.tarifa = tarifa;
    }
    public int getTarifa() { return tarifa; }
    @Override public String toString() { return texto; }
}
