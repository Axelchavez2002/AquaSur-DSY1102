package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.Conexion;
import cl.duoc.aquasur.model.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements IClienteDAO {
    @Override
    public void create(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes(rut,nombres,apellidos,telefono,correo) VALUES (?,?,?,?,?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombres());
            ps.setString(3, c.getApellidos());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getCorreo());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Cliente> readAll() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut,nombres,apellidos,telefono,correo FROM clientes ORDER BY apellidos,nombres";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(leerCliente(rs));
        }
        return lista;
    }

    @Override
    public Cliente readById(String rut) throws SQLException {
        String sql = "SELECT rut,nombres,apellidos,telefono,correo FROM clientes WHERE rut=?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerCliente(rs) : null;
            }
        }
    }

    @Override
    public void update(Cliente c) throws SQLException {
        String sql = "UPDATE clientes SET nombres=?,apellidos=?,telefono=?,correo=? WHERE rut=?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombres());
            ps.setString(2, c.getApellidos());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            ps.setString(5, c.getRut());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Cliente c) throws SQLException {
        String sql = "DELETE FROM clientes WHERE rut=?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean tieneOrdenes(String rut) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ordenes WHERE rut_cliente=?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Cliente leerCliente(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString("rut"), rs.getString("nombres"),
                rs.getString("apellidos"), rs.getString("telefono"), rs.getString("correo"));
    }
}
