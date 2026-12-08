package Vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Ventana del catálogo: tabla con todos los productos y controles para
 * agregar o quitar unidades y pedir más inventario. Las filas con stock bajo
 * se resaltan en rojo.
 */
public class frmCatalogo extends JDialog implements VistaCatalogo {

    private static final Color FONDO_BAJO = new Color(255, 224, 224);
    private static final Color TEXTO_BAJO = new Color(176, 0, 0);

    private final ModeloTabla modelo = new ModeloTabla();
    private final JTable tabla = new JTable(modelo);
    private final JSpinner spnUnidades = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
    private final JButton btnQuitar = new JButton("Vender / quitar");
    private final JButton btnAgregar = new JButton("Agregar");
    private final JButton btnPedir = new JButton("Pedir más inventario");
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JLabel lblResumen = new JLabel(" ");
    private final JLabel lblMovimiento = new JLabel(" ");

    public frmCatalogo(Frame duenio) {
        super(duenio, "Catálogo de productos", false);
        setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);

        configurarTabla();

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.add(new JLabel("Unidades:"));
        acciones.add(spnUnidades);
        acciones.add(btnQuitar);
        acciones.add(btnAgregar);
        acciones.add(btnPedir);
        acciones.add(btnActualizar);

        lblResumen.setForeground(TEXTO_BAJO);
        lblResumen.setFont(lblResumen.getFont().deriveFont(Font.BOLD, 13f));
        lblMovimiento.setForeground(Color.DARK_GRAY);

        JPanel inferior = new JPanel(new BorderLayout(0, 4));
        inferior.add(acciones, BorderLayout.NORTH);
        inferior.add(lblMovimiento, BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 8));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 8, 10));
        contenido.add(lblResumen, BorderLayout.NORTH);
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(inferior, BorderLayout.SOUTH);
        setContentPane(contenido);

        setSize(760, 540);
        setLocationRelativeTo(duenio);
    }

    private void configurarTabla() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFont(tabla.getFont().deriveFont(13f));
        tabla.setDefaultRenderer(Object.class, new RenderizadorStock());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(70);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(330);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);
    }

    @Override
    public void mostrarCatalogo(List<FilaCatalogo> filas, int minimo) {
        modelo.cambiar(filas);
        long bajos = filas.stream().filter(FilaCatalogo::isStockBajo).count();
        lblResumen.setText(bajos == 0
                ? filas.size() + " productos"
                : filas.size() + " productos  ·  " + bajos + " con stock bajo (menos de " + minimo + " unidades)");
    }

    @Override
    public Optional<FilaCatalogo> filaSeleccionada() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? Optional.<FilaCatalogo>empty() : Optional.of(modelo.fila(fila));
    }

    @Override
    public void seleccionar(int id) {
        int fila = modelo.indiceDe(id);
        if (fila >= 0) {
            tabla.setRowSelectionInterval(fila, fila);
            tabla.scrollRectToVisible(tabla.getCellRect(fila, 0, true));
        }
    }

    @Override
    public int unidades() {
        try {
            spnUnidades.commitEdit();
        } catch (ParseException e) {
            // Texto no numérico: se usa el último valor válido del spinner.
        }
        return (Integer) spnUnidades.getValue();
    }

    @Override
    public void habilitarAjustes(boolean habilitado) {
        spnUnidades.setEnabled(habilitado);
        btnQuitar.setEnabled(habilitado);
        btnAgregar.setEnabled(habilitado);
    }

    @Override
    public void habilitarPedido(boolean habilitado) {
        btnPedir.setEnabled(habilitado);
    }

    @Override
    public void mostrarMovimiento(String descripcion) {
        lblMovimiento.setText(descripcion);
    }

    @Override
    public boolean alertarStockBajo(FilaCatalogo fila, int minimo, boolean puedePedir) {
        return DialogoStockBajo.mostrar(this, fila, minimo, puedePedir);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Catálogo", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Catálogo", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void alAgregar(Runnable accion) {
        btnAgregar.addActionListener(e -> accion.run());
    }

    @Override
    public void alQuitar(Runnable accion) {
        btnQuitar.addActionListener(e -> accion.run());
    }

    @Override
    public void alPedirInventario(Runnable accion) {
        btnPedir.addActionListener(e -> accion.run());
    }

    @Override
    public void alActualizar(Runnable accion) {
        btnActualizar.addActionListener(e -> accion.run());
    }

    @Override
    public void alSeleccionar(Runnable accion) {
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                accion.run();
            }
        });
    }

    @Override
    public void mostrar() {
        setVisible(true);
        toFront();
    }

    /**
     * Modelo de solo lectura: el inventario se cambia con los botones, no
     * editando las celdas.
     */
    private static final class ModeloTabla extends AbstractTableModel {

        private static final String[] COLUMNAS = {"Código", "Nombre", "Precio", "Cantidad"};

        private List<FilaCatalogo> filas = Collections.emptyList();

        void cambiar(List<FilaCatalogo> nuevas) {
            filas = new ArrayList<>(nuevas);
            fireTableDataChanged();
        }

        FilaCatalogo fila(int indice) {
            return filas.get(indice);
        }

        int indiceDe(int id) {
            for (int i = 0; i < filas.size(); i++) {
                if (filas.get(i).getId() == id) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        public int getRowCount() {
            return filas.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNAS.length;
        }

        @Override
        public String getColumnName(int columna) {
            return COLUMNAS[columna];
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            FilaCatalogo f = filas.get(fila);
            switch (columna) {
                case 0:
                    return f.getCodigo();
                case 1:
                    return f.getNombre();
                case 2:
                    return String.format("$%,.2f", f.getPrecio());
                default:
                    return f.getCantidad();
            }
        }
    }

    /**
     * Resalta en rojo las filas con stock bajo y alinea los números a la
     * derecha.
     */
    private final class RenderizadorStock extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
            boolean bajo = modelo.fila(fila).isStockBajo();
            setHorizontalAlignment(columna >= 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setFont(t.getFont().deriveFont(bajo ? Font.BOLD : Font.PLAIN));
            if (!seleccionada) {
                setBackground(bajo ? FONDO_BAJO : (fila % 2 == 0 ? Color.WHITE : new Color(242, 242, 242)));
                setForeground(bajo ? TEXTO_BAJO : Color.BLACK);
            }
            return this;
        }
    }
}
