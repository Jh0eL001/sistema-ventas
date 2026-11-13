package proyecto.dao;

/**
 *
 * @author carly
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Cliente;

public class ClienteDAO {

    public boolean registrarCliente(Cliente c) {
        String sql = "INSERT INTO clientes (nombre, ci, telefono, direccion, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre()); ps.setString(2, c.getCi());
            ps.setString(3, c.getTelefono()); ps.setString(4, c.getDireccion());
            ps.setString(5, c.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al registrar cliente: " + e.getMessage());
            return false;
        }
    }

    public List<Cliente> listarClientes() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes ORDER BY id DESC";
        try (Connection con = ConexionBD.conectar(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("ci"), 
                                      rs.getString("telefono"), rs.getString("direccion"), rs.getString("email")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }
}