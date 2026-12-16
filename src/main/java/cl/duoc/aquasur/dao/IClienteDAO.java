package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.model.Cliente;
import java.sql.SQLException;

public interface IClienteDAO extends ICrudeable<Cliente> {
    boolean tieneOrdenes(String rut) throws SQLException;
}
