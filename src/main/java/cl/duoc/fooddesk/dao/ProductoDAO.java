package cl.duoc.fooddesk.dao;
import cl.duoc.fooddesk.model.Producto;
import java.util.List;

public interface ProductoDAO {

    List<Producto> obtenerTodos() throws PersistenciaException;

    void insertar(Producto producto) throws PersistenciaException;
    void actualizar(Producto producto) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
