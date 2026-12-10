package cl.duoc.andesoutdoor.dao;

import cl.duoc.andesoutdoor.conexion.ConexionBD;
import cl.duoc.andesoutdoor.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de ClienteDAO sobre la tabla cliente.
 */
public class ClienteDAOImpl implements ClienteDAO {

    private static final String SQL_SELECT =
            "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";

    private static final String SQL_DELETE = "DELETE FROM cliente WHERE rut = ?";

    /** SQLSTATE de violación de restricción de integridad (llave duplicada o llave foránea). */
    private static final String SQLSTATE_INTEGRIDAD = "23000";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("telefono")));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo obtener los clientes de la base de datos.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (SQLSTATE_INTEGRIDAD.equals(e.getSQLState())) {
                throw new PersistenciaException("Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
            }
            throw new PersistenciaException("No se pudo insertar el cliente en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar el cliente: no existe el RUT " + cliente.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, rut);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar el cliente: no existe el RUT " + rut + ".");
            }
        } catch (SQLException e) {
            if (SQLSTATE_INTEGRIDAD.equals(e.getSQLState())) {
                throw new PersistenciaException(
                        "No se puede eliminar al cliente " + rut + ": tiene arriendos registrados.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el cliente de la base de datos.", e);
        }
    }
}
