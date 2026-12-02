/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package proyecto.vistas.promociones;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import proyecto.conexion.ConexionBD;
import java.sql.Types;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
/**
 *
 * @author acer
 */
public class promociones extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(promociones.class.getName());

    /**
     * Creates new form promociones
     */
    public promociones() {
        initComponents();
        cargarProductos();
    cargarCategorias();
     actualizarCamposAlcance();
     cargarPromociones();
     actualizarConfiguracionCombo();
        cargarLives();

        pack();                    // ajusta la ventana al tamaño de los componentes
        setLocationRelativeTo(null);
        
    }
private void cargarProductos() {
    cboProducto.removeAllItems();
    cboProductoCombo.removeAllItems();

    String sql = "SELECT nombre FROM productos ORDER BY nombre";

    try {
        Connection con = ConexionBD.conectar();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            String nombreProducto = rs.getString("nombre");

            // Productos para promociones normales
            cboProducto.addItem(nombreProducto);

            // Productos para configurar COMBO
            cboProductoCombo.addItem(nombreProducto);
        }

        rs.close();
        ps.close();
        con.close();

    } catch (SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Error al cargar productos: " + e.getMessage()
        );
    }
}
private void agregarProductoCombo() {

  if (cboProductoCombo.getSelectedItem() == null) {
        javax.swing.JOptionPane.showMessageDialog(
            this, "Seleccione un producto"
        );
        return;
    }

    String producto = cboProductoCombo.getSelectedItem().toString();
    int cantidad = (int) spnCantidadCombo.getValue();

    DefaultTableModel modelo =
        (DefaultTableModel) tblDetalleCombo.getModel();

    // Revisar si el producto ya existe
    for (int i = 0; i < modelo.getRowCount(); i++) {

        Object valorProducto = modelo.getValueAt(i, 0);
        Object valorCantidad = modelo.getValueAt(i, 1);

        // Ignorar filas vacías
        if (valorProducto == null || valorCantidad == null) {
            continue;
        }

        if (valorProducto.toString().equals(producto)) {

            int cantidadActual =
                Integer.parseInt(valorCantidad.toString());

            modelo.setValueAt(cantidadActual + cantidad, i, 1);
            return;
        }
    }

    // Agregar producto a la tabla
    modelo.addRow(new Object[]{producto, cantidad});
}

private void guardarDetalleCombo(Connection con, int idPromocion)
        throws SQLException {

    String sqlDetalle = "INSERT INTO promocion_detalle "
            + "(promocion_id, producto_id, cantidad) "
            + "VALUES (?, ?, ?)";

    DefaultTableModel modelo =
            (DefaultTableModel) tblDetalleCombo.getModel();

    try (PreparedStatement psDetalle =
            con.prepareStatement(sqlDetalle)) {

        for (int i = 0; i < modelo.getRowCount(); i++) {

            String nombreProducto =
                    modelo.getValueAt(i, 0).toString();

            int cantidad =
                    Integer.parseInt(
                            modelo.getValueAt(i, 1).toString()
                    );

            int idProducto = obtenerIdProducto(con, nombreProducto);

            if (idProducto <= 0) {
                throw new SQLException(
                        "No se encontró el producto: " + nombreProducto
                );
            }

            psDetalle.setInt(1, idPromocion);
            psDetalle.setInt(2, idProducto);
            psDetalle.setInt(3, cantidad);

            psDetalle.addBatch();
        }

        psDetalle.executeBatch();
    }
}

private void actualizarConfiguracionCombo() {


    if (cboTipoPromocion.getSelectedItem() == null) {
        return;
    }

    String tipo = cboTipoPromocion
            .getSelectedItem().toString();

    boolean esCombo = tipo.equals("COMBO");

    // Controlar el alcance
    cboAlcance.setEnabled(!esCombo);

    if (esCombo) {

        // Deshabilitar los campos de alcance
        cboProducto.setEnabled(false);
        cboCategoria.setEnabled(false);
        txtMontoMinimo.setEnabled(false);

    } else {

        // Recuperar el comportamiento normal
        actualizarCamposAlcance();
    }

    // Configuración de productos del combo
    cboProductoCombo.setEnabled(esCombo);
    spnCantidadCombo.setEnabled(esCombo);
    btnAgregarCombo.setEnabled(esCombo);
    btnQuitarCombo.setEnabled(esCombo);
    tblDetalleCombo.setEnabled(esCombo);
}

private void cargarDetalleCombo(int idPromocion) {

    DefaultTableModel modelo =
            (DefaultTableModel) tblDetalleCombo.getModel();

    modelo.setRowCount(0);

    String sql = "SELECT pr.nombre, pd.cantidad "
            + "FROM promocion_detalle pd "
            + "INNER JOIN productos pr "
            + "ON pd.producto_id = pr.id "
            + "WHERE pd.promocion_id = ?";

    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, idPromocion);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getString("nombre"),
                    rs.getInt("cantidad")
                });
            }
        }

    } catch (SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al cargar productos del combo: "
                + e.getMessage());
    }
}

