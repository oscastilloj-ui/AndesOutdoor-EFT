package cl.duoc.andesoutdoor.service;

import cl.duoc.andesoutdoor.dao.ArriendoDAO;
import cl.duoc.andesoutdoor.dao.PersistenciaException;
import cl.duoc.andesoutdoor.model.ArriendoEquipo;
import cl.duoc.andesoutdoor.model.EstadoArriendo;

import java.util.List;

/**
 * Reglas de negocio de los arriendos, por sobre el almacenamiento:
 *  - el código no se repite;
 *  - máximo 3 arriendos por cliente (R2);
 *  - capacidad máxima por tipo sin contar los devueltos: 8 carpas, 10 sacos de dormir, 6 cocinillas (R3);
 *  - los estados avanzan en orden: Reservado, Retirado, Devuelto.
 */
public class ArriendoService {

    private final ArriendoDAO dao;

    public ArriendoService(ArriendoDAO dao) {
        this.dao = dao;
    }

    public List<ArriendoEquipo> listar() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void registrar(ArriendoEquipo arriendo) throws PersistenciaException, ReglaNegocioException {
        if (dao.buscarPorCodigo(arriendo.getCodigo()) != null) {
            throw new ReglaNegocioException("Ya existe un arriendo con el código " + arriendo.getCodigo() + ".");
        }
        validarLimiteDelCliente(arriendo);

        int vigentes = dao.contarVigentesPorTipo(arriendo.getTipo());
        if (vigentes >= arriendo.getStockMaximo()) {
            throw new ReglaNegocioException("No hay disponibilidad de equipos tipo " + arriendo.getTipo()
                    + ": ya hay " + vigentes + " arriendos reservados o retirados (máximo "
                    + arriendo.getStockMaximo() + ").");
        }
        dao.insertar(arriendo);
    }

    /**
     * Guarda los cambios de un arriendo existente. El estado no se toma del formulario:
     * se conserva el que ya tiene almacenado.
     */
    public void actualizar(ArriendoEquipo arriendo) throws PersistenciaException, ReglaNegocioException {
        ArriendoEquipo existente = dao.buscarPorCodigo(arriendo.getCodigo());
        if (existente == null) {
            throw new ReglaNegocioException("No existe el arriendo " + arriendo.getCodigo() + ".");
        }
        if (!existente.getCliente().getRut().equals(arriendo.getCliente().getRut())) {
            validarLimiteDelCliente(arriendo);
        }
        arriendo.setEstado(existente.getEstado());
        dao.actualizar(arriendo);
    }

    /** Pasa el arriendo al estado siguiente y lo devuelve. */
    public EstadoArriendo avanzarEstado(String codigo) throws PersistenciaException, ReglaNegocioException {
        ArriendoEquipo arriendo = dao.buscarPorCodigo(codigo);
        if (arriendo == null) {
            throw new ReglaNegocioException("No existe el arriendo " + codigo + ".");
        }
        try {
            arriendo.avanzarEstado();
        } catch (IllegalStateException e) {
            throw new ReglaNegocioException("El arriendo " + codigo + " ya fue devuelto: no se puede avanzar más.");
        }
        dao.actualizar(arriendo);
        return arriendo.getEstado();
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
    }

    private void validarLimiteDelCliente(ArriendoEquipo arriendo)
            throws PersistenciaException, ReglaNegocioException {
        int actuales = dao.contarPorCliente(arriendo.getCliente().getRut());
        if (actuales >= ArriendoEquipo.MAX_ARRIENDOS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente " + arriendo.getCliente().getNombreCompleto()
                    + " ya tiene " + actuales + " arriendos (máximo "
                    + ArriendoEquipo.MAX_ARRIENDOS_POR_CLIENTE + " por cliente).");
        }
    }
}
