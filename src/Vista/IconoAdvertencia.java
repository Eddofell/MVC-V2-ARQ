package Vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Triángulo amarillo con un signo de admiración. Se dibuja con Java2D, así
 * que no necesita un archivo de imagen y se ve nítido en cualquier tamaño.
 */
final class IconoAdvertencia implements Icon {

    private static final Color AMARILLO = new Color(255, 255, 0);
    private static final Color BORDE = new Color(20, 40, 60);

    private final int ancho;
    private final int alto;

    IconoAdvertencia(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Polygon triangulo = new Polygon(
                    new int[]{x + ancho / 2, x + ancho - 1, x + 1},
                    new int[]{y + 1, y + alto - 1, y + alto - 1}, 3);
            g2.setColor(AMARILLO);
            g2.fillPolygon(triangulo);
            g2.setColor(BORDE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawPolygon(triangulo);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(12, alto * 3 / 10)));
            FontMetrics fm = g2.getFontMetrics();
            String signo = "!";
            int tx = x + (ancho - fm.stringWidth(signo)) / 2;
            int ty = y + alto * 4 / 5;
            g2.drawString(signo, tx, ty);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return ancho;
    }

    @Override
    public int getIconHeight() {
        return alto;
    }
}
