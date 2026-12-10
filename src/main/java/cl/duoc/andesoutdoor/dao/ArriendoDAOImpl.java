package cl.duoc.andesoutdoor.dao;

import cl.duoc.andesoutdoor.conexion.ConexionBD;
import cl.duoc.andesoutdoor.model.ArriendoEquipo;
import cl.duoc.andesoutdoor.model.Carpa;
import cl.duoc.andesoutdoor.model.Cliente;
import cl.duoc.andesoutdoor.model.Cocinilla;
import cl.duoc.andesoutdoor.model.Combustible;
import cl.duoc.andesoutdoor.model.EstadoArriendo;
import cl.duoc.andesoutdoor.model.Relleno;
import cl.duoc.andesoutdoor.model.SacoDeDormir;
import cl.duoc.andesoutdoor.model.Temporada;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de ArriendoDAO sobre la base de datos andes_outdoor (tabla única arriendo).
 * Las columnas propias de otro tipo quedan en NULL.
 */
public class ArriendoDAOImpl implements ArriendoDAO {

    private static final int TIPO_CARPA = 1;
    private static final int TIPO_SACO = 2;
    private static final int TIPO_COCINILLA = 3;

    private static final String SQL_SELECT =
            "SELECT a.codigo, t.descripcion AS tipo, a.marca, a.modelo, a.dias, a.id_estado, "
          + "a.capacidad_personas, a.temporada, a.temperatura_confort, a.relleno, "
          + "a.cantidad_quemadores, a.combustible, c.rut, c.nombre_completo, c.telefono "
          + "FROM arriendo a JOIN tipo_equipo t ON t.id_tipo = a.id_tipo "
          + "JOIN cliente c ON c.rut = a.rut_cliente";

    private static final String SQL_SELECT_TODOS = SQL_SELECT + " ORDER BY a.codigo";

    private static final String SQL_SELECT_CODIGO = SQL_SELECT + " WHERE a.codigo = ?";

    private static final String SQL_INSERT =
            "INSERT INTO arriendo (codigo, id_tipo, marca, modelo, dias, rut_cliente, id_estado, "
          + "capacidad_personas, temporada, temperatura_confort, relleno, cantidad_quemadores, combustible) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE arriendo SET marca = ?, modelo = ?, dias = ?, rut_cliente = ?, id_estado = ?, "
          + "capacidad_personas = ?, temporada = ?, temperatura_confort = ?, relleno = ?, "
          + "cantidad_quemadores = ?, combustible = ? WHERE codigo = ?";

    private static final String SQL_DELETE = "DELETE FROM arriendo WHERE codigo = ?";

    private static final String SQL_CONTAR_CLIENTE =
            "SELECT COUNT(*) FROM arriendo WHERE rut_cliente = ?";

    private static final String SQL_CONTAR_VIGENTES =
            "SELECT COUNT(*) FROM arriendo a JOIN tipo_equipo t ON t.id_tipo = a.id_tipo "
          + "WHERE t.descripcion = ? AND a.id_estado <> ?";

