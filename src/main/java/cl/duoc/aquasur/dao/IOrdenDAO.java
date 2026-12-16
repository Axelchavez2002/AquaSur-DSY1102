package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.model.OrdenServicio;
import java.sql.SQLException;

public interface IOrdenDAO extends ICrudeable<OrdenServicio> {
    void entregar(String codigo) throws SQLException;
}
