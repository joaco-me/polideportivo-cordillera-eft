package cl.cordillera.voley.dao;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ValidacionException;
import cl.cordillera.voley.model.Equipo;
import cl.cordillera.voley.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    @Override
    public List<Equipo> listarTodos() throws PersistenciaException {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT id_equipo, nombre, rama, delegado, telefono FROM equipo ORDER BY nombre ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearEquipo(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar los equipos desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public Equipo buscarPorId(int id) throws PersistenciaException {
        String sql = "SELECT id_equipo, nombre, rama, delegado, telefono FROM equipo WHERE id_equipo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEquipo(rs);
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar equipo con ID " + id, e);
        }
        return null;
    }

    @Override
    public boolean existePorNombre(String nombre) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM equipo WHERE LOWER(nombre) = LOWER(?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar existencia del equipo.", e);
        }
    }

    @Override
    public void guardar(Equipo equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo (nombre, rama, delegado, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, equipo.getNombre());
            ps.setString(2, equipo.getRama());
            ps.setString(3, equipo.getDelegado());
            ps.setString(4, equipo.getTelefono());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el equipo en la base de datos.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    equipo.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el equipo: " + e.getMessage(), e);
        }
    }

    private Equipo mapearEquipo(ResultSet rs) throws SQLException, ValidacionException {
        return new Equipo(
                rs.getInt("id_equipo"),
                rs.getString("nombre"),
                rs.getString("rama"),
                rs.getString("delegado"),
                rs.getString("telefono")
        );
    }

}
