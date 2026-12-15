package org.itson.mvc.tile;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;

/**
 * Utilidad estatica Java2D (sin recursos externos) para dibujar fichas de domino
 * boca arriba o boca abajo en cualquier tamano.
 *
 * <p>La posicion de los pips sigue los patrones clasicos 0..6. Con
 * {@code vertical = true} la primera cara queda arriba y la segunda abajo; con
 * {@code vertical = false} la primera cara queda a la izquierda y la segunda a
 * la derecha.</p>
 */
public final class TileRenderer {

    /**
     * Patrones clasicos de pips en una rejilla 3x3: cada par es {columna, fila}
     * con indices 0..2.
     */
    private static final int[][][] PIP_PATTERNS = {
        {},
        {{1, 1}},
        {{0, 0}, {2, 2}},
        {{0, 0}, {1, 1}, {2, 2}},
        {{0, 0}, {2, 0}, {0, 2}, {2, 2}},
        {{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}},
        {{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}}
    };

    private static final Color IVORY_LIGHT = new Color(0xFFFEF8);
    private static final Color IVORY_DARK = new Color(0xEADFC4);
    private static final Color BORDER_BROWN = new Color(0x5B4636);
    private static final Color PIP_DARK = new Color(0x22201D);
    private static final Color PIP_HIGHLIGHT = new Color(255, 255, 255, 60);
    private static final Color DIVIDER_DARK = new Color(0x6E5A47);

    private static final Color BACK_FRAME = new Color(0xE9D8B4);
    private static final Color SELECTED_GOLD = new Color(0xFFC107);
    private static final Color PLAYABLE_GREEN = new Color(0x2ECC71);

    private TileRenderer() {
    }

    /**
     * Dibuja una ficha a partir del modelo {@link Tile}. Si {@code tile} es
     * {@code null} o no tiene caras no dibuja nada y no lanza excepciones.
     */
    public static void paintTile(Graphics2D g, Rectangle bounds, Tile tile, boolean vertical,
            boolean faceDown, boolean selected, boolean playable) {
        if (g == null || bounds == null || tile == null) {
            return;
        }
        FaceTile first = tile.getFirstFace();
        FaceTile second = tile.getSecondFace();
        if (first == null || second == null) {
            return;
        }
        paintTile(g, bounds, first.getValue(), second.getValue(), vertical, faceDown, selected, playable);
    }

    /**
     * Dibuja una ficha con los valores indicados (0..6).
     */
    public static void paintTile(Graphics2D g, Rectangle bounds, int firstValue, int secondValue,
            boolean vertical, boolean faceDown, boolean selected, boolean playable) {
        if (g == null || bounds == null || bounds.width <= 2 || bounds.height <= 2) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,
                    RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);

            float x = bounds.x;
            float y = bounds.y;
            float w = bounds.width;
            float h = bounds.height;
            float minDim = Math.min(w, h);

            // Margen interno para sombra y resplandores; en tamanos minusculos se anula.
            float inset = Math.max(1.5f, minDim * 0.055f);
            if (w - 2f * inset < 4f || h - 2f * inset < 4f) {
                inset = 0f;
            }
            float tx = x + inset;
            float ty = y + inset;
            float tw = w - 2f * inset;
            float th = h - 2f * inset;
            float tMin = Math.min(tw, th);
            float arc = Math.max(2f, Math.min(tw, th) * 0.18f);

            // Sombra sutil proyectada hacia abajo-derecha.
            float shadowOff = Math.max(0.8f, minDim / 32f);
            if (inset > 0f) {
                g2.setColor(new Color(0, 0, 0, 70));
                g2.fill(new RoundRectangle2D.Float(tx + shadowOff, ty + shadowOff, tw, th, arc, arc));
            }

            // Resplandores exteriores.
            if (playable) {
                paintGlow(g2, tx, ty, tw, th, arc, PLAYABLE_GREEN, tMin);
            }
            if (selected) {
                paintGlow(g2, tx, ty, tw, th, arc, SELECTED_GOLD, tMin);
            }

            RoundRectangle2D body = new RoundRectangle2D.Float(tx, ty, tw, th, arc, arc);

            if (faceDown) {
                paintBack(g2, tx, ty, tw, th, arc, tMin, body);
            } else {
                paintFace(g2, tx, ty, tw, th, arc, tMin, body, vertical, firstValue, secondValue);
            }

