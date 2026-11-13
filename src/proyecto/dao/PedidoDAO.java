package proyecto.dao;

/**
 *
 * @author carly
 */

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Pedido;

public class PedidoDAO {

    // Lista los pedidos mostrando el nombre del cliente (JOIN)
    public List<Pedido> listarPedidos() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.id, c.nombre AS cliente, p.fecha, p.estado, p.total " +
                     "FROM pedidos p INNER JOIN clientes c ON p.cliente_id = c.id ORDER BY p.id DESC";
        try (Connection con = ConexionBD.conectar(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Pedido(rs.getInt("id"), rs.getString("cliente"), rs.getString("fecha"), 
                                     rs.getString("estado"), rs.getBigDecimal("total")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // Cambia el estado del pedido (De PENDIENTE a ENVIADO o ENTREGADO)
    public boolean cambiarEstado(int pedidoId, String nuevoEstado) {
        String sql = "UPDATE pedidos SET estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado); ps.setInt(2, pedidoId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}