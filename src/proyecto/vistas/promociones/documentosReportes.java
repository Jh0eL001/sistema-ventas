/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package proyecto.vistas.promociones;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

import proyecto.conexion.ConexionBD;

/**
 *
 * @author acer
 */
public class documentosReportes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(documentosReportes.class.getName());

    /**
     * Creates new form documentosReportes
     */
    public documentosReportes() {
        initComponents();
        cargarLives();
    }
    private void cargarLives() {

    String sql = "SELECT id, titulo FROM lives ORDER BY fecha_inicio";

    cboLive.removeAllItems();

    try (Connection con = ConexionBD.conectar()) {

        if (con == null) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con la base de datos.");
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                cboLive.addItem(
                        rs.getInt("id") + " - " + rs.getString("titulo")
                );
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Error al cargar los LIVE: " + e.getMessage());
    }
}
    
private void generarCierreLive() {

    if (cboLive.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this,
                "Seleccione un LIVE.");
        return;
    }

    String seleccion = cboLive.getSelectedItem().toString();
    int idLive = Integer.parseInt(seleccion.split(" - ")[0]);

  String sql = "SELECT l.titulo, l.fecha_inicio, "
        + "l.hora_inicio, l.hora_fin, "
        + "COUNT(v.id) AS cantidad_ventas, "
        + "COALESCE(SUM(v.cantidad), 0) AS unidades_vendidas, "
        + "COALESCE(SUM(v.cantidad * v.precio_unitario), 0) AS total_recaudado "
        + "FROM lives l "
        + "LEFT JOIN ventas_live v ON l.id = v.live_id "
        + "WHERE l.id = ? "
        + "GROUP BY l.id, l.titulo, l.fecha_inicio, "
        + "l.hora_inicio, l.hora_fin";

    try (Connection con = ConexionBD.conectar()) {

        if (con == null) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con la base de datos.");
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idLive);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this,
                            "No se encontraron datos del LIVE.");
                    return;
                }

                String nombre = rs.getString("titulo");
java.sql.Date fecha = rs.getDate("fecha_inicio");
java.sql.Time horaInicio = rs.getTime("hora_inicio");
java.sql.Time horaFin = rs.getTime("hora_fin");
                
                int cantidadVentas = rs.getInt("cantidad_ventas");
int unidadesVendidas = rs.getInt("unidades_vendidas");

double total = rs.getDouble("total_recaudado");

double promedio = cantidadVentas > 0
        ? total / cantidadVentas : 0;

                JFileChooser selector = new JFileChooser();

                selector.setSelectedFile(new File(
                        "Cierre_LIVE_" + idLive + ".pdf"));

                if (selector.showSaveDialog(this)
                        != JFileChooser.APPROVE_OPTION) {
                    return;
                }

                File archivo = selector.getSelectedFile();

                if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
                    archivo = new File(
                            archivo.getAbsolutePath() + ".pdf");
                }

                Document documento = new Document();

                try {
                    PdfWriter.getInstance(documento,
                            new FileOutputStream(archivo));

                    documento.open();

                    Font titulo = new Font(Font.HELVETICA,
                            18, Font.BOLD);

                    Paragraph encabezado = new Paragraph(
                            "RESUMEN DE CIERRE DE LIVE", titulo);

                    encabezado.setAlignment(Element.ALIGN_CENTER);
                    documento.add(encabezado);

                    documento.add(new Paragraph(" "));
                    documento.add(new Paragraph(
                            "Identificador del LIVE: " + idLive));

                  documento.add(new Paragraph("Título: " + nombre));

documento.add(new Paragraph("Fecha: " + fecha));

documento.add(new Paragraph("Hora de inicio: " + horaInicio));

documento.add(new Paragraph("Hora de finalización: " + horaFin));

                    documento.add(new Paragraph(" "));
                    documento.add(new Paragraph(
                            "RESUMEN DE VENTAS"));

                    documento.add(new Paragraph(" "));

                    PdfPTable tabla = new PdfPTable(2);
                    tabla.setWidthPercentage(100);

                    tabla.addCell("Concepto");
                    tabla.addCell("Resultado");

                    tabla.addCell("Cantidad de registros de venta");
tabla.addCell(String.valueOf(cantidadVentas));

tabla.addCell("Unidades vendidas");
tabla.addCell(String.valueOf(unidadesVendidas));

                    tabla.addCell("Total recaudado");
                    tabla.addCell(String.format("%.2f Bs.", total));

                    tabla.addCell("Promedio por venta");
                    tabla.addCell(String.format("%.2f Bs.", promedio));

                    documento.add(tabla);

                    documento.add(new Paragraph(" "));
                    Paragraph finalTexto = new Paragraph(
                            "Documento generado por el sistema de ventas.");

                    finalTexto.setAlignment(Element.ALIGN_CENTER);
                    documento.add(finalTexto);

                } finally {
                    if (documento.isOpen()) {
                        documento.close();
                    }
                }

                JOptionPane.showMessageDialog(this,
                        "Resumen de cierre generado correctamente.");
            }
        }

    } catch (SQLException | DocumentException
            | java.io.IOException e) {

        JOptionPane.showMessageDialog(this,
                "Error al generar el cierre: " + e.getMessage());
    }
}




