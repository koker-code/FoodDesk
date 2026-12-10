package cl.duoc.fooddesk.dao;

import cl.duoc.fooddesk.conexion.ConexionBD;
import cl.duoc.fooddesk.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {

        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT rut, nombre_completo, telefono, correo "
                + "FROM cliente ORDER BY nombre_completo";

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

                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los clientes", e);
        }

        return clientes;
    }
    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {

        String sql = "INSERT INTO cliente "
                + "(rut, nombre_completo, telefono, correo) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el cliente", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {

        String sql = "UPDATE cliente SET nombre_completo = ?, "
                + "telefono = ?, correo = ? WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {

        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente", e);
        }
    }
}