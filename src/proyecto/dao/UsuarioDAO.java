package proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Usuario;

public class UsuarioDAO {

  public Usuario autenticar(String nombreUsuario, String contrasena) {
    String sql = "SELECT id, nombre_usuario, contrasena, rol, activo FROM usuarios WHERE nombre_usuario = ? AND contrasena = ? AND activo = 1";
    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, nombreUsuario);
      ps.setString(2, contrasena);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Usuario(
            rs.getInt("id"),
            rs.getString("nombre_usuario"),
            rs.getString("contrasena"),
            rs.getString("rol"),
            rs.getBoolean("activo")
          );
        }
      }
    } catch (SQLException e) {
      System.out.println("Error al autenticar usuario: " + e.getMessage());
    }
    return null;
  }

  public List<Usuario> listarUsuarios() {
    List<Usuario> lista = new ArrayList<>();
    String sql = "SELECT id, nombre_usuario, contrasena, rol, activo FROM usuarios ORDER BY id ASC";
    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        lista.add(new Usuario(
          rs.getInt("id"),
          rs.getString("nombre_usuario"),
          rs.getString("contrasena"),
          rs.getString("rol"),
          rs.getBoolean("activo")
        ));
      }
    } catch (SQLException e) {
      System.out.println("Error al listar usuarios: " + e.getMessage());
    }
    return lista;
  }

  public boolean registrarUsuario(Usuario u) {
    String sql = "INSERT INTO usuarios (nombre_usuario, contrasena, rol, activo) VALUES (?, ?, ?, ?)";
    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, u.getNombreUsuario());
      ps.setString(2, u.getContrasena());
      ps.setString(3, u.getRol());
      ps.setBoolean(4, u.isActivo());
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      System.out.println("Error al registrar usuario: " + e.getMessage());
      return false;
    }
  }

  public boolean actualizarUsuario(Usuario u) {
    String sql = "UPDATE usuarios SET nombre_usuario = ?, contrasena = ?, rol = ?, activo = ? WHERE id = ?";
    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, u.getNombreUsuario());
      ps.setString(2, u.getContrasena());
      ps.setString(3, u.getRol());
      ps.setBoolean(4, u.isActivo());
      ps.setInt(5, u.getId());
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      System.out.println("Error al actualizar usuario: " + e.getMessage());
      return false;
    }
  }

  public boolean cambiarEstado(int idUsuario, boolean nuevoEstado) {
    String sql = "UPDATE usuarios SET activo = ? WHERE id = ?";
    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setBoolean(1, nuevoEstado);
      ps.setInt(2, idUsuario);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      System.out.println("Error al cambiar estado: " + e.getMessage());
      return false;
    }
  }
}