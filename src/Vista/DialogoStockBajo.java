package Vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Alerta modal de stock bajo: triángulo amarillo, texto en rojo y, si el
 * usuario tiene permiso, el botón "Pedir más inventario".
 */
final class DialogoStockBajo extends JDialog {

    private static final Color FONDO = new Color(37, 37, 37);
    private static final Color ROJO = new Color(240, 72, 72);
    private static final Color GRIS = new Color(200, 200, 200);

    private boolean pedir;

    private DialogoStockBajo(Window duenio, FilaCatalogo fila, int minimo, boolean puedePedir) {
        super(duenio, "Alerta de inventario", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        JLabel icono = new JLabel(new IconoAdvertencia(130, 115));

        JLabel titulo = new JLabel("Stock bajo de " + fila.getNombre());
        titulo.setForeground(ROJO);
        titulo.setFont(titulo.getFont().deriveFont(Font.PLAIN, 18f));
        JLabel existencia = new JLabel("Quedan " + fila.getCantidad()
                + (fila.getCantidad() == 1 ? " unidad" : " unidades") + " (mínimo " + minimo + ")");
        JLabel codigo = new JLabel("Código: " + fila.getCodigo());

        JPanel textos = new JPanel(new GridLayout(3, 1, 0, 6));
        textos.setOpaque(false);
        textos.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        textos.add(titulo);
        for (JLabel detalle : new JLabel[]{existencia, codigo}) {
            detalle.setForeground(GRIS);
            detalle.setFont(detalle.getFont().deriveFont(14f));
        }
        textos.add(existencia);
        textos.add(codigo);
        for (JLabel etiqueta : new JLabel[]{titulo, existencia, codigo}) {
            etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
        }

        JPanel centro = new JPanel(new BorderLayout(40, 0));
        centro.setOpaque(false);
        centro.add(icono, BorderLayout.WEST);
        centro.add(textos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        if (puedePedir) {
            JButton btnPedir = new JButton("Pedir más inventario");
            btnPedir.addActionListener(e -> {
                pedir = true;
                dispose();
            });
            botones.add(btnPedir);
            getRootPane().setDefaultButton(btnPedir);
        } else {
            getRootPane().setDefaultButton(btnCerrar);
        }
        botones.add(btnCerrar);

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setBackground(FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 60, 16, 40));
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);

        setContentPane(contenido);
        pack();
        setLocationRelativeTo(duenio);
    }

    /**
     * Muestra la alerta y espera a que el usuario la cierre.
     *
     * @return true si eligió "Pedir más inventario".
     */
    static boolean mostrar(Window duenio, FilaCatalogo fila, int minimo, boolean puedePedir) {
        DialogoStockBajo dialogo = new DialogoStockBajo(duenio, fila, minimo, puedePedir);
        dialogo.setVisible(true);
        return dialogo.pedir;
    }
}
