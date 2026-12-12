package cl.duoc.fooddesk.repository;

import cl.duoc.fooddesk.dao.ClienteDAO;
import cl.duoc.fooddesk.dao.ClienteDAOImpl;
import cl.duoc.fooddesk.dao.ProductoDAO;
import cl.duoc.fooddesk.dao.ProductoDAOImpl;
import cl.duoc.fooddesk.dao.PedidoDAO;
import cl.duoc.fooddesk.dao.PedidoDAOImpl;
import cl.duoc.fooddesk.dao.PersistenciaException;
import cl.duoc.fooddesk.model.Cliente;
import cl.duoc.fooddesk.model.Producto;
import cl.duoc.fooddesk.model.Pedido;
import java.util.List;

public class FoodDeskRepository {

    private ClienteDAO clienteDAO;
    private ProductoDAO productoDAO;
    private PedidoDAO pedidoDAO;

    public FoodDeskRepository() {
        clienteDAO = new ClienteDAOImpl();
        productoDAO = new ProductoDAOImpl();
        pedidoDAO = new PedidoDAOImpl();
    }

    public List<Cliente> obtenerClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException {
        clienteDAO.eliminar(rut);
    }


    public List<Producto> obtenerProductos() throws PersistenciaException {
        return productoDAO.obtenerTodos();
    }

    public void insertarProducto(Producto producto) throws PersistenciaException {
        productoDAO.insertar(producto);
    }

    public void actualizarProducto(Producto producto) throws PersistenciaException {
        productoDAO.actualizar(producto);
    }

    public void eliminarProducto(int id) throws PersistenciaException {
        productoDAO.eliminar(id);
    }


    public List<Pedido> obtenerPedidos() throws PersistenciaException {
        return pedidoDAO.obtenerTodos();
    }

    public void insertarPedido(Pedido pedido) throws PersistenciaException {
        pedidoDAO.insertar(pedido);
    }

    public void actualizarPedido(Pedido pedido) throws PersistenciaException {
        pedidoDAO.actualizar(pedido);
    }

    public void eliminarPedido(int id) throws PersistenciaException {
        pedidoDAO.eliminar(id);
    }
}
