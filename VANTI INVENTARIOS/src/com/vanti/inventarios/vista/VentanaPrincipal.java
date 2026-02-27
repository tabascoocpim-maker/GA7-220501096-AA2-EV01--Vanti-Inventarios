package com.vanti.inventarios.vista;

import com.vanti.inventarios.dao.ActivoFijoDAO;
import com.vanti.inventarios.dao.CategoriaDAO;
import com.vanti.inventarios.dao.ResponsableDAO;
import com.vanti.inventarios.dao.UbicacionDAO;
import com.vanti.inventarios.modelo.ActivoFijo;
import com.vanti.inventarios.modelo.Categoria;
import com.vanti.inventarios.modelo.Responsable;
import com.vanti.inventarios.modelo.Ubicacion;
import com.vanti.inventarios.util.Validador;
import com.vanti.inventarios.util.VantiColores;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/*
 * VentanaPrincipal.java
 * Interfaz grafica principal del sistema de inventario de activos fijos.
 * Permite registrar, consultar, actualizar y eliminar activos usando JDBC.
 * La paleta de colores sigue los lineamientos corporativos de Vanti S.A.S.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Programa : Analisis y Desarrollo de Software (ADSO)
 * Fecha    : 2024
 */
public class VentanaPrincipal extends JFrame {

    // DAOs para acceso a la base de datos
    private final ActivoFijoDAO  daoActivo      = new ActivoFijoDAO();
    private final CategoriaDAO   daoCategoria   = new CategoriaDAO();
    private final UbicacionDAO   daoUbicacion   = new UbicacionDAO();
    private final ResponsableDAO daoResponsable = new ResponsableDAO();

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Componentes de la tabla
    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JTextField        txtBuscar;

    // Campos del formulario
    private JTextField       txtCodigo;
    private JTextField       txtNombre;
    private JTextArea        txtDescripcion;
    private JTextField       txtMarca;
    private JTextField       txtModelo;
    private JTextField       txtSerie;
    private JTextField       txtFecha;
    private JTextField       txtValor;
    private JTextField       txtVidaUtil;
    private JTextArea        txtObservaciones;
    private JComboBox<Categoria>   cboCategorias;
    private JComboBox<Ubicacion>   cboUbicaciones;
    private JComboBox<Responsable> cboResponsables;
    private JComboBox<String>      cboEstado;

    // Botones
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnBuscar;

    // ID del activo que esta seleccionado en la tabla (-1 si ninguno)
    private int idSeleccionado = -1;

    public VentanaPrincipal() {
        initVentana();
        initComponentes();
        cargarCombos();
        cargarTabla();
        setVisible(true);
    }