    @Override
    public List<ArriendoEquipo> obtenerTodos() throws PersistenciaException {
        List<ArriendoEquipo> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_TODOS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo obtener los arriendos de la base de datos.", e);
        }
        return lista;
    }

    @Override
    public ArriendoEquipo buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo buscar el arriendo " + codigo + ".", e);
        }
    }

    @Override
    public void insertar(ArriendoEquipo arriendo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT)) {
            ps.setString(1, arriendo.getCodigo());
            ps.setInt(2, idTipo(arriendo));
            ps.setString(3, arriendo.getMarca());
            ps.setString(4, arriendo.getModelo());
            ps.setInt(5, arriendo.getDias());
            ps.setString(6, arriendo.getCliente().getRut());
            ps.setInt(7, arriendo.getEstado().getId());
            asignarEspecificos(ps, arriendo, 8);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(ArriendoEquipo arriendo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, arriendo.getMarca());
            ps.setString(2, arriendo.getModelo());
            ps.setInt(3, arriendo.getDias());
            ps.setString(4, arriendo.getCliente().getRut());
            ps.setInt(5, arriendo.getEstado().getId());
            asignarEspecificos(ps, arriendo, 6);
            ps.setString(12, arriendo.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo actualizar el arriendo: no existe el código "
                        + arriendo.getCodigo() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el arriendo en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo eliminar el arriendo: no existe el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el arriendo de la base de datos.", e);
        }
    }

    @Override
    public int contarPorCliente(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_CLIENTE)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los arriendos del cliente.", e);
        }
    }

    @Override
    public int contarVigentesPorTipo(String tipo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_VIGENTES)) {
            ps.setString(1, tipo);
            ps.setInt(2, EstadoArriendo.DEVUELTO.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los arriendos vigentes de " + tipo + ".", e);
        }
    }

    /** Construye la subclase correcta a partir de la fila actual. */
    private ArriendoEquipo mapear(ResultSet rs) throws SQLException, PersistenciaException {
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int dias = rs.getInt("dias");
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                rs.getString("telefono"));

        ArriendoEquipo arriendo;
        if (Carpa.TIPO.equals(tipo)) {
            arriendo = new Carpa(codigo, marca, modelo, dias, cliente, rs.getInt("capacidad_personas"),
                    Temporada.valueOf(rs.getString("temporada")));
        } else if (SacoDeDormir.TIPO.equals(tipo)) {
            arriendo = new SacoDeDormir(codigo, marca, modelo, dias, cliente, rs.getInt("temperatura_confort"),
                    Relleno.valueOf(rs.getString("relleno")));
        } else if (Cocinilla.TIPO.equals(tipo)) {
            arriendo = new Cocinilla(codigo, marca, modelo, dias, cliente, rs.getInt("cantidad_quemadores"),
                    Combustible.valueOf(rs.getString("combustible")));
        } else {
            throw new PersistenciaException("No se pudo obtener los arriendos: tipo desconocido '" + tipo + "'.");
        }
        arriendo.setEstado(EstadoArriendo.desdeId(rs.getInt("id_estado")));
        return arriendo;
    }

    private int idTipo(ArriendoEquipo arriendo) throws SQLException {
        if (arriendo instanceof Carpa) {
            return TIPO_CARPA;
        } else if (arriendo instanceof SacoDeDormir) {
            return TIPO_SACO;
        } else if (arriendo instanceof Cocinilla) {
            return TIPO_COCINILLA;
        }
        throw new SQLException("Tipo de equipo no soportado.");
    }

    /**
     * Asigna los 6 parámetros de datos propios, a partir de la posición indicada:
     * capacidad_personas, temporada, temperatura_confort, relleno, cantidad_quemadores, combustible.
     * Los que no corresponden al tipo quedan en NULL.
     */
    private void asignarEspecificos(PreparedStatement ps, ArriendoEquipo arriendo, int desde) throws SQLException {
        ps.setNull(desde, Types.INTEGER);
        ps.setNull(desde + 1, Types.VARCHAR);
        ps.setNull(desde + 2, Types.INTEGER);
        ps.setNull(desde + 3, Types.VARCHAR);
        ps.setNull(desde + 4, Types.INTEGER);
        ps.setNull(desde + 5, Types.VARCHAR);

        if (arriendo instanceof Carpa c) {
            ps.setInt(desde, c.getCapacidadPersonas());
            ps.setString(desde + 1, c.getTemporada().name());
        } else if (arriendo instanceof SacoDeDormir s) {
            ps.setInt(desde + 2, s.getTemperaturaConfort());
            ps.setString(desde + 3, s.getRelleno().name());
        } else if (arriendo instanceof Cocinilla k) {
            ps.setInt(desde + 4, k.getCantidadQuemadores());
            ps.setString(desde + 5, k.getCombustible().name());
        } else {
            throw new SQLException("Tipo de equipo no soportado.");
        }
    }
}
