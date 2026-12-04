package cl.cordillera.voley.dao;

import cl.cordillera.voley.exception.PersistenciaException;
import cl.cordillera.voley.exception.ValidacionException;
import cl.cordillera.voley.model.Entrenamiento;
import cl.cordillera.voley.model.Equipo;
import cl.cordillera.voley.model.PartidoAmistoso;
import cl.cordillera.voley.model.Reserva;
import cl.cordillera.voley.model.Torneo;
import cl.cordillera.voley.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    private static final String SQL_BASE_SELECT =
            "SELECT r.codigo, r.tipo, r.fecha, r.hora_inicio, r.duracion_horas, r.estado, " +
                    "       e.id_equipo, e.nombre AS eq_nombre, e.rama AS eq_rama, e.delegado, e.telefono, " +
                    "       en.numero_jugadores, en.nivel_grupo, " +
                    "       pa.categoria, pa.sets_disputar, " +
                    "       t.equipos_inscritos, t.canchas_utilizadas " +
                    "FROM reserva r " +
                    "INNER JOIN equipo e ON r.id_equipo = e.id_equipo " +
                    "LEFT JOIN entrenamiento en ON r.codigo = en.codigo_reserva " +
                    "LEFT JOIN partido_amistoso pa ON r.codigo = pa.codigo_reserva " +
                    "LEFT JOIN torneo t ON r.codigo = t.codigo_reserva ";

    @Override
    public List<Reserva> listarTodas() throws PersistenciaException {
        List<Reserva> reservas = new ArrayList<>();
        String sql = SQL_BASE_SELECT + "ORDER BY r.fecha ASC, r.hora_inicio ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reservas.add(mapearReserva(rs));
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al obtener las reservas desde la base de datos.", e);
        }
        return reservas;
    }

    @Override
    public Reserva buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_BASE_SELECT + "WHERE r.codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearReserva(rs);
                }
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar la reserva " + codigo, e);
        }
        return null;
    }

    @Override
    public void guardar(Reserva reserva) throws PersistenciaException {
        String sqlReserva = "INSERT INTO reserva (codigo, tipo, fecha, hora_inicio, duracion_horas, estado, id_equipo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlReserva)) {
                ps.setString(1, reserva.getCodigo());
                ps.setString(2, reserva.getTipo());
                ps.setDate(3, Date.valueOf(reserva.getFecha()));
                ps.setTime(4, Time.valueOf(reserva.getHoraInicio()));
                ps.setInt(5, reserva.getDuracionHoras());
                ps.setString(6, reserva.getEstado());
                ps.setInt(7, reserva.getEquipo().getId());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar la reserva.");
                }
            }

            insertarDetalleSubtipo(conn, reserva);
            conn.commit();

        } catch (SQLException | PersistenciaException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al guardar la reserva: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Reserva reserva) throws PersistenciaException {
        String sqlReserva = "UPDATE reserva SET tipo = ?, fecha = ?, hora_inicio = ?, duracion_horas = ?, " +
                "estado = ?, id_equipo = ? WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlReserva)) {
                ps.setString(1, reserva.getTipo());
                ps.setDate(2, Date.valueOf(reserva.getFecha()));
                ps.setTime(3, Time.valueOf(reserva.getHoraInicio()));
                ps.setInt(4, reserva.getDuracionHoras());
                ps.setString(5, reserva.getEstado());
                ps.setInt(6, reserva.getEquipo().getId());
                ps.setString(7, reserva.getCodigo());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontro la reserva " + reserva.getCodigo() + " para actualizar.");
                }
            }

            eliminarDetallesSubtipos(conn, reserva.getCodigo());
            insertarDetalleSubtipo(conn, reserva);

            conn.commit();

        } catch (SQLException | PersistenciaException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al actualizar la reserva: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM reserva WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro la reserva " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reserva: " + e.getMessage(), e);
        }
    }

    private void insertarDetalleSubtipo(Connection conn, Reserva reserva) throws SQLException, PersistenciaException {
        if (reserva instanceof Entrenamiento) {
            Entrenamiento ent = (Entrenamiento) reserva;
            String sql = "INSERT INTO entrenamiento (codigo_reserva, numero_jugadores, nivel_grupo) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, ent.getCodigo());
                ps.setInt(2, ent.getNumeroJugadores());
                ps.setString(3, ent.getNivelGrupo());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de entrenamiento.");
                }
            }
        } else if (reserva instanceof PartidoAmistoso) {
            PartidoAmistoso pa = (PartidoAmistoso) reserva;
            String sql = "INSERT INTO partido_amistoso (codigo_reserva, categoria, sets_disputar) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pa.getCodigo());
                ps.setString(2, pa.getCategoria());
                ps.setInt(3, pa.getSetsDisputar());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de partido amistoso.");
                }
            }
        } else if (reserva instanceof Torneo) {
            Torneo tor = (Torneo) reserva;
            String sql = "INSERT INTO torneo (codigo_reserva, equipos_inscritos, canchas_utilizadas) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tor.getCodigo());
                ps.setInt(2, tor.getEquiposInscritos());
                ps.setInt(3, tor.getCanchasUtilizadas());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle de torneo.");
                }
            }
        }
    }

    private void eliminarDetallesSubtipos(Connection conn, String codigo) throws SQLException {
        String[] tablas = {"entrenamiento", "partido_amistoso", "torneo"};
        for (String tabla : tablas) {
            String sql = "DELETE FROM " + tabla + " WHERE codigo_reserva = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo);
                ps.executeUpdate();
            }
        }
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException, ValidacionException {
        Equipo equipo = new Equipo(
                rs.getInt("id_equipo"),
                rs.getString("eq_nombre"),
                rs.getString("eq_rama"),
                rs.getString("delegado"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        LocalDate fecha = rs.getDate("fecha").toLocalDate();
        LocalTime hora = rs.getTime("hora_inicio").toLocalTime();
        int duracion = rs.getInt("duracion_horas");
        String estado = rs.getString("estado");

        if (Entrenamiento.TIPO.equalsIgnoreCase(tipo)) {
            return new Entrenamiento(
                    codigo, fecha, hora, duracion, estado, equipo,
                    rs.getInt("numero_jugadores"),
                    rs.getString("nivel_grupo")
            );
        } else if (PartidoAmistoso.TIPO.equalsIgnoreCase(tipo)) {
            return new PartidoAmistoso(
                    codigo, fecha, hora, duracion, estado, equipo,
                    rs.getString("categoria"),
                    rs.getInt("sets_disputar")
            );
        } else if (Torneo.TIPO.equalsIgnoreCase(tipo)) {
            return new Torneo(
                    codigo, fecha, hora, duracion, estado, equipo,
                    rs.getInt("equipos_inscritos"),
                    rs.getInt("canchas_utilizadas")
            );
        } else {
            throw new ValidacionException("Tipo de reserva desconocido en BD: " + tipo);
        }
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }
}
