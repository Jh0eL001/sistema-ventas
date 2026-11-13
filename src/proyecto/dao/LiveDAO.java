package proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Live;

public class LiveDAO {

    public boolean guardar(Live live) {
        String sql = "INSERT INTO lives (titulo, anfitrion, fecha_inicio, hora_inicio, hora_fin, estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, live.getTitulo());
            ps.setString(2, live.getAnfitrion());
            ps.setDate(3, java.sql.Date.valueOf(live.getFechaInicio()));
            ps.setTime(4, java.sql.Time.valueOf(live.getHoraInicio()));
            ps.setTime(5, java.sql.Time.valueOf(live.getHoraFin()));
            ps.setString(6, live.getEstado());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al guardar en BD: " + e.getMessage());
            return false;
        }
    }

    public boolean existeCruce(String anfitrion, LocalDate fecha, LocalTime nuevoInicio, LocalTime nuevoFin) {
        String sql = "SELECT COUNT(*) FROM lives WHERE anfitrion = ? AND fecha_inicio = ? AND hora_inicio < ? AND hora_fin > ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, anfitrion);
            ps.setDate(2, java.sql.Date.valueOf(fecha));
            ps.setTime(3, java.sql.Time.valueOf(nuevoFin));
            ps.setTime(4, java.sql.Time.valueOf(nuevoInicio));
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al validar horario: " + e.getMessage());
            return false;
        }
    }

    public boolean cambiarEstado(int idLive, String nuevoEstado) {
        String sql = "UPDATE lives SET estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idLive);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al cambiar estado: " + e.getMessage());
            return false;
        }
    }

    public List<Live> obtenerLivesActivos() {
        List<Live> lista = new ArrayList<>();
        String sql = "SELECT id, titulo, anfitrion, fecha_inicio, hora_inicio, hora_fin, estado FROM lives WHERE estado != 'CERRADO'";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Live l = new Live();
                l.setId(rs.getInt("id"));
                l.setTitulo(rs.getString("titulo"));
                l.setAnfitrion(rs.getString("anfitrion"));
                l.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
                l.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                l.setHoraFin(rs.getTime("hora_fin") != null ? rs.getTime("hora_fin").toLocalTime() : null);
                l.setEstado(rs.getString("estado"));
                lista.add(l);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al cargar lives: " + e.getMessage());
        }
        return lista;
    }

    public List<Live> buscarPorAnfitrion(String anfitrion) {
        List<Live> lista = new ArrayList<>();
        String sql = "SELECT id, titulo, anfitrion, fecha_inicio, hora_inicio, hora_fin, estado FROM lives WHERE anfitrion LIKE ? AND estado != 'CERRADO'";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, "%" + anfitrion + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Live l = new Live();
                l.setId(rs.getInt("id"));
                l.setTitulo(rs.getString("titulo"));
                l.setAnfitrion(rs.getString("anfitrion"));
                l.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
                l.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                l.setHoraFin(rs.getTime("hora_fin") != null ? rs.getTime("hora_fin").toLocalTime() : null);
                l.setEstado(rs.getString("estado"));
                lista.add(l);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al buscar: " + e.getMessage());
        }
        return lista;
    }

    public void actualizarEstadosEnTiempoReal() {
        String sqlCerrar = "UPDATE lives SET estado = 'CERRADO' WHERE estado != 'CERRADO' AND (fecha_inicio < CURDATE() OR (fecha_inicio = CURDATE() AND hora_fin <= CURTIME()))";
        String sqlIniciar = "UPDATE lives SET estado = 'EN_CURSO' WHERE estado = 'PROGRAMADO' AND fecha_inicio = CURDATE() AND hora_inicio <= CURTIME() AND hora_fin > CURTIME()";
        
        try (Connection con = ConexionBD.conectar();
             Statement st = con.createStatement()) {
            
            int cerrados = st.executeUpdate(sqlCerrar);
            int iniciados = st.executeUpdate(sqlIniciar);
            
            System.out.println("ACTUALIZACION: " + cerrados + " cerrados, " + iniciados + " iniciados.");
            
        } catch (SQLException e) {
            System.out.println("Error al actualizar estados: " + e.getMessage());
        }
    }

    public List<Live> buscarLivesCerrados(String anfitrion) {
        List<Live> lista = new ArrayList<>();
        String sql = "SELECT id, titulo, anfitrion, fecha_inicio, hora_inicio, hora_fin, estado FROM lives WHERE LOWER(TRIM(anfitrion)) LIKE LOWER(TRIM(?)) AND estado = 'CERRADO' ORDER BY fecha_inicio DESC";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, "%" + anfitrion.trim() + "%");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Live l = new Live();
                l.setId(rs.getInt("id"));
                l.setTitulo(rs.getString("titulo"));
                l.setAnfitrion(rs.getString("anfitrion"));
                l.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
                l.setHoraInicio(rs.getTime("hora_inicio") != null ? rs.getTime("hora_inicio").toLocalTime() : null);
                l.setHoraFin(rs.getTime("hora_fin") != null ? rs.getTime("hora_fin").toLocalTime() : null);
                l.setEstado(rs.getString("estado"));
                lista.add(l);
            }
            System.out.println("Lives cerrados encontrados: " + lista.size());
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al buscar historial: " + e.getMessage());
        }
        return lista;
    }
}