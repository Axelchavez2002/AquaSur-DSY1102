package cl.duoc.aquasur.dao;

import java.sql.SQLException;
import java.util.List;

public interface ICrudeable<T> {
    void create(T objeto) throws SQLException;
    List<T> readAll() throws SQLException;
    T readById(String id) throws SQLException;
    void update(T objeto) throws SQLException;
    void delete(T objeto) throws SQLException;
}