private void cargarCategorias() {
    cboCategoria.removeAllItems();

    String sql = "SELECT nombre FROM categorias ORDER BY nombre";

    try {
        Connection con = ConexionBD.conectar();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            cboCategoria.addItem(rs.getString("nombre"));
        }

        rs.close();
        ps.close();
        con.close();

    } catch (SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(
            this,
            "Error al cargar categorías: " + e.getMessage()
        );
    }
}
private void actualizarCamposAlcance() {

    String alcance = cboAlcance.getSelectedItem().toString();

    if (alcance.equals("PRODUCTO")) {

        cboProducto.setEnabled(true);
        cboCategoria.setEnabled(false);
        txtMontoMinimo.setEnabled(false);

    } else if (alcance.equals("CATEGORIA")) {

        cboProducto.setEnabled(false);
        cboCategoria.setEnabled(true);
        txtMontoMinimo.setEnabled(false);

    } else if (alcance.equals("MONTO_MINIMO")) {

        cboProducto.setEnabled(false);
        cboCategoria.setEnabled(false);
        txtMontoMinimo.setEnabled(true);
    }
}
private int obtenerIdProducto(String nombre) {

    String sql = "SELECT id FROM productos WHERE nombre = ?";

    try {
        Connection con = ConexionBD.conectar();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, nombre);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int id = rs.getInt("id");

            rs.close();
            ps.close();
            con.close();

            return id;
        }

        rs.close();
        ps.close();
        con.close();

    } catch (SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al obtener producto: " + e.getMessage()
        );
    }

    return -1;
}