private void generarReporteMensual() {

    if (cboMes.getSelectedItem() == null
            || cboAnio.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this,
                "Seleccione el mes y el año.");
        return;
    }

    int mes = cboMes.getSelectedIndex() + 1;
    int anio = Integer.parseInt(
            cboAnio.getSelectedItem().toString());

    String nombreMes = cboMes.getSelectedItem().toString();

    String sql = "SELECT "
            + "(SELECT COUNT(*) FROM ventas_live "
            + "WHERE MONTH(fecha_hora) = ? "
            + "AND YEAR(fecha_hora) = ?) AS cantidad_live, "

            + "(SELECT COALESCE(SUM(cantidad * precio_unitario), 0) "
            + "FROM ventas_live "
            + "WHERE MONTH(fecha_hora) = ? "
            + "AND YEAR(fecha_hora) = ?) AS total_live, "

            + "(SELECT COUNT(*) FROM pedidos "
            + "WHERE MONTH(fecha) = ? "
            + "AND YEAR(fecha) = ?) AS cantidad_tienda, "

            + "(SELECT COALESCE(SUM(total), 0) "
            + "FROM pedidos "
            + "WHERE MONTH(fecha) = ? "
            + "AND YEAR(fecha) = ?) AS total_tienda";

    try (Connection con = ConexionBD.conectar()) {

        if (con == null) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con la base de datos.");
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                ps.setInt(i * 2 - 1, mes);
                ps.setInt(i * 2, anio);
            }

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int cantidadLive = rs.getInt("cantidad_live");
                    double totalLive = rs.getDouble("total_live");

                    int cantidadTienda = rs.getInt("cantidad_tienda");
                    double totalTienda = rs.getDouble("total_tienda");

                    int cantidadTotal = cantidadLive + cantidadTienda;
                    double totalGeneral = totalLive + totalTienda;

                    double promedio = cantidadTotal > 0
                            ? totalGeneral / cantidadTotal : 0;

                    JFileChooser selector = new JFileChooser();
                    selector.setDialogTitle("Guardar reporte mensual");

                    selector.setSelectedFile(
                            new File("Reporte_Mensual_" + mes + "_" + anio + ".pdf"));

                    if (selector.showSaveDialog(this)
                            != JFileChooser.APPROVE_OPTION) {
                        return;
                    }

                    File archivo = selector.getSelectedFile();

                    if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
                        archivo = new File(archivo.getAbsolutePath() + ".pdf");
                    }

                    Document documento = new Document();

                    try {
                        PdfWriter.getInstance(
                                documento,
                                new FileOutputStream(archivo));

                        documento.open();

                        Font titulo = new Font(Font.HELVETICA, 18, Font.BOLD);
                        Font subtitulo = new Font(Font.HELVETICA, 12, Font.BOLD);

                        Paragraph encabezado = new Paragraph(
                                "REPORTE MENSUAL DE VENTAS", titulo);
                        encabezado.setAlignment(Element.ALIGN_CENTER);
                        documento.add(encabezado);

                        documento.add(new Paragraph(" "));
                        documento.add(new Paragraph(
                                "Periodo: " + nombreMes + " de " + anio,
                                subtitulo));

                        documento.add(new Paragraph(" "));
                        documento.add(new Paragraph(
                                "RESUMEN POR CANAL", subtitulo));
                        documento.add(new Paragraph(" "));

                        PdfPTable tabla = new PdfPTable(3);
                        tabla.setWidthPercentage(100);

                        tabla.addCell("Canal");
                        tabla.addCell("Cantidad de registros");
                        tabla.addCell("Total vendido (Bs.)");

                        tabla.addCell("LIVE");
                        tabla.addCell(String.valueOf(cantidadLive));
                        tabla.addCell(String.format("%.2f", totalLive));

                        tabla.addCell("Tienda virtual");
                        tabla.addCell(String.valueOf(cantidadTienda));
                        tabla.addCell(String.format("%.2f", totalTienda));

                        tabla.addCell("TOTAL GENERAL");
                        tabla.addCell(String.valueOf(cantidadTotal));
                        tabla.addCell(String.format("%.2f", totalGeneral));

                        documento.add(tabla);

                        documento.add(new Paragraph(" "));
                        documento.add(new Paragraph(
                                "Promedio por registro: Bs. "
                                + String.format("%.2f", promedio)));

                        documento.add(new Paragraph(" "));
                        documento.add(new Paragraph(
                                "Reporte generado por el sistema de ventas."));

                        documento.close();

                        JOptionPane.showMessageDialog(this,
                                "Reporte mensual PDF generado correctamente.");

                    } catch (Exception e) {
                        if (documento.isOpen()) {
                            documento.close();
                        }

                        JOptionPane.showMessageDialog(this,
                                "Error al generar el PDF: " + e.getMessage());
                    }
                }
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
                "Error al consultar el reporte mensual: " + e.getMessage());
    }
}