            // Marco jugable (verde) y luego seleccion (dorado grueso) por encima.
            if (playable) {
                float sw = Math.max(1.6f, tMin / 18f);
                g2.setColor(new Color(PLAYABLE_GREEN.getRed(), PLAYABLE_GREEN.getGreen(),
                        PLAYABLE_GREEN.getBlue(), 230));
                g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(body);
            }
            if (selected) {
                float sw = Math.max(2.2f, tMin / 13f);
                g2.setColor(SELECTED_GOLD);
                g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(body);
                // Brillo interior del marco dorado.
                float in = Math.max(0.8f, sw * 0.55f);
                if (tw - 2f * in > 2f && th - 2f * in > 2f) {
                    g2.setColor(new Color(255, 232, 150, 200));
                    g2.setStroke(new BasicStroke(Math.max(0.8f, sw * 0.3f)));
                    g2.draw(new RoundRectangle2D.Float(tx + in, ty + in, tw - 2f * in, th - 2f * in,
                            Math.max(1f, arc - in), Math.max(1f, arc - in)));
                }
            }
        } finally {
            g2.dispose();
        }
    }

    private static void paintGlow(Graphics2D g2, float x, float y, float w, float h, float arc,
            Color color, float tMin) {
        float base = Math.max(3f, tMin / 9f);
        float[] factors = {1.25f, 0.85f, 0.5f, 0.25f};
        int[] alphas = {45, 80, 140, 225};
        for (int i = 0; i < factors.length; i++) {
            final int a = i == factors.length - 1 ? alphas[i] : Math.min(255, alphas[i]);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
            g2.setStroke(new BasicStroke(Math.max(1f, base * factors[i]), BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.draw(new RoundRectangle2D.Float(x, y, w, h, arc, arc));
        }
    }

    private static void paintFace(Graphics2D g2, float tx, float ty, float tw, float th, float arc,
            float tMin, RoundRectangle2D body, boolean vertical, int firstValue, int secondValue) {
        // Fondo marfil con degradado diagonal.
        g2.setPaint(new GradientPaint(tx, ty, IVORY_LIGHT, tx + tw, ty + th, IVORY_DARK));
        g2.fill(body);

        // Brillo interior superior-izquierdo.
        float glossInset = Math.max(1f, tMin * 0.045f);
        if (tw - 2f * glossInset > 2f && th - 2f * glossInset > 2f && tMin >= 18f) {
            g2.setColor(new Color(255, 255, 255, 120));
            g2.setStroke(new BasicStroke(Math.max(0.8f, tMin / 55f)));
            g2.draw(new RoundRectangle2D.Float(tx + glossInset, ty + glossInset,
                    tw - 2f * glossInset, th - 2f * glossInset,
                    Math.max(1f, arc - glossInset), Math.max(1f, arc - glossInset)));
        }

        // Borde marron con relieve.
        g2.setColor(BORDER_BROWN);
        g2.setStroke(new BasicStroke(Math.max(1.1f, tMin / 26f), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        g2.draw(body);

        // Linea divisoria central (oscura + brillo adyacente).
        float halfW = tw / 2f;
        float halfH = th / 2f;
        float p1;
        float p2;
        if (vertical) {
            float midY = ty + halfH;
            float pad = Math.max(2.5f, tMin * 0.13f);
            p1 = tx + pad;
            p2 = tx + tw - pad;
            float divW = Math.max(1f, tMin / 34f);
            g2.setColor(new Color(255, 255, 255, 140));
            g2.setStroke(new BasicStroke(divW));
            g2.draw(new java.awt.geom.Line2D.Float(p1, midY + divW, p2, midY + divW));
            g2.setColor(new Color(DIVIDER_DARK.getRed(), DIVIDER_DARK.getGreen(),
                    DIVIDER_DARK.getBlue(), 210));
            g2.setStroke(new BasicStroke(divW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new java.awt.geom.Line2D.Float(p1, midY, p2, midY));

            paintPips(g2, tx, ty, tw, halfH, firstValue);
            paintPips(g2, tx, ty + halfH, tw, th - halfH, secondValue);
        } else {
            float midX = tx + halfW;
            float pad = Math.max(2.5f, tMin * 0.13f);
            p1 = ty + pad;
            p2 = ty + th - pad;
            float divW = Math.max(1f, tMin / 34f);
            g2.setColor(new Color(255, 255, 255, 140));
            g2.setStroke(new BasicStroke(divW));
            g2.draw(new java.awt.geom.Line2D.Float(midX + divW, p1, midX + divW, p2));
            g2.setColor(new Color(DIVIDER_DARK.getRed(), DIVIDER_DARK.getGreen(),
                    DIVIDER_DARK.getBlue(), 210));
            g2.setStroke(new BasicStroke(divW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new java.awt.geom.Line2D.Float(midX, p1, midX, p2));

            paintPips(g2, tx, ty, halfW, th, firstValue);
            paintPips(g2, tx + halfW, ty, tw - halfW, th, secondValue);
        }
    }

    private static void paintBack(Graphics2D g2, float tx, float ty, float tw, float th, float arc,
            float tMin, RoundRectangle2D body) {
        // Dorso granate oscuro con degradado.
        g2.setPaint(new LinearGradientPaint(new Point2D.Float(tx, ty),
                new Point2D.Float(tx + tw, ty + th),
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(0x9E2A3A), new Color(0x6B1526), new Color(0x3A0A15)}));
        g2.fill(body);

        // Marco exterior claro.
        g2.setColor(BACK_FRAME);
        g2.setStroke(new BasicStroke(Math.max(1.1f, tMin / 28f), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        g2.draw(body);

        float fi = Math.max(2f, tMin * 0.14f);
        float iw = tw - 2f * fi;
        float ih = th - 2f * fi;
        if (iw > 2f && ih > 2f) {
            float iarc = Math.max(1.5f, arc - fi * 0.6f);
            g2.setColor(new Color(233, 216, 180, 150));
            g2.setStroke(new BasicStroke(Math.max(0.8f, tMin / 50f), BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.draw(new RoundRectangle2D.Float(tx + fi, ty + fi, iw, ih, iarc, iarc));

            float cx = tx + tw / 2f;
            float cy = ty + th / 2f;
            float r = Math.max(2f, tMin * 0.19f);

            // Rombo decorativo exterior (contorno).
            Path2D outer = diamond(cx, cy, r);
            g2.setColor(new Color(233, 216, 180, 190));
            g2.setStroke(new BasicStroke(Math.max(0.9f, tMin / 42f), BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.draw(outer);

            // Rombo interior relleno dorado.
            Path2D inner = diamond(cx, cy, r * 0.58f);
            g2.setPaint(new GradientPaint(cx, cy - r * 0.58f, new Color(0xF7E8C3),
                    cx, cy + r * 0.58f, new Color(0xD9BE86)));
            g2.fill(inner);

            // Punto central.
            float dot = Math.max(0.8f, r * 0.14f);
            g2.setColor(new Color(0x6B1526));
            g2.fill(new Ellipse2D.Float(cx - dot, cy - dot, dot * 2f, dot * 2f));

            // Pequenos rombos en las esquinas del marco interior.
            if (tMin >= 30f) {
                float cr = Math.max(1.2f, tMin * 0.045f);
                float ox = tw / 2f - fi - cr * 2.2f;
                float oy = th / 2f - fi - cr * 2.2f;
                g2.setColor(new Color(233, 216, 180, 130));
                g2.fill(diamond(cx - ox, cy - oy, cr));
                g2.fill(diamond(cx + ox, cy - oy, cr));
                g2.fill(diamond(cx - ox, cy + oy, cr));
                g2.fill(diamond(cx + ox, cy + oy, cr));
            }
        }
    }

    private static Path2D diamond(float cx, float cy, float r) {
        Path2D p = new Path2D.Float();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + r, cy);
        p.lineTo(cx, cy + r);
        p.lineTo(cx - r, cy);
        p.closePath();
        return p;
    }

    private static void paintPips(Graphics2D g2, float ax, float ay, float aw, float ah, int value) {
        int v = Math.max(0, Math.min(6, value));
        if (v == 0 || aw <= 2f || ah <= 2f) {
            return;
        }
        float padX = aw * 0.19f;
        float padY = ah * 0.19f;
        float bx = ax + padX;
        float by = ay + padY;
        float bw = aw - 2f * padX;
        float bh = ah - 2f * padY;
        if (bw <= 1f || bh <= 1f) {
            return;
        }
        float cellX = bw / 2f;
        float cellY = bh / 2f;
        float r = Math.min(cellX, cellY) * 0.36f;
        r = Math.max(0.9f, Math.min(r, Math.min(aw, ah) * 0.19f));

        for (int[] p : PIP_PATTERNS[v]) {
            float cx = bx + cellX * p[0];
            float cy = by + cellY * p[1];
            g2.setColor(PIP_DARK);
            g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2f, r * 2f));
            float hr = r * 0.32f;
            g2.setColor(PIP_HIGHLIGHT);
            g2.fill(new Ellipse2D.Float(cx - r * 0.34f - hr, cy - r * 0.34f - hr, hr * 2f, hr * 2f));
        }
    }
}
