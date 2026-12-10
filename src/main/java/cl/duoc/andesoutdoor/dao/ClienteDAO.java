package cl.duoc.andesoutdoor.dao;

import cl.duoc.andesoutdoor.model.Cliente;
import java.util.List;

/**
 * Operaciones de almacenamiento de clientes.
 */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    /** Modifica nombre y teléfono del cliente con el mismo RUT (el RUT no se edita). */
    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
