package org.itson.mvc.board;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.JPanel;
import org.itson.domaincomponent.domain.Tile;
import org.itson.enums.ImagesSourcers;
import org.itson.mvc.tile.TileRenderer;

/**
 * Vista del tablero de domino (solo pintado; sin listeners ni logica de clic).
 *
 * <p>Lee el estado de {@link BoardModel} y pinta el fondo (imagen
 * /match/Tablero.jpeg cacheada, o una mesa verde de respaldo), la cadena de
 * fichas del dominio en orden izquierda -&gt; derecha SIEMPRE en una sola fila
 * horizontal recta (sin serpentina y sin solapamientos) y las zonas de los
 * extremos izquierdo y derecho en los gutters laterales, fuera de la cadena.</p>
 */
public class BoardView extends JPanel {

    private static final long serialVersionUID = 1L;

    // Dimensiones y medidas de diseno
    private static final int PREFERRED_WIDTH = 880;
    private static final int PREFERRED_HEIGHT = 420;
    private static final int CORNER_ARC = 22;

    private static final int MAX_TILE_W = 76;
    private static final int MAX_TILE_H = 38;
    private static final int MIN_TILE_W = 12;
    private static final int MIN_TILE_H = 12;
    private static final int ABS_MIN_TILE_W = 4;
    private static final int MARGIN = 16;
    private static final int TOP_MARGIN = 12;
    private static final int BOTTOM_BAND = 38;
    private static final int END_ZONE_GAP = 12;
    private static final int LABEL_HEIGHT = 18;
    private static final int LABEL_GAP = 4;

    // Colores de apoyo
    private static final Color COLOR_PLAYABLE = new Color(0x2E7D32);
    private static final Color COLOR_PLAYABLE_BRIGHT = new Color(67, 160, 71);
    private static final Color COLOR_WARNING_BG = new Color(0xB71C1C);
    private static final Color COLOR_WARNING_FG = new Color(0xFFEBEE);
    private static final Color COLOR_HINT_BG = new Color(0x263238);
    private static final Color COLOR_HINT_FG = new Color(0xECEFF1);

    // Fondo cacheado: se intenta cargar una sola vez
    private static volatile Image cachedBackground;
    private static volatile boolean backgroundLoadAttempted;

    private final BoardModel model;

    public BoardView(BoardModel model) {
        if (model == null) {
            throw new IllegalArgumentException("El modelo del tablero no puede ser nulo.");
        }
        this.model = model;
        setPreferredSize(new Dimension(PREFERRED_WIDTH, PREFERRED_HEIGHT));
        setMinimumSize(new Dimension(320, 180));
        setOpaque(false);
    }

    // ------------------------------------------------------------------
    // API publica de la vista
    // ------------------------------------------------------------------
    public BoardModel getModel() {
        return model;
    }

    /**
     * Solicita repintar la vista con el estado actual del modelo.
     */
    public void refresh() {
        repaint();
    }

