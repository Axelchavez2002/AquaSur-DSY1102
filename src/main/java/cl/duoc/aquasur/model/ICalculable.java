package cl.duoc.aquasur.model;

import java.math.BigDecimal;

public interface ICalculable {
    BigDecimal calcularValorBase();
    BigDecimal calcularDescuento();
    BigDecimal calcularRecargo();
    long calcularValorFinal();
}
