package cl.duoc.aquasur.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LavadoPorPeso extends OrdenServicio {
    private static final BigDecimal TARIFA_KG = BigDecimal.valueOf(3500);
    private final BigDecimal pesoKg;

    public LavadoPorPeso(String codigo, Cliente cliente, Modalidad modalidad, BigDecimal pesoKg) {
        super(codigo, cliente, modalidad);
        this.pesoKg = validarPeso(pesoKg);
    }

    public LavadoPorPeso(String codigo, Cliente cliente, LocalDate fecha, Modalidad modalidad,
                         Estado estado, BigDecimal pesoKg) {
        super(codigo, cliente, fecha, modalidad, estado);
        this.pesoKg = validarPeso(pesoKg);
    }

    private BigDecimal validarPeso(BigDecimal peso) {
        if (peso == null || peso.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("El peso mínimo es 1 kg.");
        }
        BigDecimal limpio = peso.stripTrailingZeros();
        if (limpio.scale() > 6 || peso.compareTo(new BigDecimal("999999999999.999999")) > 0) {
            throw new IllegalArgumentException("Ingrese un peso de hasta 12 cifras enteras y 6 decimales.");
        }
        return peso;
    }
    public BigDecimal getPesoKg() { return pesoKg; }
    @Override public TipoServicio getTipoServicio() { return TipoServicio.PESO; }
    @Override public BigDecimal calcularValorBase() { return pesoKg.multiply(TARIFA_KG); }
    @Override public String getDetalleServicio() {
        return pesoKg.stripTrailingZeros().toPlainString().replace('.', ',') + " kg";
    }
}