    // ------------------------------------------------------------------
    // Pintado
    // ------------------------------------------------------------------
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            paintBackground(g2, width, height);
            paintContent(g2, width, height);
        } finally {
            g2.dispose();
        }
    }

    private static Image getBackgroundImage() {
        if (!backgroundLoadAttempted) {
            synchronized (BoardView.class) {
                if (!backgroundLoadAttempted) {
                    cachedBackground = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_BOARD());
                    backgroundLoadAttempted = true;
                }
            }
        }
        return cachedBackground;
    }

    private void paintBackground(Graphics2D g2, int width, int height) {
        Shape oldClip = g2.getClip();
        RoundRectangle2D round = new RoundRectangle2D.Float(0, 0, width, height, CORNER_ARC, CORNER_ARC);
        g2.clip(round);

        Image bg = getBackgroundImage();
        boolean drawn = false;
        if (bg != null) {
            int imgW = bg.getWidth(null);
            int imgH = bg.getHeight(null);
            if (imgW > 0 && imgH > 0) {
                // Escala tipo "cover": cubre todo el panel y recorta lo sobrante de forma centrada.
                double scale = Math.max(width / (double) imgW, height / (double) imgH);
                int drawW = (int) Math.ceil(imgW * scale);
                int drawH = (int) Math.ceil(imgH * scale);
                int drawX = (width - drawW) / 2;
                int drawY = (height - drawH) / 2;
                g2.drawImage(bg, drawX, drawY, drawW, drawH, null);
                // Veladura oscura para que las fichas y etiquetas se lean bien sobre la imagen.
                g2.setColor(new Color(8, 14, 20, 92));
                g2.fillRect(0, 0, width, height);
                g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 30), 0, height, new Color(0, 0, 0, 85)));
                g2.fillRect(0, 0, width, height);
                drawn = true;
            }
        }
        if (!drawn) {
            paintFallbackTable(g2, width, height);
        }

        g2.setClip(oldClip);
        g2.setColor(new Color(255, 255, 255, 45));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(1f, 1f, width - 2f, height - 2f, CORNER_ARC, CORNER_ARC));
    }

    /**
     * Fondo de respaldo si la imagen no esta disponible: mesa de fieltro verde
     * con marco de madera, borde y sombra interior.
     */
    private static void paintFallbackTable(Graphics2D g2, int width, int height) {
        // Sombra exterior y marco de madera
        g2.setPaint(new GradientPaint(0, 0, new Color(0x7A4A22), 0, height, new Color(0x3E220E)));
        g2.fillRect(0, 0, width, height);

        int inset = Math.max(8, Math.min(15, Math.min(width, height) / 14));
        // Sombra proyectada por el marco sobre el fieltro
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fillRoundRect(inset + 2, inset + 3, width - 2 * inset, height - 2 * inset, 18, 18);

        // Fieltro verde
        Shape inner = new RoundRectangle2D.Float(inset, inset, width - 2 * inset, height - 2 * inset, 18, 18);
        g2.setPaint(new GradientPaint(0, inset, new Color(0x2F7A55), 0, height - inset, new Color(0x16432F)));
        g2.fill(inner);

        // Sombra interior y brillo del borde
        g2.setColor(new Color(0, 0, 0, 70));
        g2.setStroke(new BasicStroke(4f));
        g2.draw(inner);
        g2.setColor(new Color(255, 255, 255, 35));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Float(inset + 2f, inset + 2f, width - 2f * inset - 4f, height - 2f * inset - 4f, 14, 14));
    }

    private void paintContent(Graphics2D g2, int width, int height) {
        List<Tile> tiles = model.getTiles();
        Tile selected = model.getSelectedTile();

        if (tiles.isEmpty()) {
            paintEmptyBoard(g2, width, height, selected);
            return;
        }

        boolean canLeft = selected != null && model.canPlaceLeft(selected);
        boolean canRight = selected != null && model.canPlaceRight(selected);
        int leftOpen = model.getLeftEndValue();
        int rightOpen = model.getRightEndValue();

        Layout layout = computeLayout(width, height, tiles.size());
        Rectangle firstRect = layout.tileBounds(0);
        Rectangle lastRect = layout.tileBounds(tiles.size() - 1);
        Rectangle leftZone = layout.leftZoneBounds();
        Rectangle rightZone = layout.rightZoneBounds();

        // Linea guia horizontal sutil detras de la cadena, conectando ambos extremos.
        paintChainGuide(g2, layout, leftZone, rightZone);

        // Halos verdes detras de los extremos de la cadena jugables.
        if (selected != null && canLeft) {
            paintEndHalo(g2, firstRect);
        }
        if (selected != null && canRight) {
            paintEndHalo(g2, lastRect);
        }

        // Cadena de fichas en una sola fila horizontal (orden izquierda -> derecha).
        for (int i = 0; i < tiles.size(); i++) {
            Rectangle rect = layout.tileBounds(i);
            int arc = Math.max(4, Math.min(rect.width, rect.height) / 4);
            int shadowX = Math.max(1, rect.width / 36);
            int shadowY = Math.max(1, rect.height / 14);
            g2.setColor(new Color(0, 0, 0, 85));
            g2.fillRoundRect(rect.x + shadowX, rect.y + shadowY, rect.width, rect.height, arc, arc);
            Tile tile = tiles.get(i);
            if (tile != null) {
                TileRenderer.paintTile(g2, rect, tile, false, false, false, false);
            }
        }

        // Zonas de extremo en los gutters izquierdo y derecho, fuera de la cadena.
        paintEndZone(g2, leftZone, true, selected != null, canLeft, false, leftOpen, selected, width, height);
        paintEndZone(g2, rightZone, false, selected != null, canRight, false, rightOpen, selected, width, height);

        // Mensaje inferior
        if (selected == null) {
            paintBottomMessage(g2, width, height, "Selecciona una ficha de tu mano para colocarla",
                    COLOR_HINT_BG, COLOR_HINT_FG);
        } else if (!canLeft && !canRight) {
            paintBottomMessage(g2, width, height, "Esta ficha no cabe en el tablero",
                    COLOR_WARNING_BG, COLOR_WARNING_FG);
        } else {
            paintBottomMessage(g2, width, height, "Toca el extremo verde para colocar la ficha",
                    COLOR_HINT_BG, COLOR_HINT_FG);
        }
    }

    private void paintEmptyBoard(Graphics2D g2, int width, int height, Tile selected) {
        Layout layout = computeLayout(width, height, 1);
        int tileW = layout.tileW;
        int tileH = layout.tileH;
        int groupH = LABEL_HEIGHT + LABEL_GAP + tileH;
        int centerY = height / 2;

        // Zonas fantasma laterales (mismo layout de 1 ficha), pegadas a los bordes.
        Rectangle leftZone = new Rectangle(layout.margin, layout.zoneY, tileW, groupH);
        Rectangle rightZone = new Rectangle(width - layout.margin - tileW, layout.zoneY, tileW, groupH);
        paintChainGuide(g2, layout, leftZone, rightZone);

        Font titleFont = new Font("Segoe UI", Font.BOLD, Math.max(16, Math.min(28, width / 30)));
        Font subFont = new Font("Segoe UI", Font.PLAIN, Math.max(11, Math.min(15, width / 60)));
        String title = "Coloca la primera ficha";
        String subtitle = selected != null
                ? "Toca IZQUIERDA o DERECHA para colocarla"
                : "Selecciona una ficha de tu mano para comenzar";

        g2.setFont(titleFont);
        FontMetrics tfm = g2.getFontMetrics();
        g2.setFont(subFont);
        FontMetrics sfm = g2.getFontMetrics();
        int boxW = Math.min(width - 24, Math.max(tfm.stringWidth(title), sfm.stringWidth(subtitle)) + 56);
        int boxH = tfm.getHeight() + sfm.getHeight() + 32;
        int boxX = (width - boxW) / 2;
        int boxY = centerY - boxH / 2;

        // Panel de guia con sombra suave
        g2.setColor(new Color(12, 18, 24, 150));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, 20, 20);
        g2.setColor(new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(boxX, boxY, boxW - 1, boxH - 1, 20, 20);

        g2.setFont(titleFont);
        tfm = g2.getFontMetrics();
        int titleX = (width - tfm.stringWidth(title)) / 2;
        int titleY = boxY + 14 + tfm.getAscent();
        g2.setColor(new Color(0, 0, 0, 170));
        g2.drawString(title, titleX + 2, titleY + 2);
        g2.setColor(new Color(0xFFF3D6));
        g2.drawString(title, titleX, titleY);

        g2.setFont(subFont);
        sfm = g2.getFontMetrics();
        int subX = (width - sfm.stringWidth(subtitle)) / 2;
        int subY = titleY + 10 + sfm.getAscent();
        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(subtitle, subX + 1, subY + 1);
        g2.setColor(new Color(0xCFD8DC));
        g2.drawString(subtitle, subX, subY);

        // Zonas de extremo: neutrales con "?" o verdes con la ficha fantasma si hay seleccion.
        paintEndZone(g2, leftZone, true, selected != null, true, true, -1, selected, width, height);
        paintEndZone(g2, rightZone, false, selected != null, true, true, -1, selected, width, height);
    }

    private static void paintChainGuide(Graphics2D g2, Layout layout, Rectangle leftZone, Rectangle rightZone) {
        int cy = layout.rowY + layout.tileH / 2;
        int x1 = leftZone.x + leftZone.width / 2;
        int x2 = rightZone.x + rightZone.width / 2;
        if (x2 <= x1) {
            return;
        }
        g2.setColor(new Color(255, 235, 170, 42));
        g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x1, cy, x2, cy);
        g2.setColor(new Color(255, 235, 170, 95));
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 6f}, 0f));
        g2.drawLine(x1, cy, x2, cy);
    }

    private static void paintEndHalo(Graphics2D g2, Rectangle rect) {
        int grow = Math.max(2, Math.min(4, rect.height / 6));
        int arc = Math.max(6, rect.height / 2);
        for (int i = 3; i >= 1; i--) {
            g2.setColor(new Color(76, 175, 80, 38));
            g2.setStroke(new BasicStroke(2f + i * 2f));
            g2.draw(new RoundRectangle2D.Float(rect.x - grow - i, rect.y - grow - i,
                    rect.width + 2f * (grow + i), rect.height + 2f * (grow + i), arc, arc));
        }
        g2.setColor(new Color(76, 175, 80, 140));
        g2.setStroke(new BasicStroke(2.2f));
        g2.draw(new RoundRectangle2D.Float(rect.x - grow, rect.y - grow,
                rect.width + 2f * grow, rect.height + 2f * grow, arc, arc));
    }

    /**
     * Dibuja la zona de un extremo. Sin seleccion muestra el marcador neutral
     * con el valor abierto; con seleccion muestra la zona verde pulsable (con
     * ficha fantasma e indicacion "COLOCA AQUI") o la zona roja bloqueada con X.
     */
    private static void paintEndZone(Graphics2D g2, Rectangle zone, boolean left, boolean hasSelection,
            boolean playable, boolean emptyBoard, int openValue, Tile tile, int panelWidth, int panelHeight) {
        String title = left ? "IZQUIERDA" : "DERECHA";
        Rectangle ghost = new Rectangle(zone.x, zone.y + LABEL_HEIGHT + LABEL_GAP,
                zone.width, zone.height - LABEL_HEIGHT - LABEL_GAP);
        int radius = Math.max(4, Math.min(ghost.width, ghost.height) / 4);
        int labelCenterX = zone.x + zone.width / 2;

        if (!hasSelection) {
            // Marcador neutral con el valor abierto del extremo (o "?" si el tablero esta vacio).
            g2.setColor(new Color(15, 23, 30, 135));
            g2.fill(new RoundRectangle2D.Float(ghost.x, ghost.y, ghost.width, ghost.height, radius, radius));
            g2.setColor(new Color(255, 235, 170, 165));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 4f}, 0f));
            g2.draw(new RoundRectangle2D.Float(ghost.x + 1f, ghost.y + 1f, ghost.width - 2f, ghost.height - 2f, radius, radius));

            String value = openValue >= 0 ? String.valueOf(openValue) : "?";
            int fontSize = Math.max(9, Math.min(22, (int) Math.round(Math.min(ghost.width, ghost.height) * 0.78)));
            Font valueFont = new Font("Segoe UI", Font.BOLD, fontSize);
            g2.setFont(valueFont);
            FontMetrics fm = g2.getFontMetrics();
            int tx = ghost.x + (ghost.width - fm.stringWidth(value)) / 2;
            int ty = ghost.y + (ghost.height - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(new Color(0, 0, 0, 160));
            g2.drawString(value, tx + 1, ty + 1);
            g2.setColor(new Color(0xFFF3C4));
            g2.drawString(value, tx, ty);

            paintLabelPill(g2, title, labelCenterX, zone.y, zone.width, panelWidth,
                    new Color(38, 30, 24, 205), new Color(0xFFE082), false);
            paintCaptionPill(g2, ghost, emptyBoard ? "INICIO" : "ABIERTO",
                    new Color(38, 30, 24, 225), new Color(0xFFE082), panelWidth, panelHeight);
            return;
        }

        if (playable) {
            // Resplandor verde
            int glow = Math.max(2, Math.min(3, ghost.height / 6));
            for (int i = glow; i >= 1; i--) {
                g2.setColor(new Color(76, 175, 80, 46));
                g2.setStroke(new BasicStroke(2f + i * 2.2f));
                g2.draw(new RoundRectangle2D.Float(ghost.x - i, ghost.y - i,
                        ghost.width + 2f * i, ghost.height + 2f * i, radius + 3, radius + 3));
            }
            g2.setColor(new Color(46, 125, 50, 140));
            g2.fill(new RoundRectangle2D.Float(ghost.x, ghost.y, ghost.width, ghost.height, radius, radius));

            // Ficha fantasma orientada para conectar con el extremo
            if (tile != null) {
                int[] values = ghostValues(tile, left, openValue, emptyBoard);
                Composite old = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.78f));
                TileRenderer.paintTile(g2, ghost, values[0], values[1], false, false, false, false);
                g2.setComposite(old);
            }

            g2.setColor(COLOR_PLAYABLE_BRIGHT);
            g2.setStroke(new BasicStroke(2.4f));
            g2.draw(new RoundRectangle2D.Float(ghost.x - 1f, ghost.y - 1f, ghost.width + 2f, ghost.height + 2f, radius + 2, radius + 2));

            paintLabelPill(g2, title, labelCenterX, zone.y, zone.width, panelWidth,
                    COLOR_PLAYABLE, Color.WHITE, true);
            paintCaptionPill(g2, ghost, "COLOCA AQUÍ", COLOR_PLAYABLE, Color.WHITE, panelWidth, panelHeight);
        } else {
            // Zona bloqueada: fondo rojo oscuro, borde discontinuo y cruz roja
            g2.setColor(new Color(45, 16, 16, 160));
            g2.fill(new RoundRectangle2D.Float(ghost.x, ghost.y, ghost.width, ghost.height, radius, radius));
            g2.setColor(new Color(239, 83, 80, 190));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 4f}, 0f));
            g2.draw(new RoundRectangle2D.Float(ghost.x + 1f, ghost.y + 1f, ghost.width - 2f, ghost.height - 2f, radius, radius));

            int cx = ghost.x + ghost.width / 2;
            int cy = ghost.y + ghost.height / 2;
            int s = Math.max(4, Math.min(ghost.width, ghost.height) / 4);
            g2.setColor(new Color(0xFF5252));
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - s, cy - s, cx + s, cy + s);
            g2.drawLine(cx + s, cy - s, cx - s, cy + s);

            paintLabelPill(g2, title, labelCenterX, zone.y, zone.width, panelWidth,
                    new Color(86, 26, 26, 230), new Color(0xFFCDD2), false);
            paintCaptionPill(g2, ghost, "NO CABE", COLOR_WARNING_BG, Color.WHITE, panelWidth, panelHeight);
        }
    }

    /**
     * Valores a dibujar en la ficha fantasma: la cara que conecta debe quedar
     * pegada al extremo del tablero.
     */
    static int[] ghostValues(Tile tile, boolean left, int openValue, boolean emptyBoard) {
        int first = tile.getFirstFace() != null ? tile.getFirstFace().getValue() : 0;
        int second = tile.getSecondFace() != null ? tile.getSecondFace().getValue() : 0;
        if (emptyBoard || openValue < 0) {
            return new int[]{first, second};
        }
        if (left) {
            // La cara que conecta debe quedar a la derecha de la ficha fantasma.
            return second == openValue ? new int[]{first, second} : new int[]{second, first};
        }
        // La cara que conecta debe quedar a la izquierda de la ficha fantasma.
        return first == openValue ? new int[]{first, second} : new int[]{second, first};
    }

    private static void paintLabelPill(Graphics2D g2, String text, int centerX, int y, int minWidth,
            int panelWidth, Color background, Color foreground, boolean highlighted) {
        int fontSize = Math.max(9, Math.min(11, LABEL_HEIGHT - 6));
        Font font = new Font("Segoe UI", highlighted ? Font.BOLD : Font.PLAIN, fontSize);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(text);
        int pillW = Math.max(minWidth, textW + 14);
        int pillH = LABEL_HEIGHT;
        int x = centerX - pillW / 2;
        x = Math.max(2, Math.min(x, Math.max(2, panelWidth - 2 - pillW)));

        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRoundRect(x + 1, y + 2, pillW, pillH, pillH, pillH);
        g2.setColor(background);
        g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);
        if (highlighted) {
            g2.setColor(new Color(255, 255, 255, 80));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(x, y, pillW - 1, pillH - 1, pillH, pillH);
        }
        g2.setColor(foreground);
        int tx = x + (pillW - textW) / 2;
        int ty = y + (pillH - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    /**
     * Etiqueta corta debajo de la ficha fantasma ("ABIERTO", "COLOCA AQUI",
     * "NO CABE"), centrada en la zona y sin invadir la banda de mensaje.
     */
    private static void paintCaptionPill(Graphics2D g2, Rectangle ghost, String text, Color background,
            Color foreground, int panelWidth, int panelHeight) {
        Font font = new Font("Segoe UI", Font.BOLD, 10);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(text);
        int pillW = textW + 16;
        int pillH = 16;
        int x = ghost.x + (ghost.width - pillW) / 2;
        x = Math.max(2, Math.min(x, Math.max(2, panelWidth - 2 - pillW)));
        int y = ghost.y + ghost.height + 5;
        if (y + pillH > panelHeight - BOTTOM_BAND - 2) {
            return;
        }
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(x + 1, y + 1, pillW, pillH, pillH, pillH);
        g2.setColor(background);
        g2.fillRoundRect(x, y, pillW, pillH, pillH, pillH);
        g2.setColor(foreground);
        int tx = x + (pillW - textW) / 2;
        int ty = y + (pillH - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, tx, ty);
    }

    private static void paintBottomMessage(Graphics2D g2, int width, int height, String message,
            Color background, Color foreground) {
        Font font = new Font("Segoe UI", Font.BOLD, 14);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(message);
        int boxW = Math.min(Math.max(60, width - 16), textW + 32);
        int boxH = Math.min(BOTTOM_BAND - 6, fm.getHeight() + 8);
        int boxX = (width - boxW) / 2;
        int boxY = height - BOTTOM_BAND + (BOTTOM_BAND - boxH) / 2;

        g2.setColor(new Color(0, 0, 0, 75));
        g2.fillRoundRect(boxX + 1, boxY + 2, boxW, boxH, boxH, boxH);
        g2.setColor(new Color(background.getRed(), background.getGreen(), background.getBlue(), 228));
        g2.fillRoundRect(boxX, boxY, boxW, boxH, boxH, boxH);
        g2.setColor(foreground);
        g2.drawString(message, boxX + (boxW - textW) / 2, boxY + (boxH - fm.getHeight()) / 2 + fm.getAscent());
    }

    // ------------------------------------------------------------------
    // Calculo de layout (una sola fila horizontal recta y adaptativa)
    // ------------------------------------------------------------------
    static Layout computeLayout(int width, int height, int tileCount) {
        int n = Math.max(1, tileCount);
        int safeW = Math.max(1, width);
        int safeH = Math.max(1, height);

        // Area util: todo el panel salvo el margen superior y la banda del mensaje inferior.
        int topMargin = Math.min(TOP_MARGIN, Math.max(0, safeH / 20));
        int bottomBand = Math.min(BOTTOM_BAND, Math.max(0, safeH / 3));
        if (safeH - topMargin - bottomBand < 1) {
            bottomBand = Math.max(0, safeH - topMargin - 1);
        }
        int usableH = Math.max(1, safeH - topMargin - bottomBand);
        Rectangle chainArea = new Rectangle(0, topMargin, safeW, usableH);

        int margin = Math.min(MARGIN, Math.max(4, safeW / 40));
        int endPad = Math.min(END_ZONE_GAP, Math.max(2, safeW / 60));
        int gap = gapForCount(n);

        // (n + 2) * tileW + (n - 1) * gap + 2 * margin + 2 * endPad <= ancho
        // El +2 de tileW reserva un gutter a cada lado del ancho de una ficha (zona de extremo).
        int available = safeW - 2 * margin - 2 * endPad;
        int tileW = solveTileW(available, n, gap);
        if (tileW < MIN_TILE_W) {
            gap = 1;
            tileW = solveTileW(available, n, gap);
            if (tileW < MIN_TILE_W) {
                gap = 0;
                tileW = solveTileW(available, n, gap);
            }
            if (tileW < MIN_TILE_W) {
                // Paneles pequenos: reducir margenes laterales manteniendo gap >= 1 si se puede.
                margin = Math.min(margin, 4);
                endPad = Math.min(endPad, 4);
                available = safeW - 2 * margin - 2 * endPad;
                gap = 1;
                tileW = solveTileW(available, n, gap);
                if (tileW < ABS_MIN_TILE_W) {
                    gap = 0;
                    tileW = solveTileW(available, n, gap);
                }
            }
        }
        if (tileW < 1) {
            tileW = 1;
            gap = 0;
            margin = 0;
            endPad = 0;
        }

        int tileH = (int) Math.round(tileW * MAX_TILE_H / 72.0);
        tileH = Math.max(MIN_TILE_H, Math.min(MAX_TILE_H, tileH));
        if (tileH > usableH) {
            tileH = Math.max(1, usableH);
        }

        int chainWidth = n * tileW + (n - 1) * gap;
        int chainX = Math.max(0, (safeW - chainWidth) / 2);
        int rowY = topMargin + Math.max(0, (usableH - tileH) / 2);

        int groupH = LABEL_HEIGHT + LABEL_GAP + tileH;
        int zoneY = rowY - LABEL_GAP - LABEL_HEIGHT;
        int minZoneY = 2;
        int maxZoneY = topMargin + usableH - groupH;
        if (maxZoneY >= minZoneY) {
            zoneY = Math.max(minZoneY, Math.min(zoneY, maxZoneY));
        } else {
            zoneY = Math.max(0, maxZoneY);
        }

        return new Layout(tileW, tileH, gap, n, margin, endPad, chainX, rowY, zoneY,
                bottomBand, chainArea);
    }

    private static int gapForCount(int n) {
        if (n <= 10) {
            return 6;
        }
        if (n <= 18) {
            return 3;
        }
        return 1;
    }

    private static int solveTileW(int available, int n, int gap) {
        long gaps = (long) (n - 1) * gap;
        double raw = (available - gaps) / (double) (n + 2);
        int w = (int) Math.floor(raw);
        return Math.min(MAX_TILE_W, w);
    }

    /**
     * Resultado del calculo geometrico de la cadena para un tamano de panel:
     * una sola fila horizontal recta, centrada en el area util, con zonas de
     * extremo en los gutters izquierdo y derecho.
     */
    static final class Layout {

        final int tileW;
        final int tileH;
        final int gapX;
        final int tileCount;
        final int margin;
        final int endZoneGap;
        final int chainX;
        final int rowY;
        final int zoneY;
        final int bottomBand;
        final Rectangle chainArea;

        Layout(int tileW, int tileH, int gapX, int tileCount, int margin, int endZoneGap,
                int chainX, int rowY, int zoneY, int bottomBand, Rectangle chainArea) {
            this.tileW = tileW;
            this.tileH = tileH;
            this.gapX = gapX;
            this.tileCount = tileCount;
            this.margin = margin;
            this.endZoneGap = endZoneGap;
            this.chainX = chainX;
            this.rowY = rowY;
            this.zoneY = zoneY;
            this.bottomBand = bottomBand;
            this.chainArea = chainArea;
        }

        int chainWidth() {
            return tileCount * tileW + Math.max(0, tileCount - 1) * gapX;
        }

        /**
         * Rectangulo de la ficha con indice {@code index} en la cadena
         * (0 = extremo izquierdo). Todas comparten la misma {@code y} y alto.
         */
        Rectangle tileBounds(int index) {
            int x = chainX + index * (tileW + gapX);
            return new Rectangle(x, rowY, tileW, tileH);
        }

        Rectangle leftZoneBounds() {
            return zoneBounds(true);
        }

        Rectangle rightZoneBounds() {
            return zoneBounds(false);
        }

        private Rectangle zoneBounds(boolean left) {
            int groupH = LABEL_HEIGHT + LABEL_GAP + tileH;
            int x = left ? chainX - endZoneGap - tileW : chainX + chainWidth() + endZoneGap;
            return new Rectangle(x, zoneY, tileW, groupH);
        }
    }
}