private void generarComprobante() {
System.out.println(">>> ENTRO A GENERAR COMPROBANTE <<<");
    String idTexto = txtIdVenta.getText().trim();

    if (idTexto.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Ingrese el ID del pedido.");
        return;
    }

    int idVenta;

    try {
        idVenta = Integer.parseInt(idTexto);
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
                "El ID del pedido debe ser un número.");
        return;
    }

    JFileChooser selector = new JFileChooser();
    selector.setSelectedFile(
            new File("Comprobante_Pedido_" + idVenta + ".pdf"));

    if (selector.showSaveDialog(this)
            != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File archivo = selector.getSelectedFile();

    if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
        archivo = new File(archivo.getAbsolutePath() + ".pdf");
    }

    String sqlVenta = "SELECT p.id, p.fecha, p.estado, "
        + "p.subtotal, p.costo_envio, p.total, "
        + "p.modalidad_entrega, p.detalle_entrega, "
        + "c.nombre, c.ci, c.telefono, c.direccion "
        + "FROM pedidos p "
        + "INNER JOIN clientes c ON p.cliente_id = c.id "
        + "WHERE p.id = ?";

   String sqlDetalle = "SELECT pr.nombre, "
        + "pd.cantidad, "
        + "pd.precio_unitario, "
        + "(pd.cantidad * pd.precio_unitario) AS subtotal "
        + "FROM pedido_detalle pd "
        + "INNER JOIN productos pr ON pd.producto_id = pr.id "
        + "WHERE pd.pedido_id = ?";

    try (Connection con = ConexionBD.conectar()) {

        if (con == null) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar con la base de datos.");
            return;
        }

        System.out.println(">>> EJECUTANDO CONSULTA DEL PEDIDO <<<");
