package proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import proyecto.conexion.ConexionBD;

public class PedidoDAO {

    public List<Object[]> listarProductosDisponiblesTienda() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.codigo, p.nombre, p.precio, "
                + "(COALESCE((SELECT SUM(CASE WHEN m.tipo_movimiento = 'entrada' THEN m.cantidad ELSE -m.cantidad END) "
                + "FROM movimientos_inventario m WHERE m.producto_id = p.id), 0) - p.stock_apartado) AS stock_disponible "
                + "FROM productos p "
                + "HAVING stock_disponible > 0 "
                + "ORDER BY p.nombre";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("codigo"),
                    rs.getString("nombre"),
                    rs.getDouble("precio"),
                    rs.getInt("stock_disponible")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar productos disponibles: " + e.getMessage());
        }
        return lista;
    }

    public boolean registrarPedidoCompleto(int clienteId, double subtotal, double costoEnvio, double total,
            String modalidadEntrega, String detalleEntrega, String numTransaccion, String metodoPago,
            double montoPagado, List<Object[]> itemsCarrito) {

        if (itemsCarrito == null || itemsCarrito.isEmpty()) {
            JOptionPane.showMessageDialog(null, "El carrito de compras esta vacio.");
            return false;
        }

        if (Math.abs(montoPagado - total) > 0.01) {
            JOptionPane.showMessageDialog(null, "El monto pagado (Bs. " + String.format("%.2f", montoPagado)
                    + ") no coincide con el total del pedido (Bs. " + String.format("%.2f", total) + ").");
            return false;
        }

        Connection con = null;
        try {
            con = ConexionBD.conectar();
            con.setAutoCommit(false);

            String sqlStock = "SELECT (COALESCE((SELECT SUM(CASE WHEN m.tipo_movimiento = 'entrada' THEN m.cantidad ELSE -m.cantidad END) "
                    + "FROM movimientos_inventario m WHERE m.producto_id = p.id), 0) - p.stock_apartado) AS disponible "
                    + "FROM productos p WHERE p.id = ?";

            for (Object[] item : itemsCarrito) {
                int prodId = (int) item[0];
                String nombreProd = item[1].toString();
                int cantSolicitada = (int) item[2];

                try (PreparedStatement psStock = con.prepareStatement(sqlStock)) {
                    psStock.setInt(1, prodId);
                    try (ResultSet rs = psStock.executeQuery()) {
                        if (!rs.next() || rs.getInt("disponible") < cantSolicitada) {
                            throw new SQLException("Stock insuficiente para el producto: " + nombreProd);
                        }
                    }
                }
            }

            String sqlPedido = "INSERT INTO pedidos (cliente_id, fecha, estado, subtotal, costo_envio, total, "
                    + "modalidad_entrega, detalle_entrega, fecha_limite_deposito) "
                    + "VALUES (?, NOW(), 'pendiente', ?, ?, ?, ?, ?, ?)";

            int pedidoId = -1;
            try (PreparedStatement psPed = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                psPed.setInt(1, clienteId);
                psPed.setDouble(2, subtotal);
                psPed.setDouble(3, costoEnvio);
                psPed.setDouble(4, total);
                psPed.setString(5, modalidadEntrega);
                psPed.setString(6, detalleEntrega);

                if ("DEPOSITO".equals(modalidadEntrega)) {
                    psPed.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now().plusHours(48)));
                } else {
                    psPed.setNull(7, java.sql.Types.TIMESTAMP);
                }

                psPed.executeUpdate();
                try (ResultSet rsKeys = psPed.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        pedidoId = rsKeys.getInt(1);
                    }
                }
            }

            if (pedidoId <= 0) {
                throw new SQLException("No se pudo generar el identificador del pedido.");
            }

            String sqlDetalle = "INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
            String sqlKardex = "INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, usuario_id) "
                    + "VALUES (?, 'salida', ?, ?, 1)";

            try (PreparedStatement psDet = con.prepareStatement(sqlDetalle);
                 PreparedStatement psKar = con.prepareStatement(sqlKardex)) {
                for (Object[] item : itemsCarrito) {
                    int prodId = (int) item[0];
                    int cantidad = (int) item[2];
                    double precioUnit = (double) item[3];

                    psDet.setInt(1, pedidoId);
                    psDet.setInt(2, prodId);
                    psDet.setInt(3, cantidad);
                    psDet.setDouble(4, precioUnit);
                    psDet.addBatch();

                    psKar.setInt(1, prodId);
                    psKar.setInt(2, cantidad);
                    psKar.setString(3, "Venta Tienda Virtual - Pedido #" + pedidoId);
                    psKar.addBatch();
                }
                psDet.executeBatch();
                psKar.executeBatch();
            }

            String sqlPago = "INSERT INTO pagos_tienda (pedido_id, numero_transaccion, metodo_pago, monto_pagado, fecha_pago) "
                    + "VALUES (?, ?, ?, ?, NOW())";
            try (PreparedStatement psPago = con.prepareStatement(sqlPago)) {
                psPago.setInt(1, pedidoId);
                psPago.setString(2, numTransaccion);
                psPago.setString(3, metodoPago);
                psPago.setDouble(4, montoPagado);
                psPago.executeUpdate();
            }

            con.commit();
            new ClienteDAO().recalcularClasificacionClientes();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            JOptionPane.showMessageDialog(null, "Error al procesar el pedido: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public List<Object[]> listarPedidosDetallado() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT p.id, c.id AS cliente_id, c.nombre AS cliente, p.fecha, p.subtotal, p.costo_envio, "
                + "p.total, p.modalidad_entrega, p.detalle_entrega, p.estado, p.fecha_limite_deposito "
                + "FROM pedidos p INNER JOIN clientes c ON p.cliente_id = c.id ORDER BY p.id DESC";
        try (Connection con = ConexionBD.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String alerta = "Normal";
                String modalidad = rs.getString("modalidad_entrega");
                String estado = rs.getString("estado");
                Timestamp limite = rs.getTimestamp("fecha_limite_deposito");
                if ("DEPOSITO".equals(modalidad) && !"entregado".equalsIgnoreCase(estado)
                        && !"cancelado".equalsIgnoreCase(estado) && limite != null
                        && limite.before(Timestamp.valueOf(LocalDateTime.now()))) {
                    alerta = "DEPOSITO VENCIDO";
                }
                lista.add(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("cliente_id"),
                    rs.getString("cliente"),
                    rs.getString("fecha"),
                    rs.getDouble("total"),
                    modalidad,
                    rs.getString("detalle_entrega"),
                    estado,
                    alerta
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar pedidos: " + e.getMessage());
        }
        return lista;
    }

    public boolean avanzarEstadoPedido(int pedidoId) {
        String sqlSelect = "SELECT estado FROM pedidos WHERE id = ?";
        String sqlUpdate = "UPDATE pedidos SET estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement psSel = con.prepareStatement(sqlSelect)) {
            psSel.setInt(1, pedidoId);
            try (ResultSet rs = psSel.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String actual = rs.getString("estado").toLowerCase();
                String siguiente;
                switch (actual) {
                    case "pendiente":
                        siguiente = "confirmado";
                        break;
                    case "confirmado":
                        siguiente = "preparacion";
                        break;
                    case "preparacion":
                        siguiente = "enviado";
                        break;
                    case "enviado":
                        siguiente = "entregado";
                        break;
                    default:
                        JOptionPane.showMessageDialog(null, "El pedido en estado '" + actual + "' no puede avanzar mas.");
                        return false;
                }
                try (PreparedStatement psUpd = con.prepareStatement(sqlUpdate)) {
                    psUpd.setString(1, siguiente);
                    psUpd.setInt(2, pedidoId);
                    return psUpd.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al avanzar estado: " + e.getMessage());
            return false;
        }
    }

    public boolean cancelarPedido(int pedidoId) {
        Connection con = null;
        try {
            con = ConexionBD.conectar();
            con.setAutoCommit(false);

            String estadoActual = "";
            try (PreparedStatement psSel = con.prepareStatement("SELECT estado FROM pedidos WHERE id = ?")) {
                psSel.setInt(1, pedidoId);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    estadoActual = rs.getString("estado").toLowerCase();
                }
            }

            if ("enviado".equals(estadoActual) || "entregado".equals(estadoActual) || "cancelado".equals(estadoActual)) {
                JOptionPane.showMessageDialog(null, "No se puede cancelar un pedido en estado '" + estadoActual + "'.");
                con.rollback();
                return false;
            }

            try (PreparedStatement psUpd = con.prepareStatement("UPDATE pedidos SET estado = 'cancelado' WHERE id = ?")) {
                psUpd.setInt(1, pedidoId);
                psUpd.executeUpdate();
            }

            String sqlItems = "SELECT producto_id, cantidad FROM pedido_detalle WHERE pedido_id = ?";
            String sqlReponer = "INSERT INTO movimientos_inventario (producto_id, tipo_movimiento, cantidad, motivo, usuario_id) "
                    + "VALUES (?, 'entrada', ?, ?, 1)";

            try (PreparedStatement psItems = con.prepareStatement(sqlItems);
                 PreparedStatement psRep = con.prepareStatement(sqlReponer)) {
                psItems.setInt(1, pedidoId);
                try (ResultSet rs = psItems.executeQuery()) {
                    while (rs.next()) {
                        psRep.setInt(1, rs.getInt("producto_id"));
                        psRep.setInt(2, rs.getInt("cantidad"));
                        psRep.setString(3, "Reposicion automatica por cancelacion Pedido #" + pedidoId);
                        psRep.addBatch();
                    }
                }
                psRep.executeBatch();
            }

            con.commit();
            new ClienteDAO().recalcularClasificacionClientes();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            JOptionPane.showMessageDialog(null, "Error al cancelar pedido: " + e.getMessage());
            return false;
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public boolean registrarReclamo(int pedidoId, int clienteId, String descripcion) {
        String sql = "INSERT INTO reclamos (pedido_id, cliente_id, descripcion, estado, fecha_reclamo) VALUES (?, ?, ?, 'ABIERTO', NOW())";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pedidoId);
            ps.setInt(2, clienteId);
            ps.setString(3, descripcion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar reclamo: " + e.getMessage());
            return false;
        }
    }

    public List<Object[]> listarReclamos() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT r.id, r.pedido_id, c.nombre AS cliente, r.descripcion, r.estado, r.fecha_reclamo "
                + "FROM reclamos r INNER JOIN clientes c ON r.cliente_id = c.id ORDER BY r.id DESC";
        try (Connection con = ConexionBD.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id"),
                    rs.getInt("pedido_id"),
                    rs.getString("cliente"),
                    rs.getString("descripcion"),
                    rs.getString("estado"),
                    rs.getString("fecha_reclamo")
                });
            }
        } catch (SQLException e) {
            System.out.println("Error al listar reclamos: " + e.getMessage());
        }
        return lista;
    }
}