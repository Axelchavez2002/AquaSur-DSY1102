package cl.duoc.aquasur.dao;

import cl.duoc.aquasur.config.Conexion;
import cl.duoc.aquasur.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenDAO implements IOrdenDAO {
    private static final String CONSULTA =
            "SELECT o.codigo,o.fecha_ingreso,o.tipo,o.modalidad,o.estado," +
            "c.rut,c.nombres,c.apellidos,c.telefono,c.correo,p.peso_kg,s.categoria,s.cantidad " +
            "FROM ordenes o JOIN clientes c ON c.rut=o.rut_cliente " +
            "LEFT JOIN lavado_peso p ON p.codigo=o.codigo " +
            "LEFT JOIN lavado_seco s ON s.codigo=o.codigo";

    @Override
    public void create(OrdenServicio o) throws SQLException {
        String sql = "INSERT INTO ordenes(codigo,rut_cliente,fecha_ingreso,tipo,modalidad,estado) VALUES (?,?,?,?,?,?)";
        try (Connection con = Conexion.conectar()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, o.getCodigo());
                    ps.setString(2, o.getCliente().getRut());
                    ps.setDate(3, Date.valueOf(o.getFechaIngreso()));
                    ps.setString(4, o.getTipoServicio().name());
                    ps.setString(5, o.getModalidad().name());
                    ps.setString(6, o.getEstado().name());
                    ps.executeUpdate();
                }
                guardarDetalle(con, o, false);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<OrdenServicio> readAll() throws SQLException {
        List<OrdenServicio> lista = new ArrayList<>();
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(CONSULTA + " ORDER BY o.fecha_ingreso DESC,o.codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(leerOrden(rs));
        }
        return lista;
    }

    @Override
    public OrdenServicio readById(String codigo) throws SQLException {
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(CONSULTA + " WHERE o.codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leerOrden(rs) : null;
            }
        }
    }

    @Override
    public void update(OrdenServicio o) throws SQLException {
        String sql = "UPDATE ordenes SET rut_cliente=?,modalidad=? WHERE codigo=? AND estado='PENDIENTE' AND tipo=? AND fecha_ingreso=?";
        try (Connection con = Conexion.conectar()) {
            con.setAutoCommit(false);
            try {
                // Bloquea la fila y verifica sus datos inmutables en el momento de modificar.
                try (PreparedStatement check = con.prepareStatement("SELECT codigo FROM ordenes WHERE codigo=? AND estado='PENDIENTE' AND tipo=? AND fecha_ingreso=? FOR UPDATE")) {
                    check.setString(1, o.getCodigo());
                    check.setString(2, o.getTipoServicio().name());
                    check.setDate(3, Date.valueOf(o.getFechaIngreso()));
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("La orden no está pendiente o cambió desde que la consultó.");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, o.getCliente().getRut());
                    ps.setString(2, o.getModalidad().name());
                    ps.setString(3, o.getCodigo());
                    ps.setString(4, o.getTipoServicio().name());
                    ps.setDate(5, Date.valueOf(o.getFechaIngreso()));
                    ps.executeUpdate();
                }
                guardarDetalle(con, o, true);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public void delete(OrdenServicio o) throws SQLException {
        String sql = "DELETE FROM ordenes WHERE codigo=? AND estado='PENDIENTE'";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getCodigo());
            if (ps.executeUpdate() != 1) throw new IllegalStateException("La orden ya no existe o está entregada.");
        }
    }

    @Override
    public void entregar(String codigo) throws SQLException {
        String sql = "UPDATE ordenes SET estado='ENTREGADA' WHERE codigo=? AND estado='PENDIENTE'";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() != 1) throw new IllegalStateException("La orden ya no existe o está entregada.");
        }
    }

    private void guardarDetalle(Connection con, OrdenServicio o, boolean modificar) throws SQLException {
        if (o instanceof LavadoPorPeso peso) {
            String sql = modificar ? "UPDATE lavado_peso SET peso_kg=? WHERE codigo=?"
                                   : "INSERT INTO lavado_peso(peso_kg,codigo) VALUES (?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setBigDecimal(1, peso.getPesoKg());
                ps.setString(2, o.getCodigo());
                ps.executeUpdate();
            }
        } else if (o instanceof LavadoEnSeco seco) {
            String sql = modificar ? "UPDATE lavado_seco SET categoria=?,cantidad=? WHERE codigo=?"
                                   : "INSERT INTO lavado_seco(categoria,cantidad,codigo) VALUES (?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, seco.getCategoria().name());
                ps.setInt(2, seco.getCantidad());
                ps.setString(3, o.getCodigo());
                ps.executeUpdate();
            }
        } else {
            throw new IllegalArgumentException("Tipo de servicio inválido.");
        }
    }

    private OrdenServicio leerOrden(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(rs.getString("rut"), rs.getString("nombres"), rs.getString("apellidos"),
                rs.getString("telefono"), rs.getString("correo"));
        String codigo = rs.getString("codigo");
        java.time.LocalDate fecha = rs.getDate("fecha_ingreso").toLocalDate();
        Modalidad modalidad = Modalidad.valueOf(rs.getString("modalidad"));
        Estado estado = Estado.valueOf(rs.getString("estado"));
        TipoServicio tipo = TipoServicio.valueOf(rs.getString("tipo"));

        if (tipo == TipoServicio.PESO) {
            return new LavadoPorPeso(codigo, c, fecha, modalidad, estado, rs.getBigDecimal("peso_kg"));
        }
        return new LavadoEnSeco(codigo, c, fecha, modalidad, estado,
                CategoriaPrenda.valueOf(rs.getString("categoria")), rs.getInt("cantidad"));
    }
}
