package cl.duoc.fooddesk.dao;

import cl.duoc.fooddesk.model.Pedido;
import java.util.List;

public interface PedidoDAO {

    List<Pedido> obtenerTodos() throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