private int obtenerIdProducto(Connection con, String nombre)
        throws SQLException {

    String sql = "SELECT id FROM productos WHERE nombre = ?";

    try (PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, nombre);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("id");
            }
        }
    }

    return -1;
}
private int obtenerIdCategoria(String nombre) {

    String sql = "SELECT id FROM categorias WHERE nombre = ?";

    try {
        Connection con = ConexionBD.conectar();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, nombre);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int id = rs.getInt("id");

            rs.close();
            ps.close();
            con.close();

            return id;
        }

        rs.close();
        ps.close();
        con.close();

    } catch (SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al obtener categoría: " + e.getMessage()
        );
    }

    return -1;
}
private void cargarPromociones() {

    DefaultTableModel modelo = new DefaultTableModel();

    modelo.addColumn("ID");
    modelo.addColumn("Nombre");
    modelo.addColumn("Alcance");
    modelo.addColumn("Tipo");
    modelo.addColumn("Valor");
    modelo.addColumn("Inicio");
    modelo.addColumn("Fin");
    modelo.addColumn("Activa");
    modelo.addColumn("Prioridad");

    tblPromociones.setModel(modelo);

    String sql = "SELECT id, nombre, alcance, tipo_promocion, valor, "
               + "fecha_inicio, fecha_fin, activa, prioridad "
               + "FROM promociones ORDER BY id DESC";

    try {
        Connection con = ConexionBD.conectar();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Object[] fila = {
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("alcance"),
                rs.getString("tipo_promocion"),
                rs.getDouble("valor"),
                rs.getDate("fecha_inicio"),
                rs.getDate("fecha_fin"),
                rs.getBoolean("activa") ? "Sí" : "No",
                rs.getInt("prioridad")
            };

            modelo.addRow(fila);
        }

        rs.close();
        ps.close();
        con.close();

    } catch (SQLException e) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al cargar promociones: " + e.getMessage()
        );
    }
}
private void cargarLives() {
        String sql = "SELECT id, titulo FROM lives WHERE estado = 'PROGRAMADO' ORDER BY fecha_inicio, hora_inicio";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            cboLive.removeAllItems();
            cboLive.addItem("Selecciona un LIVE");

            while (rs.next()) {
                cboLive.addItem(rs.getInt("id") + " - " + rs.getString("titulo"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar los LIVE: " + e.getMessage());
        }
    }

    private void mostrarDatosLive() {
        int indice = cboLive.getSelectedIndex();

        if (indice <= 0) {
            lblFechaLive.setText("Fecha: --");
            lblHoraLive.setText("Horario: --");
            return;
        }

        String elemento = cboLive.getSelectedItem().toString();
        int idLive = Integer.parseInt(elemento.split(" - ")[0]);

        String sql = "SELECT fecha_inicio, hora_inicio, hora_fin FROM lives WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idLive);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblFechaLive.setText("Fecha: " + rs.getDate("fecha_inicio").toString());

                    String inicio = rs.getTime("hora_inicio").toString();
                    java.sql.Time horaFin = rs.getTime("hora_fin");
                    String fin = (horaFin != null) ? horaFin.toString() : "No definida";

                    lblHoraLive.setText("Horario: " + inicio + " - " + fin);
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al consultar el LIVE: " + e.getMessage());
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

        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cboAlcance = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cboTipoPromocion = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtValor = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cboProductoCombo = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cboCategoria = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        txtMontoMinimo = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        chkActiva = new javax.swing.JCheckBox();
        jLabel11 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblPromociones = new javax.swing.JTable();
        btnGuardar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        spnCantidadCombo = new javax.swing.JSpinner();
        btnAgregarCombo = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblDetalleCombo = new javax.swing.JTable();
        btnQuitarCombo = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        cboProducto = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        spnFechaInicio = new javax.swing.JSpinner();
        jLabel13 = new javax.swing.JLabel();
        spnFechaFin = new javax.swing.JSpinner();
        chkExclusivaLive = new javax.swing.JCheckBox();
        cboLive = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        lblFechaLive = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        lblHoraLive = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        spnPrioridad = new javax.swing.JSpinner();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Wide Latin", 0, 24)); // NOI18N
        jLabel1.setText("PROMOCIONES");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, -1, -1));

        jLabel2.setText("Nombre de la Promocion");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 50, -1, 74));

        txtNombre.addActionListener(this::txtNombreActionPerformed);
        getContentPane().add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 100, 439, 30));

        jLabel3.setText("Alcance");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 140, -1, -1));

        cboAlcance.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PRODUCTO", "CATEGORIA", "MONTO_MINIMO" }));
        cboAlcance.addActionListener(this::cboAlcanceActionPerformed);
        getContentPane().add(cboAlcance, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 170, -1, -1));

        jLabel4.setText("Tipo de Promocion");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 200, -1, 38));

        cboTipoPromocion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PORCENTAJE", "MONTO_FIJO", "COMBO", "2X1" }));
        cboTipoPromocion.addActionListener(this::cboTipoPromocionActionPerformed);
        getContentPane().add(cboTipoPromocion, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 240, -1, -1));

        jLabel5.setText("Valor");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 210, 73, 24));
        getContentPane().add(txtValor, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 240, 76, -1));

        jLabel6.setText("PRODUCTO");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 90, -1, -1));

        cboProductoCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboProductoCombo.addActionListener(this::cboProductoComboActionPerformed);
        getContentPane().add(cboProductoCombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 110, -1, -1));

        jLabel7.setText("CATEGORIA");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 140, -1, 31));

        cboCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cboCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 170, -1, -1));

        jLabel8.setText("Monto Minimo");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 210, -1, -1));
        getContentPane().add(txtMontoMinimo, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 240, 87, -1));

        jLabel10.setText("Activa");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 220, 59, 26));

        chkActiva.addActionListener(this::chkActivaActionPerformed);
        getContentPane().add(chkActiva, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 230, 21, -1));

        jLabel11.setText("Lista de Promociones");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 540, 133, 32));

        tblPromociones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblPromociones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPromocionesMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblPromociones);

        jScrollPane1.setViewportView(jScrollPane3);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 560, 670, 196));

        btnGuardar.setText("GUARDAR");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        getContentPane().add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 770, -1, -1));

        btnEditar.setText("EDITAR");
        btnEditar.addActionListener(this::btnEditarActionPerformed);
        getContentPane().add(btnEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 770, -1, -1));

        btnEliminar.setText("ELIMINAR");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);
        getContentPane().add(btnEliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 770, -1, -1));

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        getContentPane().add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 770, -1, -1));

        jLabel9.setText("CONFIGURACION DE COMBO");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 60, -1, 28));

        jLabel14.setText("CANTIDAD");
        getContentPane().add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 90, -1, -1));

        spnCantidadCombo.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));
        getContentPane().add(spnCantidadCombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 110, -1, -1));

        btnAgregarCombo.setText("AGREGAR PRODUCTO");
        btnAgregarCombo.addActionListener(this::btnAgregarComboActionPerformed);
        getContentPane().add(btnAgregarCombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 150, -1, -1));

        tblDetalleCombo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Producto", "Cantidad"
            }
        ));
        jScrollPane4.setViewportView(tblDetalleCombo);
        if (tblDetalleCombo.getColumnModel().getColumnCount() > 0) {
            tblDetalleCombo.getColumnModel().getColumn(1).setResizable(false);
        }

        getContentPane().add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 190, 294, 118));

        btnQuitarCombo.setText("QUITAR PRODUCTO");
        btnQuitarCombo.addActionListener(this::btnQuitarComboActionPerformed);
        getContentPane().add(btnQuitarCombo, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 150, -1, -1));

        jLabel15.setText("PRODUCTO");
        getContentPane().add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 150, -1, -1));

        cboProducto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cboProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 170, -1, -1));

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel18.setText("VIGENCIA PROMOCION");
        jPanel1.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel12.setText("Fecha Inicio ");
        jPanel1.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, -1, -1));

        jCheckBox1.setText("Por rango de fechas");
        jPanel1.add(jCheckBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, -1, -1));

        spnFechaInicio.setModel(new javax.swing.SpinnerDateModel());
        jPanel1.add(spnFechaInicio, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, -1, -1));

        jLabel13.setText("Fecha Fin");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 80, -1, -1));

        spnFechaFin.setModel(new javax.swing.SpinnerDateModel());
        jPanel1.add(spnFechaFin, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 110, -1, -1));

        chkExclusivaLive.setText("Exclusivo de LIVE");
        chkExclusivaLive.addActionListener(this::chkExclusivaLiveActionPerformed);
        jPanel1.add(chkExclusivaLive, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 50, -1, -1));

        cboLive.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboLive.addActionListener(this::cboLiveActionPerformed);
        jPanel1.add(cboLive, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 90, -1, -1));

        jLabel17.setText("Selecciona un LIVE");
        jPanel1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 90, -1, -1));

        jLabel16.setText("Fecha LIVE");
        jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 120, -1, -1));

        lblFechaLive.setText("jLabel19");
        jPanel1.add(lblFechaLive, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 150, -1, -1));

        jLabel20.setText("Hora LIVE");
        jPanel1.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 120, -1, -1));

        lblHoraLive.setText("jLabel21");
        jPanel1.add(lblHoraLive, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 150, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, 940, 210));

        jLabel19.setText("Prioridad");
        getContentPane().add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 280, -1, -1));

        spnPrioridad.setModel(new javax.swing.SpinnerNumberModel(1, 1, 5, 1));
        getContentPane().add(spnPrioridad, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 280, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void cboAlcanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboAlcanceActionPerformed
        // TODO add your handling code here:
         actualizarCamposAlcance();
    }//GEN-LAST:event_cboAlcanceActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:
      String nombre = txtNombre.getText().trim();
      int prioridad = ((Number) spnPrioridad.getValue()).intValue();
   String tipoPromocion = cboTipoPromocion.getSelectedItem().toString();