    // Configuracion basica de la ventana
    private void initVentana() {
        setTitle("Vanti S.A.S  |  Inventario de Activos Fijos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(VantiColores.GRIS_CLARO);
    }

    // Arma todos los paneles de la interfaz
    private void initComponentes() {
        setLayout(new BorderLayout());
        add(panelEncabezado(), BorderLayout.NORTH);
        add(panelContenido(),  BorderLayout.CENTER);
        add(panelPie(),        BorderLayout.SOUTH);
    }

    // -------------------------------------------------------------------------
    // PANEL ENCABEZADO - logo y barra de busqueda
    // -------------------------------------------------------------------------
    private JPanel panelEncabezado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(VantiColores.AZUL_OSCURO);
        panel.setPreferredSize(new Dimension(0, 70));

        // Lado izquierdo: marca
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        izq.setOpaque(false);
        JLabel lblVanti = new JLabel("VANTI");
        lblVanti.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblVanti.setForeground(Color.WHITE);
        JLabel lblModulo = new JLabel("Control de Inventario de Activos Fijos");
        lblModulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblModulo.setForeground(VantiColores.GRIS_MEDIO);
        izq.add(lblVanti);
        izq.add(crearSeparadorVertical());
        izq.add(lblModulo);

        // Lado derecho: busqueda
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 16));
        der.setOpaque(false);
        txtBuscar = new JTextField(22);
        txtBuscar.setFont(VantiColores.FUENTE_CAMPO);
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VantiColores.GRIS_MEDIO),
                new EmptyBorder(5, 10, 5, 10)));
        txtBuscar.addActionListener(e -> buscar());
        btnBuscar = crearBoton("Buscar", VantiColores.AZUL_CLARO, 80);
        btnBuscar.addActionListener(e -> buscar());
        der.add(new JLabel(crearEtiquetaBlanca("Buscar:")));
        der.add(txtBuscar);
        der.add(btnBuscar);

        panel.add(izq, BorderLayout.WEST);
        panel.add(der, BorderLayout.EAST);
        return panel;
    }

    // -------------------------------------------------------------------------
    // PANEL PRINCIPAL - tabla y formulario lado a lado
    // -------------------------------------------------------------------------
    private JSplitPane panelContenido() {
        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, panelTabla(), panelFormulario());
        split.setDividerLocation(710);
        split.setDividerSize(5);
        split.setBorder(null);
        return split;
    }

    // Panel izquierdo con la tabla de activos
    private JPanel panelTabla() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(VantiColores.GRIS_CLARO);
        panel.setBorder(new EmptyBorder(12, 12, 10, 6));

        panel.add(tituloPanelAzul("  Activos Fijos Registrados"), BorderLayout.NORTH);
        panel.add(new JScrollPane(crearTabla()), BorderLayout.CENTER);
        return panel;
    }

    // Crea y configura la JTable
    private JTable crearTabla() {
        String[] columnas = {"ID", "Cod. Placa", "Nombre del Activo",
                             "Categoria", "Marca", "Ubicacion", "Estado", "Valor ($)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int col) { return false; }
        };

        tabla = new JTable(modeloTabla);
        tabla.setFont(VantiColores.FUENTE_TABLA);
        tabla.setRowHeight(28);
        tabla.setShowGrid(true);
        tabla.setGridColor(VantiColores.GRIS_MEDIO);
        tabla.setSelectionBackground(VantiColores.AZUL_PRIMARIO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = tabla.getTableHeader();
        header.setFont(VantiColores.FUENTE_HEADER);
        header.setBackground(VantiColores.AZUL_PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        // Anchos de columna
        int[] anchos = {0, 90, 210, 120, 80, 165, 115, 95};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            if (i == 0) {
                tabla.getColumnModel().getColumn(0).setMinWidth(0);
                tabla.getColumnModel().getColumn(0).setMaxWidth(0);
            }
        }

        // Colorea filas segun estado del activo
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean seleccionado, boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, val, seleccionado, foco, fila, col);
                if (!seleccionado) {
                    String estado = String.valueOf(t.getValueAt(fila, 6));
                    setBackground(VantiColores.colorEstado(estado));
                    setForeground(VantiColores.TEXTO_OSCURO);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        // Al hacer clic en una fila carga el formulario
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarDesdeTabla();
        });

        return tabla;
    }

    // -------------------------------------------------------------------------
    // PANEL FORMULARIO derecho
    // -------------------------------------------------------------------------
    private JPanel panelFormulario() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(VantiColores.GRIS_CLARO);
        panel.setBorder(new EmptyBorder(12, 6, 10, 12));

        panel.add(tituloPanelAzul("  Datos del Activo"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(camposFormulario());
        scroll.setBorder(BorderFactory.createLineBorder(VantiColores.GRIS_MEDIO));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(panelBotones(), BorderLayout.SOUTH);
        return panel;
    }

    // Construye todos los campos del formulario usando GridBagLayout
    private JPanel camposFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(VantiColores.BLANCO);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        GridBagConstraints g = new GridBagConstraints();
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 6, 5, 6);

        // Inicializar controles
        txtCodigo        = campo();
        txtNombre        = campo();
        txtDescripcion   = area(2);
        txtMarca         = campo();
        txtModelo        = campo();
        txtSerie         = campo();
        txtFecha         = campo();  txtFecha.setText("yyyy-MM-dd");
        txtValor         = campo();  txtValor.setText("0.00");
        txtVidaUtil      = campo();  txtVidaUtil.setText("5");
        txtObservaciones = area(2);
        cboCategorias    = new JComboBox<>();
        cboUbicaciones   = new JComboBox<>();
        cboResponsables  = new JComboBox<>();
        cboEstado        = new JComboBox<>(new String[]{
                "Activo", "En Mantenimiento", "Dado de Baja", "En Traslado"});
        estilizarCombos();

        // Fila 0
        fila2(panel, g, 0, "Codigo Placa *", txtCodigo, "Estado *", cboEstado);
        // Fila 1
        filaCompleta(panel, g, 1, "Nombre del Activo *", txtNombre);
        // Fila 2
        filaCompleta(panel, g, 2, "Descripcion", new JScrollPane(txtDescripcion));
        // Fila 3
        fila2(panel, g, 3, "Marca", txtMarca, "Modelo", txtModelo);
        // Fila 4
        fila2(panel, g, 4, "Numero de Serie", txtSerie, "Vida Util (anos)", txtVidaUtil);
        // Fila 5
        filaCompleta(panel, g, 5, "Categoria *", cboCategorias);
        // Fila 6
        filaCompleta(panel, g, 6, "Ubicacion *", cboUbicaciones);
        // Fila 7
        filaCompleta(panel, g, 7, "Responsable *", cboResponsables);
        // Fila 8
        fila2(panel, g, 8, "Fecha Adquisicion * (yyyy-MM-dd)", txtFecha, "Valor ($) *", txtValor);
        // Fila 9
        filaCompleta(panel, g, 9, "Observaciones", new JScrollPane(txtObservaciones));

        return panel;
    }

    // Panel inferior con los cuatro botones CRUD
    private JPanel panelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        panel.setBackground(VantiColores.GRIS_CLARO);
        panel.setBorder(new MatteBorder(1, 0, 0, 0, VantiColores.GRIS_MEDIO));

        btnGuardar    = crearBoton("Insertar",    VantiColores.AZUL_PRIMARIO, 110);
        btnActualizar = crearBoton("Actualizar",  VantiColores.AZUL_CLARO,   110);
        btnEliminar   = crearBoton("Eliminar",    new Color(180, 40, 40),    110);
        btnLimpiar    = crearBoton("Limpiar",     VantiColores.GRIS_OSCURO,  110);

        btnGuardar.addActionListener(e    -> insertar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e   -> eliminar());
        btnLimpiar.addActionListener(e    -> limpiar());

        panel.add(btnGuardar);
        panel.add(btnActualizar);
        panel.add(btnEliminar);
        panel.add(btnLimpiar);
        return panel;
    }

    // Barra de estado en la parte de abajo
    private JPanel panelPie() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(VantiColores.AZUL_OSCURO);
        panel.setPreferredSize(new Dimension(0, 26));
        panel.setBorder(new EmptyBorder(0, 14, 0, 14));
        JLabel lbl = new JLabel("Vanti S.A.S  |  Sistema de Inventario de Activos Fijos  |  "
                + "Autores: Steven Galeano - Andres Nino  |  2024");
        lbl.setFont(VantiColores.FUENTE_PEQUEÑA);
        lbl.setForeground(VantiColores.GRIS_MEDIO);
        panel.add(lbl, BorderLayout.WEST);
        return panel;
    }

    // -------------------------------------------------------------------------
    // LOGICA DE CARGA DE DATOS
    // -------------------------------------------------------------------------
    private void cargarCombos() {
        cboCategorias.removeAllItems();
        for (Categoria c : daoCategoria.consultarTodos()) cboCategorias.addItem(c);

        cboUbicaciones.removeAllItems();
        for (Ubicacion u : daoUbicacion.consultarTodos()) cboUbicaciones.addItem(u);

        cboResponsables.removeAllItems();
        for (Responsable r : daoResponsable.consultarTodos()) cboResponsables.addItem(r);
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        for (ActivoFijo a : daoActivo.consultarTodos()) {
            modeloTabla.addRow(new Object[]{
                    a.getIdActivo(),
                    a.getCodigoPlaca(),
                    a.getNombre(),
                    a.getNombreCategoria(),
                    a.getMarca(),
                    a.getNombreUbicacion(),
                    a.getEstado(),
                    String.format("%,.2f", a.getValorAdquisicion())
            });
        }
    }

    // Llena el formulario con los datos del activo seleccionado en la tabla
    private void cargarDesdeTabla() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;

        int id = (int) modeloTabla.getValueAt(fila, 0);
        ActivoFijo a = daoActivo.consultarPorId(id);
        if (a == null) return;

        idSeleccionado = id;
        txtCodigo.setText(a.getCodigoPlaca());
        txtNombre.setText(a.getNombre());
        txtDescripcion.setText(a.getDescripcion());
        txtMarca.setText(a.getMarca());
        txtModelo.setText(a.getModelo());
        txtSerie.setText(a.getNumeroSerie());
        txtFecha.setText(a.getFechaAdquisicion() != null ? a.getFechaAdquisicion().format(FMT_FECHA) : "");
        txtValor.setText(a.getValorAdquisicion() != null ? a.getValorAdquisicion().toPlainString() : "0");
        txtVidaUtil.setText(String.valueOf(a.getVidaUtilAnos()));
        txtObservaciones.setText(a.getObservaciones());
        cboEstado.setSelectedItem(a.getEstado());
        seleccionarCombo(cboCategorias,   a.getIdCategoria());
        seleccionarCombo(cboUbicaciones,  a.getIdUbicacion());
        seleccionarCombo(cboResponsables, a.getIdResponsable());
    }

    // -------------------------------------------------------------------------
    // OPERACIONES CRUD
    // -------------------------------------------------------------------------

    // Inserta un nuevo activo con los datos del formulario
    private void insertar() {
        ActivoFijo activo = leerFormulario();
        if (activo == null) return;

        boolean ok = daoActivo.insertar(activo);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "Activo registrado exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo registrar el activo.\nVerifique que el codigo de placa no este repetido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Actualiza el activo seleccionado con los datos del formulario
    private void actualizar() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this,
                    "Primero seleccione un activo de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ActivoFijo activo = leerFormulario();
        if (activo == null) return;
        activo.setIdActivo(idSeleccionado);

        boolean ok = daoActivo.actualizar(activo);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "Activo actualizado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo actualizar el activo.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Elimina el activo seleccionado despues de confirmar
    private void eliminar() {
        if (idSeleccionado < 0) {
            JOptionPane.showMessageDialog(this,
                    "Primero seleccione un activo de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
                "Esta seguro de eliminar este activo?\nEsta accion no se puede deshacer.",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (conf == JOptionPane.YES_OPTION) {
            boolean ok = daoActivo.eliminar(idSeleccionado);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Activo eliminado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                limpiar();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo eliminar el activo.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Busca activos por texto libre en codigo, nombre o marca
    private void buscar() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) { cargarTabla(); return; }

        List<ActivoFijo> resultados = daoActivo.buscarPorTermino(texto);
        modeloTabla.setRowCount(0);
        for (ActivoFijo a : resultados) {
            modeloTabla.addRow(new Object[]{
                    a.getIdActivo(), a.getCodigoPlaca(), a.getNombre(),
                    a.getNombreCategoria(), a.getMarca(), a.getNombreUbicacion(),
                    a.getEstado(), String.format("%,.2f", a.getValorAdquisicion())
            });
        }
        if (resultados.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No se encontraron activos con ese texto de busqueda.",
                    "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // METODOS DE APOYO
    // -------------------------------------------------------------------------

    // Lee los valores del formulario y devuelve un ActivoFijo; null si falla validacion
    private ActivoFijo leerFormulario() {
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText().trim();

        if (!Validador.textoValido(codigo)) {
            alerta("El campo Codigo Placa es obligatorio.");
            txtCodigo.requestFocus();
            return null;
        }
        if (!Validador.textoValido(nombre)) {
            alerta("El campo Nombre del Activo es obligatorio.");
            txtNombre.requestFocus();
            return null;
        }

        LocalDate fecha;
        try {
            fecha = LocalDate.parse(txtFecha.getText().trim(), FMT_FECHA);
        } catch (DateTimeParseException ex) {
            alerta("Fecha invalida. Use el formato: yyyy-MM-dd  (ejemplo: 2024-03-15)");
            txtFecha.requestFocus();
            return null;
        }

        Categoria   cat  = (Categoria)   cboCategorias.getSelectedItem();
        Ubicacion   ubic = (Ubicacion)   cboUbicaciones.getSelectedItem();
        Responsable resp = (Responsable) cboResponsables.getSelectedItem();

        if (cat == null || ubic == null || resp == null) {
            alerta("Debe seleccionar Categoria, Ubicacion y Responsable.");
            return null;
        }

        BigDecimal valor    = Validador.aDecimal(txtValor.getText());
        int        vidaUtil = Validador.aEntero(txtVidaUtil.getText());
        if (vidaUtil <= 0) vidaUtil = 5;

        ActivoFijo a = new ActivoFijo();
        a.setCodigoPlaca(codigo);
        a.setNombre(nombre);
        a.setDescripcion(txtDescripcion.getText().trim());
        a.setMarca(txtMarca.getText().trim());
        a.setModelo(txtModelo.getText().trim());
        a.setNumeroSerie(txtSerie.getText().trim());
        a.setIdCategoria(cat.getIdCategoria());
        a.setIdUbicacion(ubic.getIdUbicacion());
        a.setIdResponsable(resp.getIdResponsable());
        a.setFechaAdquisicion(fecha);
        a.setValorAdquisicion(valor);
        a.setVidaUtilAnos(vidaUtil);
        a.setEstado((String) cboEstado.getSelectedItem());
        a.setObservaciones(txtObservaciones.getText().trim());
        return a;
    }

    // Limpia el formulario y deselecciona la tabla
    private void limpiar() {
        idSeleccionado = -1;
        tabla.clearSelection();
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtSerie.setText("");
        txtFecha.setText("yyyy-MM-dd");
        txtValor.setText("0.00");
        txtVidaUtil.setText("5");
        txtObservaciones.setText("");
        cboEstado.setSelectedIndex(0);
        if (cboCategorias.getItemCount()   > 0) cboCategorias.setSelectedIndex(0);
        if (cboUbicaciones.getItemCount()  > 0) cboUbicaciones.setSelectedIndex(0);
        if (cboResponsables.getItemCount() > 0) cboResponsables.setSelectedIndex(0);
    }

    // Selecciona en un JComboBox el item que tenga el ID indicado
    private void seleccionarCombo(JComboBox<?> combo, int idBuscado) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            int id = -1;
            if (item instanceof Categoria)   id = ((Categoria) item).getIdCategoria();
            if (item instanceof Ubicacion)   id = ((Ubicacion) item).getIdUbicacion();
            if (item instanceof Responsable) id = ((Responsable) item).getIdResponsable();
            if (id == idBuscado) { combo.setSelectedIndex(i); return; }
        }
    }

    private void alerta(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validacion", JOptionPane.WARNING_MESSAGE);
    }

    // -------------------------------------------------------------------------
    // HELPERS DE CONSTRUCCION DE UI
    // -------------------------------------------------------------------------

    // Agrega dos campos en la misma fila del formulario
    private void fila2(JPanel p, GridBagConstraints g, int fila,
                       String lbl1, Component c1, String lbl2, Component c2) {
        g.gridy = fila * 2; g.gridwidth = 1;
        g.gridx = 0; g.weightx = 0; p.add(etiqueta(lbl1), g);
        g.gridx = 1; g.weightx = 1; p.add(c1, g);
        g.gridx = 2; g.weightx = 0; p.add(etiqueta(lbl2), g);
        g.gridx = 3; g.weightx = 1; p.add(c2, g);
    }

    // Agrega un campo que ocupa todo el ancho del formulario
    private void filaCompleta(JPanel p, GridBagConstraints g, int fila,
                               String lbl, Component comp) {
        g.gridy = fila * 2; g.gridwidth = 1;
        g.gridx = 0; g.weightx = 0; p.add(etiqueta(lbl), g);
        g.gridx = 1; g.gridwidth = 3; g.weightx = 1; p.add(comp, g);
        g.gridwidth = 1;
    }

    private JLabel etiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(VantiColores.FUENTE_PEQUEÑA);
        lbl.setForeground(VantiColores.TEXTO_GRIS);
        return lbl;
    }

    private JTextField campo() {
        JTextField tf = new JTextField();
        tf.setFont(VantiColores.FUENTE_CAMPO);
        tf.setBackground(VantiColores.GRIS_CLARO);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VantiColores.GRIS_MEDIO),
                new EmptyBorder(5, 8, 5, 8)));
        return tf;
    }

    private JTextArea area(int filas) {
        JTextArea ta = new JTextArea(filas, 10);
        ta.setFont(VantiColores.FUENTE_CAMPO);
        ta.setBackground(VantiColores.GRIS_CLARO);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        return ta;
    }

    private void estilizarCombos() {
        for (JComboBox<?> cb : new JComboBox[]{cboCategorias, cboUbicaciones, cboResponsables, cboEstado}) {
            cb.setFont(VantiColores.FUENTE_CAMPO);
            cb.setBackground(VantiColores.BLANCO);
        }
    }

    private JButton crearBoton(String texto, Color fondo, int ancho) {
        JButton btn = new JButton(texto);
        btn.setFont(VantiColores.FUENTE_BOTON);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setPreferredSize(new Dimension(ancho, 34));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(fondo.darker()); }
            @Override public void mouseExited(MouseEvent  e) { btn.setBackground(fondo); }
        });
        return btn;
    }

    private JLabel tituloPanelAzul(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(VantiColores.FUENTE_LABEL);
        lbl.setForeground(VantiColores.AZUL_PRIMARIO);
        lbl.setOpaque(true);
        lbl.setBackground(VantiColores.BLANCO);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 4, 0, 0, VantiColores.AZUL_PRIMARIO),
                new EmptyBorder(7, 10, 7, 10)));
        return lbl;
    }

    private JLabel crearEtiquetaBlanca(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(VantiColores.FUENTE_PEQUEÑA);
        lbl.setForeground(VantiColores.GRIS_MEDIO);
        return lbl;
    }

    private JSeparator crearSeparadorVertical() {
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setForeground(VantiColores.GRIS_OSCURO);
        sep.setPreferredSize(new Dimension(1, 30));
        return sep;
    }
}
