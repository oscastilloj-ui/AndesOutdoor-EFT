package cl.duoc.andesoutdoor.repository;

import cl.duoc.andesoutdoor.dao.*;
import cl.duoc.andesoutdoor.model.Cliente;
import cl.duoc.andesoutdoor.model.ArriendoEquipo;
import cl.duoc.andesoutdoor.model.EstadoArriendo;
import cl.duoc.andesoutdoor.service.ArriendoService;
import cl.duoc.andesoutdoor.service.ReglaNegocioException;
import java.util.List;

public final class AndesRepository {
    private final ClienteDAO clientes;
    private final ArriendoService arriendos;

    public AndesRepository() {
        this(new ClienteDAOImpl(), new ArriendoDAOImpl());
    }

    public AndesRepository(ClienteDAO clientes, ArriendoDAO arriendos) {
        this.clientes = clientes;
        this.arriendos = new ArriendoService(arriendos);
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clientes.obtenerTodos();
    }

    public void registrar(Cliente cliente) throws PersistenciaException {
        clientes.insertar(cliente);
    }

    public void actualizar(Cliente cliente) throws PersistenciaException {
        clientes.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws PersistenciaException {
        clientes.eliminar(rut);
    }

    public List<ArriendoEquipo> listarArriendos() throws PersistenciaException {
        return arriendos.listar();
    }

    public void registrar(ArriendoEquipo arriendo) throws PersistenciaException, ReglaNegocioException {
        arriendos.registrar(arriendo);
    }

    public void actualizar(ArriendoEquipo arriendo) throws PersistenciaException, ReglaNegocioException {
        arriendos.actualizar(arriendo);
    }

    public EstadoArriendo avanzarEstado(String codigo) throws PersistenciaException, ReglaNegocioException {
        return arriendos.avanzarEstado(codigo);
    }

    public void eliminarArriendo(String codigo) throws PersistenciaException {
        arriendos.eliminar(codigo);
    }
}
