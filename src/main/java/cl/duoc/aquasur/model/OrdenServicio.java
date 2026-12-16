package cl.duoc.aquasur.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public abstract class OrdenServicio implements ICalculable {
    private final String codigo;
    private final Cliente cliente;
    private final LocalDate fechaIngreso;
    private final Modalidad modalidad;
    private Estado estado;

    protected OrdenServicio(String codigo, Cliente cliente, Modalidad modalidad) {
        this(codigo, cliente, LocalDate.now(), modalidad, Estado.PENDIENTE);
    }

    protected OrdenServicio(String codigo, Cliente cliente, LocalDate fechaIngreso,
                            Modalidad modalidad, Estado estado) {
        this.codigo = Validacion.codigo(codigo);
        if (cliente == null) throw new IllegalArgumentException("Seleccione un cliente.");
        if (fechaIngreso == null) throw new IllegalArgumentException("La fecha es obligatoria.");
        if (modalidad == null) throw new IllegalArgumentException("Seleccione una modalidad.");
        if (estado == null) throw new IllegalArgumentException("Seleccione un estado.");
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso;
        this.modalidad = modalidad;
        this.estado = estado;
    }

    public String getCodigo() { return codigo; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public Modalidad getModalidad() { return modalidad; }
    public Estado getEstado() { return estado; }
    public abstract TipoServicio getTipoServicio();
    public abstract String getDetalleServicio();
    public String getNombreCliente() { return cliente.getNombreCompleto(); }
    public long getValorFinal() { return calcularValorFinal(); }

    @Override
    public BigDecimal calcularDescuento() {
        BigDecimal base = calcularValorBase();
        if (base.compareTo(BigDecimal.valueOf(30000)) >= 0) {
            return base.multiply(new BigDecimal("0.10"));
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal calcularSubtotal() {
        return calcularValorBase().subtract(calcularDescuento());
    }

    @Override
    public BigDecimal calcularRecargo() {
        if (modalidad == Modalidad.EXPRES) {
            return calcularSubtotal().multiply(new BigDecimal("0.20"));
        }
        return BigDecimal.ZERO;
    }

    @Override
    public long calcularValorFinal() {
        return calcularSubtotal().add(calcularRecargo())
                .setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public void verificarPendiente() {
        if (estado != Estado.PENDIENTE) {
            throw new IllegalStateException("Una orden entregada solo puede consultarse.");
        }
    }

    public void validarModificacion(OrdenServicio nueva) {
        verificarPendiente();
        if (nueva == null || !codigo.equals(nueva.getCodigo())
                || !fechaIngreso.equals(nueva.getFechaIngreso())
                || getTipoServicio() != nueva.getTipoServicio()
                || nueva.getEstado() != Estado.PENDIENTE) {
            throw new IllegalArgumentException("Código, fecha, tipo de servicio y estado no pueden modificarse.");
        }
    }

    public void validarEliminacion() { verificarPendiente(); }

    public void entregar() {
        verificarPendiente();
        estado = Estado.ENTREGADA;
    }
}
