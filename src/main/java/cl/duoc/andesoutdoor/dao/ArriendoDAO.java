package cl.duoc.andesoutdoor.dao;

import cl.duoc.andesoutdoor.model.ArriendoEquipo;
import java.util.List;

/**
 * Operaciones de almacenamiento de arriendos.
 */
public interface ArriendoDAO {

    List<ArriendoEquipo> obtenerTodos() throws PersistenciaException;

    /** @return el arriendo con ese código, o null si no existe. */
    ArriendoEquipo buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(ArriendoEquipo arriendo) throws PersistenciaException;

    /** Modifica el arriendo con el mismo código (el código y el tipo no se editan). */
    void actualizar(ArriendoEquipo arriendo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    /** @return cantidad de arriendos (en cualquier estado) que tiene el cliente. */
    int contarPorCliente(String rut) throws PersistenciaException;

    /** @return cantidad de arriendos del tipo que no están Devueltos (Reservados o Retirados). */
    int contarVigentesPorTipo(String tipo) throws PersistenciaException;
}
