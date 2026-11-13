package proyecto.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import proyecto.conexion.ConexionBD;
import proyecto.modelos.Live;

public class VentaDAO {

    public List<Live> obtenerLivesEnCurso() {
        List<Live> lista = new ArrayList<>();
        String sql = "SELECT id, titulo, anfitrion FROM lives WHERE estado = 'EN_CURSO'";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Live l = new Live();
                l.setId(rs.getInt("id"));
                l.setTitulo(rs.getString("titulo"));
                l.setAnfitrion(rs.getString("anfitrion"));
                lista.add(l);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al cargar lives: " + e.getMessage());
        }
        return lista;
    }

    public Object[][] buscarProductos(String filtro) {
        String sql = "SELECT p.id, p.codigo, p.nombre, p.material, p.precio, " +
                     "(COALESCE((SELECT SUM(CASE WHEN m.tipo_movimiento = 'entrada' THEN m.cantidad ELSE -m.cantidad END) " +
                     "FROM movimientos_inventario m WHERE m.producto_id = p.id), 0) - p.stock_apartado) AS stock_disponible " +
                     "FROM productos p " +
                     "WHERE (p.nombre LIKE ? OR p.codigo LIKE ?) " +
                     "HAVING stock_disponible > 0";
        List<Object[]> lista = new ArrayList<>();
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");
            ps.setString(2, "%" + filtro + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getString("material"),
                    rs.getBigDecimal("precio"),
                    rs.getInt("stock_disponible")
                });
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al buscar productos: " + e.getMessage());
        }
        return lista.toArray(new Object[0][]);
    }

    public boolean procesarTransaccion(int idProducto, int cantidad, String tipo) {
        try (Connection con = ConexionBD.conectar()) {
            if (tipo.equals("APARTADO")) {
                String sql = "UPDATE productos SET stock_apartado = stock_apartado + ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, cantidad);
                    ps.setInt(2, idProducto);
                    return ps.executeUpdate() > 0;
                }
            } else {
                String sql = "INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, usuario_id) VALUES (?, 'salida', ?, 'Venta en Live', 1)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idProducto);
                    ps.setInt(2, cantidad);
                    return ps.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error en transacción: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarVenta(int liveId, String nombreProducto, int cantidad, BigDecimal precioUnitario, String tipo) {
        String sql = "INSERT INTO ventas_live (live_id, producto_nombre, cantidad, precio_unitario, tipo) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, liveId);
            ps.setString(2, nombreProducto);
            ps.setInt(3, cantidad);
            ps.setBigDecimal(4, precioUnitario);
            ps.setString(5, tipo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al registrar venta: " + e.getMessage());
            return false;
        }
    }

    public int liberarApartadosVencidos() {
        String sqlLiberar = "UPDATE productos p " +
                            "INNER JOIN (SELECT producto_nombre, SUM(cantidad) as cant " +
                            "FROM ventas_live WHERE tipo = 'APARTADO' AND fecha_hora <= DATE_SUB(NOW(), INTERVAL 10 SECOND) " +
                            "GROUP BY producto_nombre) AS v " +
                            "ON p.nombre = v.producto_nombre " +
                            "SET p.stock_apartado = GREATEST(0, p.stock_apartado - v.cant)";

        String sqlMarcar = "UPDATE ventas_live SET tipo = 'CANCELADO' " +
                           "WHERE tipo = 'APARTADO' AND fecha_hora <= DATE_SUB(NOW(), INTERVAL 10 SECOND)";

        try (Connection con = ConexionBD.conectar(); Statement st = con.createStatement()) {
            int liberados = st.executeUpdate(sqlLiberar);
            if (liberados > 0) {
                st.executeUpdate(sqlMarcar);
            }
            return liberados;
        } catch (SQLException e) {
            System.err.println("Error en timer: " + e.getMessage());
            return 0;
        }
    }

    public boolean liberarApartado(int idProducto, int cantidad) {
        String sqlUpdate = "UPDATE productos SET stock_apartado = GREATEST(0, stock_apartado - ?) WHERE id = ?";
        String sqlKardex = "INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, usuario_id) VALUES (?, 'salida', ?, 'Venta en Live (Apartado confirmado)', 1)";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement psUpd = con.prepareStatement(sqlUpdate);
             PreparedStatement psKar = con.prepareStatement(sqlKardex)) {
            psUpd.setInt(1, cantidad);
            psUpd.setInt(2, idProducto);
            psUpd.executeUpdate();

            psKar.setInt(1, idProducto);
            psKar.setInt(2, cantidad);
            return psKar.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}