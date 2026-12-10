package cl.duoc.fooddesk.dao;

import cl.duoc.fooddesk.conexion.ConexionBD;
import cl.duoc.fooddesk.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {

        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT id, nombre, descripcion, precio "
                + "FROM producto ORDER BY id";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Producto producto = new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getDouble("precio")
                );

                productos.add(producto);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los productos", e);
        }

        return productos;
    }
    @Override
    public void insertar(Producto producto) throws PersistenciaException {

        String sql = "INSERT INTO producto (nombre, descripcion, precio) "
                + "VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    producto.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el producto", e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {

        String sql = "UPDATE producto SET nombre = ?, descripcion = ?, "
                + "precio = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());
            ps.setInt(4, producto.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el producto", e);
        }
    }
    @Override
    public void eliminar(int id) throws PersistenciaException {

        String sql = "DELETE FROM producto WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el producto", e);
        }
    }
}