System.out.println(sqlVenta);
        try (PreparedStatement ps = con.prepareStatement(sqlVenta)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this,
                            "No existe una venta completada con ese ID.");
                    return;
                }

                Document documento = new Document();

                try {
                    PdfWriter.getInstance(documento,
                            new FileOutputStream(archivo));

                    documento.open();

                    Font titulo = new Font(Font.HELVETICA,
                            18, Font.BOLD);

                    Paragraph encabezado = new Paragraph(
                            "COMPROBANTE DE VENTA", titulo);

                    encabezado.setAlignment(Element.ALIGN_CENTER);
                    documento.add(encabezado);

                    documento.add(new Paragraph(" "));
                    documento.add(new Paragraph(
                            "Número de venta: " + rs.getInt("id")));

                    documento.add(new Paragraph(
                            "Fecha: " + rs.getTimestamp("fecha")));

                    documento.add(new Paragraph(
                            "Cliente: " + rs.getString("nombre")));
                         

                    documento.add(new Paragraph(" "));
                    documento.add(new Paragraph("DETALLE DE PRODUCTOS"));
                    documento.add(new Paragraph(" "));

                    PdfPTable tabla = new PdfPTable(4);
                    tabla.setWidthPercentage(100);

                    tabla.addCell("Producto");
                    tabla.addCell("Cantidad");
                    tabla.addCell("Precio unitario");
                    tabla.addCell("Subtotal");

                    try (PreparedStatement psDetalle =
                            con.prepareStatement(sqlDetalle)) {

                        psDetalle.setInt(1, idVenta);
System.out.println(">>> EJECUTANDO CONSULTA DEL DETALLE <<<");
System.out.println(sqlDetalle);
                        try (ResultSet rd = psDetalle.executeQuery()) {

                            while (rd.next()) {

                                tabla.addCell(rd.getString("nombre"));

                                tabla.addCell(String.valueOf(
                                        rd.getInt("cantidad")));

                                tabla.addCell(String.format("%.2f Bs.",
                                        rd.getDouble("precio_unitario")));

                                tabla.addCell(String.format("%.2f Bs.",
                                        rd.getDouble("subtotal")));
                            }
                        }
                    }

                    documento.add(tabla);
                    documento.add(new Paragraph(" "));

                    Paragraph total = new Paragraph(
                            "TOTAL: "
                            + String.format("%.2f Bs.",
                                    rs.getDouble("total")));

                    total.setAlignment(Element.ALIGN_RIGHT);
                    documento.add(total);

                    documento.add(new Paragraph(" "));
                    Paragraph finalTexto = new Paragraph(
                            "¡Gracias por su compra!");

                    finalTexto.setAlignment(Element.ALIGN_CENTER);
                    documento.add(finalTexto);

                } finally {
                    if (documento.isOpen()) {
                        documento.close();
                    }
                }
            }
        }

        JOptionPane.showMessageDialog(this,
                "Comprobante generado correctamente.");

    } catch (SQLException | DocumentException
            | java.io.IOException e) {

        JOptionPane.showMessageDialog(this,
                "Error al generar el comprobante: "
                + e.getMessage());
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        lblComprobante = new javax.swing.JLabel();
        txtIdVenta = new javax.swing.JTextField();
        btnGenerarComprobante = new javax.swing.JButton();
        btnGenerarCierreLive = new javax.swing.JButton();
        lblCierreLive = new javax.swing.JLabel();
        btnGenerarReporteMensual = new javax.swing.JButton();
        cboLive = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cboMes = new javax.swing.JComboBox<>();
        cboAnio = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("DOCUMENTACION DE REPORTES");

        lblComprobante.setText("COMPROBANTE");

        btnGenerarComprobante.setText("GENERAR COMPROBANTE");
        btnGenerarComprobante.addActionListener(this::btnGenerarComprobanteActionPerformed);

        btnGenerarCierreLive.setText("GENERAR CIERRE LIVE");
        btnGenerarCierreLive.addActionListener(this::btnGenerarCierreLiveActionPerformed);

        lblCierreLive.setText("Cierre Live");

        btnGenerarReporteMensual.setText("GENERAR REPORTE MENSUAL");
        btnGenerarReporteMensual.addActionListener(this::btnGenerarReporteMensualActionPerformed);

        cboLive.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel2.setText("Reporte Mensual");

        cboMes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre" }));

        cboAnio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2025", "2026", "2027" }));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(276, 276, 276)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(62, 62, 62)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblComprobante)
                            .addComponent(lblCierreLive)
                            .addComponent(jLabel2))
                        .addGap(48, 48, 48)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtIdVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cboLive, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(70, 70, 70)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnGenerarCierreLive)
                                    .addComponent(btnGenerarComprobante)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cboMes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(37, 37, 37)
                                .addComponent(cboAnio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(27, 27, 27)
                                .addComponent(btnGenerarReporteMensual)))))
                .addContainerGap(145, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jLabel1)
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblComprobante)
                    .addComponent(txtIdVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerarComprobante))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCierreLive)
                    .addComponent(cboLive, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerarCierreLive))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cboMes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboAnio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerarReporteMensual))
                .addContainerGap(91, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGenerarComprobanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarComprobanteActionPerformed
        // TODO add your handling code here:
        generarComprobante();
    }//GEN-LAST:event_btnGenerarComprobanteActionPerformed

    private void btnGenerarCierreLiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarCierreLiveActionPerformed
        // TODO add your handling code here:
        generarCierreLive();
    }//GEN-LAST:event_btnGenerarCierreLiveActionPerformed

    private void btnGenerarReporteMensualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarReporteMensualActionPerformed
        // TODO add your handling code here:
        generarReporteMensual();
    }//GEN-LAST:event_btnGenerarReporteMensualActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new documentosReportes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGenerarCierreLive;
    private javax.swing.JButton btnGenerarComprobante;
    private javax.swing.JButton btnGenerarReporteMensual;
    private javax.swing.JComboBox<String> cboAnio;
    private javax.swing.JComboBox<String> cboLive;
    private javax.swing.JComboBox<String> cboMes;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lblCierreLive;
    private javax.swing.JLabel lblComprobante;
    private javax.swing.JTextField txtIdVenta;
    // End of variables declaration//GEN-END:variables
}