String alcance;

if (tipoPromocion.equals("COMBO")) {
    alcance = "COMBO";
} else {
    alcance = cboAlcance.getSelectedItem().toString();
}
    // VALIDAR NOMBRE Y VALOR
if (nombre.isEmpty()
        || (!tipoPromocion.equals("2X1")
        && txtValor.getText().trim().isEmpty())) {

    javax.swing.JOptionPane.showMessageDialog(
            this,
            "Ingrese el nombre y el valor de la promoción"
    );
    return;
}

    double valor;

   if (tipoPromocion.equals("2X1")) {

    valor = 0;

} else {

    try {
        valor = Double.parseDouble(txtValor.getText().trim());

        if (!Double.isFinite(valor)) {
            throw new NumberFormatException();
        }

    } catch (NumberFormatException e) {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "El valor debe ser un número válido"
        );
        return;
    }
}

    // VALIDAR PRODUCTOS DEL COMBO
    if (tipoPromocion.equals("COMBO")) {

        DefaultTableModel modelo =
                (DefaultTableModel) tblDetalleCombo.getModel();

        if (modelo.getRowCount() == 0) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Debe agregar al menos un producto al COMBO"
            );
            return;
        }
    }
    
    // VALIDAR LIVE
    Integer idLive = null;
    String tipoVigencia;

    if (chkExclusivaLive.isSelected()) {

        tipoVigencia = "LIVE";

        if (cboLive.getSelectedIndex() <= 0
                || cboLive.getSelectedItem() == null) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un LIVE para la promoción"
            );
            return;
        }

        try {
            String seleccionado =
                    cboLive.getSelectedItem().toString();

            idLive = Integer.parseInt(
                    seleccionado.split(" - ")[0]
            );

        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "No se pudo identificar el LIVE seleccionado"
            );
            return;
        }

    } else {
        tipoVigencia = "FECHAS";
    }


    // PREPARAR DATOS DEL ALCANCE
    Integer idProducto = null;
    Integer idCategoria = null;
    Double montoMinimo = null;

    if (alcance.equals("PRODUCTO")) {

        if (cboProducto.getSelectedItem() == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Seleccione un producto"
            );
            return;
        }

    } else if (alcance.equals("CATEGORIA")) {

        if (cboCategoria.getSelectedItem() == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Seleccione una categoría"
            );
            return;
        }

    } else if (alcance.equals("MONTO_MINIMO")) {

        try {
            montoMinimo = Double.parseDouble(
                    txtMontoMinimo.getText().trim()
            );

            if (!Double.isFinite(montoMinimo)) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Ingrese un monto mínimo válido"
            );
            return;
        }

 
   } else if (!alcance.equals("COMBO")) {

    javax.swing.JOptionPane.showMessageDialog(
            this, "Seleccione un alcance válido"
    
        );
        return;
    }

    String sql = "INSERT INTO promociones "
         + "(nombre, alcance, tipo_promocion, valor, "
    + "producto_id, categoria_id, monto_minimo, "
    + "fecha_inicio, fecha_fin, activa, prioridad, "
    + "tipo_vigencia, live_id) "
    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    Connection con = null;

    try {
        con = ConexionBD.conectar();

        if (con == null) {
            throw new SQLException("No se pudo conectar a MariaDB");
        }

        con.setAutoCommit(false);

        // OBTENER IDENTIFICADORES
        if (alcance.equals("PRODUCTO")) {

            String producto =
                    cboProducto.getSelectedItem().toString();

            idProducto = obtenerIdProducto(con, producto);

            if (idProducto <= 0) {
                throw new SQLException(
                        "No se encontró el producto: " + producto
                );
            }

        } else if (alcance.equals("CATEGORIA")) {

            String categoria =
                    cboCategoria.getSelectedItem().toString();

            idCategoria = obtenerIdCategoria(categoria);

            if (idCategoria <= 0) {
                throw new SQLException(
                        "No se encontró la categoría: " + categoria
                );
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                sql,
                java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombre);
            ps.setString(2, alcance);
            ps.setString(3, tipoPromocion);
            ps.setDouble(4, valor);

            // PRODUCTO
            if (idProducto != null) {
                ps.setInt(5, idProducto);
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            // CATEGORIA
            if (idCategoria != null) {
                ps.setInt(6, idCategoria);
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            // MONTO MINIMO
            if (montoMinimo != null) {
                ps.setDouble(7, montoMinimo);
            } else {
                ps.setNull(7, Types.DECIMAL);
            }

            // FECHAS
            java.util.Date fechaInicio =
                    (java.util.Date) spnFechaInicio.getValue();

            java.util.Date fechaFin =
                    (java.util.Date) spnFechaFin.getValue();

            ps.setDate(
                    8,
                    new java.sql.Date(fechaInicio.getTime())
            );

            ps.setDate(
                    9,
                    new java.sql.Date(fechaFin.getTime())
            );

          // ESTADO
ps.setBoolean(10, chkActiva.isSelected());

// PRIORIDAD
ps.setInt(11, prioridad);

// LIVE
ps.setString(12, tipoVigencia);

if (idLive != null) {
    ps.setInt(13, idLive);
} else {
    ps.setNull(13, Types.INTEGER);

}

            // GUARDAR PROMOCION
            int resultado = ps.executeUpdate();

            if (resultado <= 0) {
                throw new SQLException(
                        "No se pudo guardar la promoción"
                );
            }

            // RECUPERAR ID GENERADO
            int idPromocion = -1;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idPromocion = rs.getInt(1);
                }
            }

            // GUARDAR PRODUCTOS DEL COMBO
            if (tipoPromocion.equals("COMBO")) {

                if (idPromocion <= 0) {
                    throw new SQLException(
                            "No se pudo obtener el ID de la promoción"
                    );
                }

                guardarDetalleCombo(con, idPromocion);
            }
        }

        // CONFIRMAR TODOS LOS CAMBIOS
        con.commit();

        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Promoción guardada correctamente"
        );

        cargarPromociones();

    } catch (Exception e) {

        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al guardar promoción: " + e.getMessage()
        );

    } finally {

        if (con != null) {
            try {
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
       
    // LIMPIAR DATOS PRINCIPALES
    txtNombre.setText("");
    txtValor.setText("");
    txtMontoMinimo.setText("");

    // RESTABLECER ALCANCE Y TIPO
    cboTipoPromocion.setSelectedItem("PORCENTAJE");
    cboAlcance.setSelectedItem("PRODUCTO");

    // RESTABLECER PRODUCTO
    if (cboProducto.getItemCount() > 0) {
        cboProducto.setSelectedIndex(0);
    }

    // RESTABLECER CATEGORIA
    if (cboCategoria.getItemCount() > 0) {
        cboCategoria.setSelectedIndex(0);
    }

    // LIMPIAR CONFIGURACION DEL COMBO
    DefaultTableModel modelo =
            (DefaultTableModel) tblDetalleCombo.getModel();

    modelo.setRowCount(0);

    // RESTABLECER PRODUCTO DEL COMBO
    if (cboProductoCombo.getItemCount() > 0) {
        cboProductoCombo.setSelectedIndex(0);
    }

    // RESTABLECER CANTIDAD
    spnCantidadCombo.setValue(1);

    // RESTABLECER FECHAS
    spnFechaInicio.setValue(new java.util.Date());
    spnFechaFin.setValue(new java.util.Date());

    // RESTABLECER ESTADO
    chkActiva.setSelected(true);
    
    // RESTABLECER PRIORIDAD
spnPrioridad.setValue(1);

    // QUITAR SELECCION DE PROMOCIONES
    tblPromociones.clearSelection();

    // ACTUALIZAR CAMPOS HABILITADOS
    actualizarConfiguracionCombo();
    actualizarCamposAlcance();

    // COLOCAR CURSOR EN NOMBRE
    txtNombre.requestFocusInWindow();


    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void tblPromocionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPromocionesMouseClicked
        

    int fila = tblPromociones.getSelectedRow();

    if (fila == -1) {
        return;
    }

    int id = Integer.parseInt(
            tblPromociones.getValueAt(fila, 0).toString()
    );

    String sql = "SELECT p.*, "
            + "pr.nombre AS nombre_producto, "
            + "c.nombre AS nombre_categoria "
            + "FROM promociones p "
            + "LEFT JOIN productos pr ON p.producto_id = pr.id "
            + "LEFT JOIN categorias c ON p.categoria_id = c.id "
            + "WHERE p.id = ?";

    try (Connection con = ConexionBD.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                // DATOS PRINCIPALES
                txtNombre.setText(rs.getString("nombre"));

                String tipoPromocion =
                        rs.getString("tipo_promocion");

                String alcance =
                        rs.getString("alcance");

                // SELECCIONAR TIPO DE PROMOCION
                cboTipoPromocion.setSelectedItem(tipoPromocion);

                // EL COMBO TIENE SU PROPIO ALCANCE INTERNO
                if (!tipoPromocion.equals("COMBO")) {
                    cboAlcance.setSelectedItem(alcance);
                } else {
                    cboAlcance.setSelectedItem("PRODUCTO");
                }

                // VALOR
                String valor = rs.getString("valor");

                txtValor.setText(
                        valor != null ? valor : ""
                );

                // PRODUCTO
                String producto =
                        rs.getString("nombre_producto");

                if (producto != null) {
                    cboProducto.setSelectedItem(producto);
                } else if (cboProducto.getItemCount() > 0) {
                    cboProducto.setSelectedIndex(0);
                }

                // CATEGORIA
                String categoria =
                        rs.getString("nombre_categoria");

                if (categoria != null) {
                    cboCategoria.setSelectedItem(categoria);
                } else if (cboCategoria.getItemCount() > 0) {
                    cboCategoria.setSelectedIndex(0);
                }

                // MONTO MINIMO
                double montoMinimo =
                        rs.getDouble("monto_minimo");

                if (!rs.wasNull()) {
                    txtMontoMinimo.setText(
                            String.valueOf(montoMinimo)
                    );
                } else {
                    txtMontoMinimo.setText("");
                }

                // FECHAS
                java.sql.Date fechaInicio =
                        rs.getDate("fecha_inicio");

                java.sql.Date fechaFin =
                        rs.getDate("fecha_fin");

                if (fechaInicio != null) {
                    spnFechaInicio.setValue(fechaInicio);
                }

                if (fechaFin != null) {
                    spnFechaFin.setValue(fechaFin);
                }

                // ESTADO
                chkActiva.setSelected(
                        rs.getBoolean("activa")
                );
                // PRIORIDAD
spnPrioridad.setValue(rs.getInt("prioridad"));

                // VIGENCIA POR LIVE O POR FECHAS
                String tipoVigencia =
                        rs.getString("tipo_vigencia");

                Integer idLive = (Integer) rs.getObject("live_id");

                boolean exclusivaLive =
                        "LIVE".equals(tipoVigencia);

                chkExclusivaLive.setSelected(exclusivaLive);

                cboLive.setEnabled(exclusivaLive);

                spnFechaInicio.setEnabled(!exclusivaLive);
                spnFechaFin.setEnabled(!exclusivaLive);

                if (exclusivaLive && idLive != null) {

                    for (int i = 1; i < cboLive.getItemCount(); i++) {

                        String elemento = cboLive.getItemAt(i);

                        int idDelCombo = Integer.parseInt(
                                elemento.split(" - ")[0]
                        );

                        if (idDelCombo == idLive) {
                            cboLive.setSelectedIndex(i);
                            break;
                        }
                    }

                    mostrarDatosLive();

                } else {

                    cboLive.setSelectedIndex(0);
                    lblFechaLive.setText("Fecha: --");
                    lblHoraLive.setText("Horario: --");
                }

                // ACTUALIZAR CAMPOS SEGUN EL TIPO
                actualizarCamposAlcance();
                actualizarConfiguracionCombo();

            }
        }

    } catch (SQLException e) {

        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al cargar la promoción: "
                + e.getMessage()
        );
        return;
    }

    // CARGAR LOS PRODUCTOS DEL COMBO
    cargarDetalleCombo(id);

    }//GEN-LAST:event_tblPromocionesMouseClicked

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        // TODO add your handling code here:
         
    int fila = tblPromociones.getSelectedRow();

    if (fila == -1) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "Seleccione una promoción de la tabla");
        return;
    }

    int id = Integer.parseInt(
            tblPromociones.getValueAt(fila, 0).toString());

    String nombre = txtNombre.getText().trim();
    int prioridad = ((Number) spnPrioridad.getValue()).intValue();
    String tipoPromocion =
            cboTipoPromocion.getSelectedItem().toString();

    String alcance = tipoPromocion.equals("COMBO")
            ? "COMBO"
            : cboAlcance.getSelectedItem().toString();

    if (nombre.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "Ingrese el nombre de la promoción");
        return;
    }

    double valor = 0;

    if (!tipoPromocion.equals("2X1")) {
        try {
            valor = Double.parseDouble(
                    txtValor.getText().trim());

            if (!Double.isFinite(valor) || valor <= 0) {
                throw new NumberFormatException();
            }

            if (tipoPromocion.equals("PORCENTAJE")
                    && valor > 100) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "El porcentaje no puede superar 100%");
                return;
            }

        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Ingrese un valor numérico mayor a cero");
            return;
        }
    }

    // Validar productos del combo
    if (tipoPromocion.equals("COMBO")) {

        DefaultTableModel modelo =
                (DefaultTableModel) tblDetalleCombo.getModel();

        if (modelo.getRowCount() == 0) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Agregue productos al combo");
            return;
        }
    }

    // VALIDAR VIGENCIA DEL LIVE
    Integer idLive = null;
    String tipoVigencia;

    if (chkExclusivaLive.isSelected()) {

        tipoVigencia = "LIVE";

        if (cboLive.getSelectedIndex() <= 0
                || cboLive.getSelectedItem() == null) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un LIVE para la promoción"
            );
            return;
        }

        try {
            String seleccionado =
                    cboLive.getSelectedItem().toString();

            idLive = Integer.parseInt(
                    seleccionado.split(" - ")[0]
            );

        } catch (NumberFormatException e) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "No se pudo identificar el LIVE seleccionado"
            );
            return;
        }

    } else {
        tipoVigencia = "FECHAS";
    }

    Integer idProducto = null;
    Integer idCategoria = null;
    Double montoMinimo = null;


    // Preparar datos según el alcance
    if (alcance.equals("PRODUCTO")) {

        if (cboProducto.getSelectedItem() == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Seleccione un producto");
            return;
        }

    } else if (alcance.equals("CATEGORIA")) {

        if (cboCategoria.getSelectedItem() == null) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Seleccione una categoría");
            return;
        }

    } else if (alcance.equals("MONTO_MINIMO")) {

        try {
            montoMinimo = Double.parseDouble(
                    txtMontoMinimo.getText().trim());

            if (!Double.isFinite(montoMinimo)
                    || montoMinimo <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Ingrese un monto mínimo válido");
            return;
        }
    }

   String sql = "UPDATE promociones SET "
        + "nombre=?, alcance=?, tipo_promocion=?, valor=?, "
        + "producto_id=?, categoria_id=?, monto_minimo=?, "
        + "fecha_inicio=?, fecha_fin=?, activa=?, prioridad=?, "
        + "tipo_vigencia=?, live_id=? "
        + "WHERE id=?";

    Connection con = null;

    try {
        con = ConexionBD.conectar();
        con.setAutoCommit(false);

        if (alcance.equals("PRODUCTO")) {
            idProducto = obtenerIdProducto(
                    con, cboProducto.getSelectedItem().toString());

            if (idProducto <= 0) {
                throw new SQLException("Producto no encontrado");
            }

        } else if (alcance.equals("CATEGORIA")) {
            String sqlCategoria =
                    "SELECT id FROM categorias WHERE nombre=?";

            try (PreparedStatement psCat =
                    con.prepareStatement(sqlCategoria)) {

                psCat.setString(1,
                        cboCategoria.getSelectedItem().toString());

                try (ResultSet rs = psCat.executeQuery()) {
                    if (rs.next()) {
                        idCategoria = rs.getInt("id");
                    }
                }
            }

            if (idCategoria == null) {
                throw new SQLException("Categoría no encontrada");
            }
        }

        java.util.Date fechaInicio =
                (java.util.Date) spnFechaInicio.getValue();

        java.util.Date fechaFin =
                (java.util.Date) spnFechaFin.getValue();

        java.sql.Date inicio = new java.sql.Date(
                fechaInicio.getTime());

        java.sql.Date fin = new java.sql.Date(
                fechaFin.getTime());

        if (fin.before(inicio)) {
            throw new IllegalArgumentException(
                    "La fecha final no puede ser anterior a la inicial");
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, alcance);
            ps.setString(3, tipoPromocion);
            ps.setDouble(4, valor);

            if (idProducto != null) {
                ps.setInt(5, idProducto);
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            if (idCategoria != null) {
                ps.setInt(6, idCategoria);
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            if (montoMinimo != null) {
                ps.setDouble(7, montoMinimo);
            } else {
                ps.setNull(7, Types.DECIMAL);
            }

          ps.setDate(8, inicio);
ps.setDate(9, fin);
ps.setBoolean(10, chkActiva.isSelected());

// PRIORIDAD
ps.setInt(11, prioridad);

// LIVE
ps.setString(12, tipoVigencia);  

if (idLive != null) {
    ps.setInt(13, idLive);
} else {
    ps.setNull(13, Types.INTEGER);
}

ps.setInt(14, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "No se encontró la promoción para editar");
            }
        }

        // Actualizar productos de la promoción
        try (PreparedStatement ps =
                con.prepareStatement(
                        "DELETE FROM promocion_detalle "
                        + "WHERE promocion_id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }

        if (tipoPromocion.equals("COMBO")) {
            guardarDetalleCombo(con, id);
        }

        con.commit();

        javax.swing.JOptionPane.showMessageDialog(
                this, "Promoción editada correctamente");

        cargarPromociones();

    } catch (Exception e) {

        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        javax.swing.JOptionPane.showMessageDialog(
                this, "Error al editar: " + e.getMessage());

    } finally {

        if (con != null) {
            try {
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
  
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        
    int fila = tblPromociones.getSelectedRow();

    if (fila == -1) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "Seleccione una promoción para eliminar");
        return;
    }

    int confirmar = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "¿Está segura de eliminar esta promoción?",
            "Confirmar eliminación",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.WARNING_MESSAGE
    );

    if (confirmar != javax.swing.JOptionPane.YES_OPTION) {
        return;
    }

    int idPromocion;

    try {
        idPromocion = Integer.parseInt(
                tblPromociones.getValueAt(fila, 0).toString()
        );
    } catch (NumberFormatException e) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "El ID de la promoción no es válido");
        return;
    }

    Connection con = null;

    try {
        con = ConexionBD.conectar();
        con.setAutoCommit(false);

        // 1. ELIMINAR DETALLES DEL COMBO
        String sqlDetalle =
                "DELETE FROM promocion_detalle WHERE promocion_id = ?";

        try (PreparedStatement ps =
                con.prepareStatement(sqlDetalle)) {

            ps.setInt(1, idPromocion);
            ps.executeUpdate();
        }

        // 2. ELIMINAR PROMOCION PRINCIPAL
        String sqlPromocion =
                "DELETE FROM promociones WHERE id = ?";

        int filasEliminadas;

        try (PreparedStatement ps =
                con.prepareStatement(sqlPromocion)) {

            ps.setInt(1, idPromocion);
            filasEliminadas = ps.executeUpdate();
        }

        if (filasEliminadas == 0) {
            throw new SQLException(
                    "No se encontró la promoción para eliminar");
        }

        // 3. CONFIRMAR LOS CAMBIOS
        con.commit();

        javax.swing.JOptionPane.showMessageDialog(
                this, "Promoción eliminada correctamente");

        // 4. ACTUALIZAR TABLA
        cargarPromociones();

        // 5. LIMPIAR FORMULARIO
        btnLimpiarActionPerformed(null);

    } catch (Exception e) {

        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        javax.swing.JOptionPane.showMessageDialog(
                this,
                "Error al eliminar la promoción: " + e.getMessage()
        );

    } finally {

        if (con != null) {
            try {
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }


    }//GEN-LAST:event_btnEliminarActionPerformed

    private void cboTipoPromocionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoPromocionActionPerformed
        // TODO add your handling code here:
       

    String tipo = cboTipoPromocion
            .getSelectedItem().toString();

    switch (tipo) {

        case "PORCENTAJE":
            jLabel5.setText("Porcentaje (%)");
            txtValor.setEnabled(true);
            break;

        case "MONTO_FIJO":
            jLabel5.setText("Descuento (Bs)");
            txtValor.setEnabled(true);
            break;

        case "COMBO":
            jLabel5.setText("Precio Combo (Bs)");
            txtValor.setEnabled(true);
            break;

        case "2X1":
            jLabel5.setText("No requiere valor");
            txtValor.setText("");
            txtValor.setEnabled(false);
            break;
    }
    actualizarConfiguracionCombo();
    }//GEN-LAST:event_cboTipoPromocionActionPerformed

    private void chkActivaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkActivaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkActivaActionPerformed

    private void btnAgregarComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarComboActionPerformed
        // TODO add your handling code here:
        agregarProductoCombo();
    }//GEN-LAST:event_btnAgregarComboActionPerformed

    private void cboProductoComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboProductoComboActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboProductoComboActionPerformed

    private void btnQuitarComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarComboActionPerformed
        // TODO add your handling code here:
        int fila = tblDetalleCombo.getSelectedRow();

