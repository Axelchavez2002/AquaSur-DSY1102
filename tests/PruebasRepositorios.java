import cl.duoc.aquasur.model.*;
import cl.duoc.aquasur.dao.*;
import cl.duoc.aquasur.repository.*;
import java.math.BigDecimal;
import java.util.*;

public class PruebasRepositorios {
    private static int correctas;
    // Dobles de prueba aislados: la aplicación real utiliza MySQL.
    static class ClientesPrueba implements IClienteDAO {
        final Map<String, Cliente> datos = new HashMap<>();
        OrdenesPrueba ordenes;
        public void create(Cliente c) { datos.put(c.getRut(), c); }
        public List<Cliente> readAll() { return new ArrayList<>(datos.values()); }
        public Cliente readById(String id) { return datos.get(id); }
        public void update(Cliente c) { datos.put(c.getRut(), c); }
        public void delete(Cliente c) { datos.remove(c.getRut()); }
        public boolean tieneOrdenes(String rut) {
            return ordenes.datos.values().stream().anyMatch(o -> o.getCliente().getRut().equals(rut));
        }
    }
    static class OrdenesPrueba implements IOrdenDAO {
        final Map<String, OrdenServicio> datos = new HashMap<>();
        public void create(OrdenServicio o) { datos.put(o.getCodigo(), o); }
        public List<OrdenServicio> readAll() { return new ArrayList<>(datos.values()); }
        public OrdenServicio readById(String id) { return datos.get(id); }
        public void update(OrdenServicio o) { datos.put(o.getCodigo(), o); }
        public void delete(OrdenServicio o) { datos.remove(o.getCodigo()); }
        public void entregar(String codigo) {
            if (datos.get(codigo).getEstado() == Estado.PENDIENTE) datos.get(codigo).entregar();
        }
    }
    interface Accion { void ejecutar() throws Exception; }
    static void revisar(boolean condicion) {
        if (!condicion) throw new AssertionError("Falló prueba de repositorio");
        correctas++;
    }
    static void rechazar(Accion a) throws Exception {
        try { a.ejecutar(); } catch (IllegalArgumentException | IllegalStateException e) {
            correctas++; return;
        }
        throw new AssertionError("Se esperaba rechazo");
    }
    public static void main(String[] args) throws Exception {
        ClientesPrueba clientesDAO = new ClientesPrueba();
        OrdenesPrueba ordenesDAO = new OrdenesPrueba();
        clientesDAO.ordenes = ordenesDAO;
        ClienteRepository clientes = new ClienteRepository(clientesDAO);
        OrdenRepository ordenes = new OrdenRepository(ordenesDAO, clientes);
        Cliente c = new Cliente("12345678-k","Ana","Rojas","123","ana@example.com");
        rechazar(() -> ordenes.guardar(new LavadoPorPeso("O",c,Modalidad.NORMAL,BigDecimal.ONE)));
        clientes.guardar(c);
        revisar(clientes.listar().size()==1);
        rechazar(() -> clientes.guardar(c));
        Cliente editado = new Cliente(c.getRut(),"Ana","Soto","123","ana@example.com");
        clientes.modificar(editado);
        revisar(clientes.buscar(c.getRut()).getApellidos().equals("Soto"));
        OrdenServicio o = new LavadoPorPeso("O",editado,Modalidad.NORMAL,BigDecimal.ONE);
        ordenes.guardar(o);
        revisar(ordenes.listar().size()==1);
        rechazar(() -> ordenes.guardar(o));
        rechazar(() -> clientes.eliminar(editado));
        ordenes.modificar(new LavadoPorPeso("O",editado,o.getFechaIngreso(),Modalidad.EXPRES,Estado.PENDIENTE,BigDecimal.TEN));
        revisar(ordenes.buscar("O").calcularValorFinal()==37800);
        rechazar(() -> ordenes.modificar(new LavadoEnSeco("O",editado,Modalidad.NORMAL,CategoriaPrenda.CAMISA,1)));
        ordenes.entregar(ordenes.buscar("O"));
        revisar(ordenes.buscar("O").getEstado()==Estado.ENTREGADA);
        rechazar(() -> ordenes.eliminar(ordenes.buscar("O")));
        rechazar(() -> ordenes.entregar(ordenes.buscar("O")));
        OrdenServicio pendiente = new LavadoEnSeco("P",editado,Modalidad.NORMAL,CategoriaPrenda.CAMISA,1);
        ordenes.guardar(pendiente);
        ordenes.eliminar(pendiente);
        revisar(ordenes.listar().size()==1);
        System.out.println("Pruebas de repositorios aprobadas: "+correctas);
    }
}
