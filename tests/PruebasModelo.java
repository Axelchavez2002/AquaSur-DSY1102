import cl.duoc.aquasur.model.*;
import cl.duoc.aquasur.dao.*;
import cl.duoc.aquasur.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.*;

public class PruebasModelo {
    private static int correctas;
    private static Cliente cliente = new Cliente("12345678-k","Ana","Soto","123456789","ana@example.com");
    private static void igual(long esperado, long real, String nombre) {
        if (esperado != real) throw new AssertionError(nombre + ": esperado " + esperado + ", real " + real);
        correctas++;
    }

    private static void verificar(boolean condicion, String nombre) {
        if (!condicion) throw new AssertionError(nombre);
        correctas++;
    }

    private static void error(Class<? extends Exception> tipo, Accion accion, String nombre) throws Exception {
        try { accion.ejecutar(); } catch (Exception e) {
            if (!tipo.isInstance(e)) throw new AssertionError(nombre + ": " + e);
            correctas++;
            return;
        }
        throw new AssertionError(nombre + ": no lanzó excepción");
    }
    interface Accion { void ejecutar() throws Exception; }

    private static LavadoPorPeso peso(String codigo, String kg, Modalidad m) {
        return new LavadoPorPeso(codigo, cliente, m, new BigDecimal(kg));
    }

    public static void main(String[] args) throws Exception {
        verificar(cliente.getRut().equals("12345678-K"), "normaliza k");
        verificar(new Cliente("1234567-8","A","B","123","a@b.cl").getRut().length()==9, "RUT corto");
        error(IllegalArgumentException.class, () -> new Cliente("12.345.678-K","Ana","Soto","123","a@b.cl"), "RUT puntos");
        error(IllegalArgumentException.class, () -> new Cliente("12345678-K ","Ana","Soto","123","a@b.cl"), "RUT espacios");
        error(IllegalArgumentException.class, () -> new Cliente("12345678-K","Ana","","123","a@b.cl"), "campo obligatorio");
        error(IllegalArgumentException.class, () -> cliente.setCorreo("invalido"), "correo");
        igual(15750, peso("P1","4.5",Modalidad.NORMAL).calcularValorFinal(), "4,5 kg");
        igual(37800, peso("P2","10",Modalidad.EXPRES).calcularValorFinal(), "10 kg exprés");
        igual(31500, peso("P3","10",Modalidad.NORMAL).calcularValorFinal(), "descuento sin recargo");
        igual(4200, peso("P4","1",Modalidad.EXPRES).calcularValorFinal(), "peso mínimo");
        igual(3501, peso("P5","1.0002",Modalidad.NORMAL).calcularValorFinal(), "redondeo");
        igual(27000, new LavadoEnSeco("S1",cliente,Modalidad.NORMAL,CategoriaPrenda.PANTALON,10).calcularValorFinal(), "umbral exacto 30.000");
        igual(32400, new LavadoEnSeco("S2",cliente,Modalidad.EXPRES,CategoriaPrenda.CHAQUETA,6).calcularValorFinal(), "seco con recargo y descuento");
        igual(2500, new LavadoEnSeco("S3",cliente,Modalidad.NORMAL,CategoriaPrenda.CAMISA,1).calcularValorFinal(), "camisa");
        igual(7000, new LavadoEnSeco("S4",cliente,Modalidad.NORMAL,CategoriaPrenda.ABRIGO,1).calcularValorFinal(), "abrigo");
        igual(27000, new LavadoEnSeco("S5",cliente,Modalidad.EXPRES,CategoriaPrenda.CAMISA,9).calcularValorFinal(), "debajo del umbral");
        error(IllegalArgumentException.class, () -> peso("P6","0.5",Modalidad.NORMAL), "peso inválido");
        error(IllegalArgumentException.class, () -> new LavadoEnSeco("S6",cliente,Modalidad.NORMAL,CategoriaPrenda.ABRIGO,0), "cantidad inválida");
        error(IllegalArgumentException.class, () -> new LavadoEnSeco("S7",cliente,Modalidad.NORMAL,null,1), "categoría obligatoria");
        error(IllegalArgumentException.class, () -> new LavadoPorPeso("P7",null,Modalidad.NORMAL,BigDecimal.ONE), "cliente obligatorio");
        OrdenServicio o = peso("IMM","2",Modalidad.NORMAL);
        verificar(o.getEstado() == Estado.PENDIENTE, "estado inicial");
        verificar(o.getFechaIngreso().equals(LocalDate.now()), "fecha automática");
        error(IllegalArgumentException.class, () -> o.validarModificacion(peso("OTRO","3",Modalidad.NORMAL)), "código inmutable");
        error(IllegalArgumentException.class, () -> o.validarModificacion(new LavadoEnSeco("IMM",cliente,Modalidad.NORMAL,CategoriaPrenda.CAMISA,1)), "tipo inmutable");
        error(IllegalArgumentException.class, () -> o.validarModificacion(new LavadoPorPeso("IMM",cliente,LocalDate.now().minusDays(1),Modalidad.NORMAL,Estado.PENDIENTE,BigDecimal.ONE)), "fecha inmutable");
        o.validarModificacion(peso("IMM","3",Modalidad.EXPRES)); correctas++;
        o.entregar();
        verificar(o.getEstado()==Estado.ENTREGADA, "entrega");
        error(IllegalStateException.class, o::entregar, "entrega irreversible");
        error(IllegalStateException.class, o::validarEliminacion, "eliminación bloqueada");
        error(IllegalStateException.class, () -> o.validarModificacion(peso("IMM","2",Modalidad.NORMAL)), "modificación bloqueada");
        error(IllegalStateException.class, () -> cliente.validarEliminacion(true), "cliente con orden");
        cliente.validarEliminacion(false); correctas++;
        List<OrdenServicio> lista = List.of(peso("POL1","10",Modalidad.EXPRES), new LavadoEnSeco("POL2",cliente,Modalidad.NORMAL,CategoriaPrenda.ABRIGO,1));
        long total = 0; for (OrdenServicio orden : lista) total += orden.calcularValorFinal();
        igual(44800,total,"polimorfismo y suma");
        igual(30000, peso("LIM1", "8.571428", Modalidad.NORMAL).calcularValorFinal(),
                "la base inferior a 30.000 solo alcanza el umbral al redondear");
        igual(27000, peso("LIM2", "8.571429", Modalidad.NORMAL).calcularValorFinal(),
                "la base superior a 30.000 recibe el descuento");
        error(IllegalArgumentException.class,
                () -> peso("LIM3", "1.1234567", Modalidad.NORMAL),
                "rechaza un peso con siete decimales");
        error(IllegalArgumentException.class,
                () -> peso("LIM4", "1000000000000", Modalidad.NORMAL),
                "rechaza un peso con trece cifras enteras");
        verificar(peso("lim5", "1", Modalidad.NORMAL).getCodigo().equals("LIM5"),
                "normaliza el código de orden a mayúsculas");
        System.out.println("Pruebas de modelo aprobadas: " + correctas);

    }
}
