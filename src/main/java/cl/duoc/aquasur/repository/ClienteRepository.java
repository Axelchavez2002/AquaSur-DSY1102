package cl.duoc.aquasur.repository;

import cl.duoc.aquasur.dao.ClienteDAO;
import cl.duoc.aquasur.dao.IClienteDAO;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.Validacion;
import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {
    private final IClienteDAO dao;

    public ClienteRepository() { this(new ClienteDAO()); }
    public ClienteRepository(IClienteDAO dao) { this.dao = dao; }

    public List<Cliente> listar() throws SQLException { return dao.readAll(); }
    public Cliente buscar(String rut) throws SQLException { return dao.readById(Validacion.rut(rut)); }

    public void guardar(Cliente cliente) throws SQLException {
        if (buscar(cliente.getRut()) != null) throw new IllegalArgumentException("El RUT ya está registrado.");
        dao.create(cliente);
    }

    public void modificar(Cliente cliente) throws SQLException {
        if (buscar(cliente.getRut()) == null) throw new IllegalArgumentException("El cliente no existe.");
        dao.update(cliente);
    }

    public void eliminar(Cliente cliente) throws SQLException {
        cliente.validarEliminacion(dao.tieneOrdenes(cliente.getRut()));
        dao.delete(cliente);
    }
}