if (fila == -1) {
    javax.swing.JOptionPane.showMessageDialog(
        this,
        "Seleccione un producto de la tabla para quitarlo"
    );
    return;
}

DefaultTableModel modelo =
        (DefaultTableModel) tblDetalleCombo.getModel();

modelo.removeRow(fila);
    }//GEN-LAST:event_btnQuitarComboActionPerformed

    private void chkExclusivaLiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkExclusivaLiveActionPerformed
        // TODO add your handling code here:
       {

    boolean exclusivoLive = chkExclusivaLive.isSelected();

    cboLive.setEnabled(exclusivoLive);

    spnFechaInicio.setEnabled(!exclusivoLive);
    spnFechaFin.setEnabled(!exclusivoLive);
    }//GEN-LAST:event_chkExclusivaLiveActionPerformed
    }
    private void cboLiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboLiveActionPerformed
        // TODO add your handling code here:
       mostrarDatosLive(); 
    }//GEN-LAST:event_cboLiveActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new promociones().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarCombo;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnQuitarCombo;
    private javax.swing.JComboBox<String> cboAlcance;
    private javax.swing.JComboBox<String> cboCategoria;
    private javax.swing.JComboBox<String> cboLive;
    private javax.swing.JComboBox<String> cboProducto;
    private javax.swing.JComboBox<String> cboProductoCombo;
    private javax.swing.JComboBox<String> cboTipoPromocion;
    private javax.swing.JCheckBox chkActiva;
    private javax.swing.JCheckBox chkExclusivaLive;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblFechaLive;
    private javax.swing.JLabel lblHoraLive;
    private javax.swing.JSpinner spnCantidadCombo;
    private javax.swing.JSpinner spnFechaFin;
    private javax.swing.JSpinner spnFechaInicio;
    private javax.swing.JSpinner spnPrioridad;
    private javax.swing.JTable tblDetalleCombo;
    private javax.swing.JTable tblPromociones;
    private javax.swing.JTextField txtMontoMinimo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtValor;
    // End of variables declaration//GEN-END:variables
}
