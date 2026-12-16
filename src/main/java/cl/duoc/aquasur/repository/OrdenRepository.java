package cl.duoc.aquasur.repository;

import cl.duoc.aquasur.dao.IOrdenDAO;
import cl.duoc.aquasur.dao.OrdenDAO;
import cl.duoc.aquasur.model.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrdenRepository {
    private final IOrdenDAO dao;
    private final ClienteRepository clientes;

    public OrdenRepository() { this(new OrdenDAO(), new ClienteRepository()); }
    public OrdenRepository(IOrdenDAO dao, ClienteRepository clientes) {
        this.dao = dao;
        this.clientes = clientes;
    }

    public List<OrdenServicio> listar() throws SQLException { return dao.readAll(); }
    public OrdenServicio buscar(String codigo) throws SQLException { return dao.readById(Validacion.codigo(codigo)); }

    public void guardar(OrdenServicio orden) throws SQLException {
        if (buscar(orden.getCodigo()) != null) throw new IllegalArgumentException("El código de orden ya existe.");
        if (clientes.buscar(orden.getCliente().getRut()) == null) throw new IllegalArgumentException("El cliente no existe.");
        if (orden.getEstado() != Estado.PENDIENTE || !orden.getFechaIngreso().equals(LocalDate.now())) {
            throw new IllegalArgumentException("La nueva orden debe comenzar pendiente y con la fecha actual.");
        }
        dao.create(orden);
    }

    public void modificar(OrdenServicio orden) throws SQLException {
        OrdenServicio existente = obtener(orden.getCodigo());
        existente.validarModificacion(orden);
        if (clientes.buscar(orden.getCliente().getRut()) == null) throw new IllegalArgumentException("El cliente no existe.");
        dao.update(orden);
    }

    public void eliminar(OrdenServicio orden) throws SQLException {
        OrdenServicio existente = obtener(orden.getCodigo());
        existente.validarEliminacion();
        dao.delete(existente);
    }

    public void entregar(OrdenServicio orden) throws SQLException {
        OrdenServicio existente = obtener(orden.getCodigo());
        existente.entregar();
        dao.entregar(existente.getCodigo());
    }

    private OrdenServicio obtener(String codigo) throws SQLException {
        OrdenServicio orden = buscar(codigo);
        if (orden == null) throw new IllegalArgumentException("La orden no existe.");
        return orden;
    }
}
