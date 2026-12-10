package cl.duoc.fooddesk.dao;

import cl.duoc.fooddesk.conexion.ConexionBD;
import cl.duoc.fooddesk.model.Cliente;
import cl.duoc.fooddesk.model.Pedido;
import cl.duoc.fooddesk.model.PedidoDespacho;
import cl.duoc.fooddesk.model.PedidoRetiro;
import cl.duoc.fooddesk.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        List<Pedido> pedidos = new ArrayList<>();

        String sql = "SELECT p.id, p.codigo, p.fecha_registro, p.estado, p.tipo_pedido, " +
                "c.rut, c.nombre_completo, c.telefono, c.correo, " +
                "pr.hora_retiro, pr.nombre_persona_retira, " +
                "pd.direccion, pd.distancia_km " +
                "FROM pedido p " +
                "JOIN cliente c ON p.rut_cliente = c.rut " +
                "LEFT JOIN pedido_retiro pr ON p.id = pr.id_pedido " +
                "LEFT JOIN pedido_despacho pd ON p.id = pd.id_pedido " +
                "ORDER BY p.id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo_pedido");

                Timestamp fecha = rs.getTimestamp("fecha_registro");

                Pedido pedido;

                if (tipo.equals("Retiro")) {
                    Timestamp hora = rs.getTimestamp("hora_retiro");

                    pedido = new PedidoRetiro(
                            codigo,
                            fecha.toLocalDateTime(),
                            cliente,
                            hora.toLocalDateTime(),
                            rs.getString("nombre_persona_retira")
                    );

                } else if (tipo.equals("Despacho")) {

                    pedido = new PedidoDespacho(
                            codigo,
                            fecha.toLocalDateTime(),
                            cliente,
                            rs.getString("direccion"),
                            rs.getDouble("distancia_km")
                    );

                } else {
                    throw new PersistenciaException("El tipo de pedido no es valido.");
                }

                pedido.setId(rs.getInt("id"));
                pedido.setEstado(rs.getString("estado"));

                String sqlDetalle = "SELECT dp.id_producto, dp.cantidad, " +
                        "pr.nombre, pr.descripcion, pr.precio " +
                        "FROM detalle_pedido dp " +
                        "JOIN producto pr ON dp.id_producto = pr.id " +
                        "WHERE dp.id_pedido = ?";

                try (PreparedStatement psDetalle = con.prepareStatement(sqlDetalle)) {
                    psDetalle.setInt(1, pedido.getId());

                    try (ResultSet rsDetalle = psDetalle.executeQuery()) {
                        while (rsDetalle.next()) {
                            Producto producto = new Producto(
                                    rsDetalle.getInt("id_producto"),
                                    rsDetalle.getString("nombre"),
                                    rsDetalle.getString("descripcion"),
                                    rsDetalle.getDouble("precio")
                            );

                            pedido.agregarProducto(
                                    producto,
                                    rsDetalle.getInt("cantidad")
                            );
                        }
                    }
                }

                pedidos.add(pedido);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los pedidos.", e);
        }

        return pedidos;
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        String sql = "INSERT INTO pedido " +
                "(codigo, fecha_registro, rut_cliente, estado, tipo_pedido) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                String tipo;

                if (pedido instanceof PedidoRetiro) {
                    tipo = "Retiro";
                } else if (pedido instanceof PedidoDespacho) {
                    tipo = "Despacho";
                } else {
                    throw new PersistenciaException("El tipo de pedido no es valido.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, pedido.getCodigo());
                    ps.setTimestamp(2, Timestamp.valueOf(pedido.getFechaRegistro()));
                    ps.setString(3, pedido.getCliente().getRut());
                    ps.setString(4, pedido.getEstado());
                    ps.setString(5, tipo);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            pedido.setId(rs.getInt(1));
                        }
                    }
                }

                insertarTipoPedido(con, pedido);
                guardarDetalles(con, pedido);

                con.commit();

            } catch (SQLException | PersistenciaException e) {
                con.rollback();

                if (e instanceof PersistenciaException) {
                    throw (PersistenciaException) e;
                }

                throw new PersistenciaException("Error al insertar el pedido.", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el pedido.", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        String sql = "UPDATE pedido SET fecha_registro = ?, rut_cliente = ?, " +
                "estado = ?, tipo_pedido = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                String tipo;

                if (pedido instanceof PedidoRetiro) {
                    tipo = "Retiro";
                } else if (pedido instanceof PedidoDespacho) {
                    tipo = "Despacho";
                } else {
                    throw new PersistenciaException("El tipo de pedido no es valido.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setTimestamp(1, Timestamp.valueOf(pedido.getFechaRegistro()));
                    ps.setString(2, pedido.getCliente().getRut());
                    ps.setString(3, pedido.getEstado());
                    ps.setString(4, tipo);
                    ps.setInt(5, pedido.getId());

                    ps.executeUpdate();
                }

                String sqlRetiro = "DELETE FROM pedido_retiro WHERE id_pedido = ?";
                String sqlDespacho = "DELETE FROM pedido_despacho WHERE id_pedido = ?";

                try (PreparedStatement ps = con.prepareStatement(sqlRetiro)) {
                    ps.setInt(1, pedido.getId());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlDespacho)) {
                    ps.setInt(1, pedido.getId());
                    ps.executeUpdate();
                }

                insertarTipoPedido(con, pedido);

                String sqlEliminarDetalles = "DELETE FROM detalle_pedido WHERE id_pedido = ?";

                try (PreparedStatement ps = con.prepareStatement(sqlEliminarDetalles)) {
                    ps.setInt(1, pedido.getId());
                    ps.executeUpdate();
                }

                guardarDetalles(con, pedido);

                con.commit();

            } catch (SQLException | PersistenciaException e) {
                con.rollback();

                if (e instanceof PersistenciaException) {
                    throw (PersistenciaException) e;
                }

                throw new PersistenciaException("Error al actualizar el pedido.", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el pedido.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                String[] tablas = {
                        "detalle_pedido",
                        "pedido_retiro",
                        "pedido_despacho"
                };

                for (String tabla : tablas) {
                    String sql = "DELETE FROM " + tabla + " WHERE " +
                            (tabla.equals("detalle_pedido") ? "id_pedido" : "id_pedido") + " = ?";

                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }

                String sql = "DELETE FROM pedido WHERE id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw new PersistenciaException("Error al eliminar el pedido.", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el pedido.", e);
        }
    }

    private void insertarTipoPedido(Connection con, Pedido pedido)
            throws SQLException, PersistenciaException {

        if (pedido instanceof PedidoRetiro) {
            PedidoRetiro retiro = (PedidoRetiro) pedido;

            String sql = "INSERT INTO pedido_retiro " +
                    "(id_pedido, hora_retiro, nombre_persona_retira) VALUES (?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pedido.getId());
                ps.setTimestamp(2, Timestamp.valueOf(retiro.getHoraRetiro()));
                ps.setString(3, retiro.getNombrePersonaRetira());
                ps.executeUpdate();
            }

        } else if (pedido instanceof PedidoDespacho) {
            PedidoDespacho despacho = (PedidoDespacho) pedido;

            String sql = "INSERT INTO pedido_despacho " +
                    "(id_pedido, direccion, distancia_km) VALUES (?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pedido.getId());
                ps.setString(2, despacho.getDireccion());
                ps.setDouble(3, despacho.getDistanciaKm());
                ps.executeUpdate();
            }

        } else {
            throw new PersistenciaException("El tippo de pedido no es valido.");
        }
    }
    private void guardarDetalles(Connection con, Pedido pedido) throws SQLException {
        String sql = "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < pedido.getProductos().size(); i++) {
                ps.setInt(1, pedido.getId());
                ps.setInt(2, pedido.getProductos().get(i).getId());
                ps.setInt(3, pedido.getCantidades().get(i));
                ps.executeUpdate();
            }
        }
    }
}