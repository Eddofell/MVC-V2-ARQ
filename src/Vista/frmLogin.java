package Vista;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * Pantalla de inicio de sesión.
 */
public class frmLogin extends JFrame implements VistaLogin {

    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtContrasena = new JPasswordField(18);
    private final JButton btnIngresar = new JButton("Ingresar");

    public frmLogin() {
        setTitle("Iniciar sesión");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        URL icono = getClass().getResource("/Recursos/icon.png");
        if (icono != null) {
            setIconImage(Toolkit.getDefaultToolkit().getImage(icono));
        }

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.LINE_END;

        c.gridx = 0;
        c.gridy = 0;
        panel.add(new JLabel("Usuario"), c);
        c.gridy = 1;
        panel.add(new JLabel("Contraseña"), c);

        c.anchor = GridBagConstraints.LINE_START;
        c.gridx = 1;
        c.gridy = 0;
        panel.add(txtUsuario, c);
        c.gridy = 1;
        panel.add(txtContrasena, c);

        c.gridy = 2;
        c.anchor = GridBagConstraints.LINE_END;
        panel.add(btnIngresar, c);

        setContentPane(panel);
        getRootPane().setDefaultButton(btnIngresar);
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public String getUsuario() {
        return txtUsuario.getText();
    }

    @Override
    public char[] getContrasena() {
        return txtContrasena.getPassword();
    }

    @Override
    public void limpiarContrasena() {
        txtContrasena.setText("");
    }

    @Override
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Iniciar sesión", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void alIngresar(Runnable accion) {
        btnIngresar.addActionListener(e -> accion.run());
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    @Override
    public void cerrar() {
        dispose();
    }
}
