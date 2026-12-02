package proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Cliente;

public class ClienteDAO {

    public boolean registrarCliente(Cliente c) {
        String sql = "INSERT INTO clientes (nombre, ci, telefono, direccion, email, clasificacion) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getCi());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getDireccion());
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getClasificacion() != null ? c.getClasificacion() : "ocasional");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar cliente: " + e.getMessage());
            return false;
        }
    }

    public void recalcularClasificacionClientes() {
        String sql = "UPDATE clientes c "
                + "LEFT JOIN ("
                + "    SELECT cliente_id, COUNT(*) AS cant_pedidos, COALESCE(SUM(total), 0) AS monto_total "
                + "    FROM pedidos WHERE estado != 'cancelado' GROUP BY cliente_id"
                + ") p ON c.id = p.cliente_id "
                + "SET c.clasificacion = CASE "
                + "    WHEN COALESCE(p.monto_total, 0) >= 1000 OR COALESCE(p.cant_pedidos, 0) >= 5 THEN 'VIP' "
                + "    WHEN COALESCE(p.monto_total, 0) >= 300 OR COALESCE(p.cant_pedidos, 0) >= 2 THEN 'frecuente' "
                + "    ELSE 'ocasional' "
                + "END";
        try (Connection con = ConexionBD.conectar();
             Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            System.out.println("Error al recalcular clasificacion de clientes: " + e.getMessage());
        }
    }

    public List<Cliente> listarClientes() {
        recalcularClasificacionClientes();
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, ci, telefono, direccion, email, clasificacion FROM clientes ORDER BY id DESC";
        try (Connection con = ConexionBD.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("ci"),
                        rs.getString("telefono"),
                        rs.getString("direccion"),
                        rs.getString("email"),
                        rs.getString("clasificacion")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.getMessage());
        }
        return lista;
    }
}