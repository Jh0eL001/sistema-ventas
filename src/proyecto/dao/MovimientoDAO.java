package proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Movimiento;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MovimientoDAO {

    public boolean registrarMovimiento(Movimiento mov) {
        String sql = "INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, usuario_id) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection con = ConexionBD.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, mov.getProductoId());
            ps.setString(2, mov.getTipoMovimiento());
            ps.setInt(3, mov.getCantidad());
            ps.setString(4, mov.getMotivo());
            ps.setInt(5, mov.getUsuarioId());
            ps.executeUpdate();
            ps.close();
            con.close();
            return true;
        } catch (Exception e) {
            System.out.println("Error al registrar movimiento: " + e.getMessage());
            return false;
        }
    }

    public List<Movimiento> listarMovimientosPorProducto(int productoId) {
        List<Movimiento> lista = new ArrayList<>();
        String sql = "SELECT * FROM movimientos_inventario WHERE producto_id = ? ORDER BY fecha_movimiento DESC";
        try {
            java.sql.Connection con = proyecto.conexion.ConexionBD.conectar();
            java.sql.PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, productoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Movimiento mov = new Movimiento();
                mov.setId(rs.getInt("id"));
                mov.setProductoId(rs.getInt("producto_id"));
                mov.setTipoMovimiento(rs.getString("tipo_movimiento"));
                mov.setCantidad(rs.getInt("cantidad"));
                mov.setMotivo(rs.getString("motivo"));
                mov.setFechaMovimiento(rs.getString("fecha_movimiento"));
                mov.setUsuarioId(rs.getInt("usuario_id"));
                lista.add(mov);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            System.out.println("Error al listar movimientos: " + e.getMessage());
        }
        return lista;
    }
}
