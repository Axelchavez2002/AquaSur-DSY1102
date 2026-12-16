package cl.duoc.aquasur.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LavadoEnSeco extends OrdenServicio {
    private final CategoriaPrenda categoria;
    private final int cantidad;

    public LavadoEnSeco(String codigo, Cliente cliente, Modalidad modalidad, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, modalidad);
        this.categoria = validarCategoria(categoria);
        this.cantidad = validarCantidad(cantidad);
    }

    public LavadoEnSeco(String codigo, Cliente cliente, LocalDate fecha, Modalidad modalidad,
                        Estado estado, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, fecha, modalidad, estado);
        this.categoria = validarCategoria(categoria);
        this.cantidad = validarCantidad(cantidad);
    }

    private CategoriaPrenda validarCategoria(CategoriaPrenda categoria) {
        if (categoria == null) throw new IllegalArgumentException("Seleccione una categoría.");
        return categoria;
    }

    private int validarCantidad(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser un entero mayor a cero.");
        return cantidad;
    }

    public CategoriaPrenda getCategoria() { return categoria; }
    public int getCantidad() { return cantidad; }
    @Override public TipoServicio getTipoServicio() { return TipoServicio.SECO; }

    @Override
    public BigDecimal calcularValorBase() {
        return BigDecimal.valueOf(cantidad).multiply(BigDecimal.valueOf(categoria.getTarifa()));
    }

    @Override public String getDetalleServicio() { return cantidad + " × " + categoria; }
}
