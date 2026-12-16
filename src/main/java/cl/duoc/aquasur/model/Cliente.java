package cl.duoc.aquasur.model;

public class Cliente {
    private final String rut;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombres, String apellidos, String telefono, String correo) {
        this.rut = Validacion.rut(rut);
        setNombres(nombres);
        setApellidos(apellidos);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() { return rut; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    public void setNombres(String nombres) {
        this.nombres = Validacion.obligatorio(nombres, "nombres", 80);
    }
    public void setApellidos(String apellidos) {
        this.apellidos = Validacion.obligatorio(apellidos, "apellidos", 80);
    }
    public void setTelefono(String telefono) {
        this.telefono = Validacion.obligatorio(telefono, "teléfono", 25);
    }
    public void setCorreo(String correo) {
        this.correo = Validacion.correo(correo);
    }

    public String getNombreCompleto() { return nombres + " " + apellidos; }

    public void validarEliminacion(boolean tieneOrdenes) {
        if (tieneOrdenes) {
            throw new IllegalStateException("El cliente no se puede eliminar porque tiene órdenes asociadas.");
        }
    }

    @Override
    public String toString() { return getNombreCompleto() + " (" + rut + ")"; }
}
