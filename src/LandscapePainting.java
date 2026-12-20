// Room 3's vacation landscape: sky, sun, clouds, birds, mountains, blossom trees, a cottage, fences, a path
// and flowers, plus the 3 spots that stay white until painted green (0 = grass, 1 = left hedge, 2 = right hedge).
// Every size is a fraction of the box, so the big puzzle canvas and the little one in the room look the same.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

public class LandscapePainting {
    public static final int GRASS = 0;
    public static final int SPOT_COUNT = 3;
    private static final Color GRASS_GREEN = new Color(84, 176, 74);
    private static final Color BUSH_GREEN = new Color(38, 124, 56);
    private static final Color BARK = new Color(110, 72, 44);
    private static final Color WOOD = new Color(150, 100, 60);
    // Each spot's box as fractions {x, y, width, height}. The grass is a rectangle; the two bushes are
    // trimmed hedges lining either side of the cottage.
    private static final double[][] SPOTS = {{0, 0.60, 1, 0.40}, {0.27, 0.52, 0.18, 0.14}, {0.55, 0.52, 0.18, 0.14}};
    // Little flowers dotted over the grass: {x, y, color number}.
    private static final double[][] FLOWERS = {{0.05, 0.80, 0}, {0.12, 0.90, 1}, {0.20, 0.76, 2}, {0.27, 0.93, 3},
        {0.31, 0.72, 4}, {0.70, 0.74, 1}, {0.76, 0.88, 0}, {0.83, 0.79, 3}, {0.90, 0.94, 2}, {0.95, 0.75, 4},
        {0.17, 0.97, 4}, {0.86, 0.70, 0}, {0.03, 0.95, 2}, {0.73, 0.96, 3}};
    private static final Color[] FLOWER_COLORS = {new Color(230, 60, 70), new Color(250, 210, 50),
        new Color(245, 140, 190), new Color(160, 90, 200), new Color(250, 150, 50)};

    private int x;
    private int y;
    private int w;
    private int h;

    public LandscapePainting(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    // A fraction across or down the box, turned into a real pixel position or size.
    private int px(double fraction) {
        return x + (int) (w * fraction);
    }

    private int py(double fraction) {
        return y + (int) (h * fraction);
    }

    private int size(double fraction) {
        return Math.max(1, (int) (w * fraction));
    }

    // Draws the whole picture. painted[spot] is true once that spot is green.
    public void draw(Graphics2D g, boolean[] painted) {
        // Nothing may spill outside the box (the mountains and trees reach past the edges), so clip to it.
        Shape oldClip = g.getClip();
        g.clipRect(x, y, w, h);
        drawSky(g);
        drawMountains(g);
        drawBlossomTree(g, 0.05, 0.22);
        drawBlossomTree(g, 0.95, 0.20);
        drawGrass(g, painted[GRASS]);
        drawFlowers(g);
        drawPath(g);
        drawCottage(g);
        drawFence(g, 0.12, 0.27);
        drawFence(g, 0.73, 0.88);
        drawHedge(g, 1, painted[1]);
        drawHedge(g, 2, painted[2]);
        g.setStroke(new BasicStroke(1));
        g.setClip(oldClip);
    }

    // Which spot is at (clickX, clickY), or -1 for none. Bushes are checked first because they overlap the grass.
    public int spotAt(int clickX, int clickY) {
        for (int spot = SPOT_COUNT - 1; spot >= 0; spot--) {
            double[] box = SPOTS[spot];
            if (clickX >= px(box[0]) && clickX <= px(box[0] + box[2])
                    && clickY >= py(box[1]) && clickY <= py(box[1] + box[3])) {
                return spot;
            }
        }
        return -1;
    }

    // A blue-to-peach sky, a glowing sun with rays, pink clouds and three birds.
    private void drawSky(Graphics2D g) {
        g.setPaint(new GradientPaint(0, y, new Color(120, 180, 235), 0, py(0.60), new Color(250, 214, 190)));
        g.fillRect(x, y, w, py(0.60) - y);
        int sun = size(0.10);
        int sunX = px(0.80);
        int sunY = py(0.08);
        g.setColor(new Color(255, 230, 120, 90));
        g.fillOval(sunX - sun / 3, sunY - sun / 3, sun + sun * 2 / 3, sun + sun * 2 / 3);
        g.setColor(new Color(255, 210, 60));
        g.setStroke(new BasicStroke(Math.max(1, w / 220f)));
        for (int ray = 0; ray < 8; ray++) {
            double angle = ray * Math.PI / 4;
            int cx = sunX + sun / 2;
            int cy = sunY + sun / 2;
            g.drawLine(cx + (int) (Math.cos(angle) * sun * 0.7), cy + (int) (Math.sin(angle) * sun * 0.7),
                    cx + (int) (Math.cos(angle) * sun * 0.95), cy + (int) (Math.sin(angle) * sun * 0.95));
        }
        g.setColor(new Color(255, 225, 80));
        g.fillOval(sunX, sunY, sun, sun);
        drawCloud(g, 0.12, 0.10);
        drawCloud(g, 0.48, 0.06);
        g.setColor(new Color(70, 60, 80));
        drawBird(g, 0.34, 0.20);
        drawBird(g, 0.39, 0.16);
        drawBird(g, 0.62, 0.24);
    }

    private void drawCloud(Graphics2D g, double left, double top) {
        g.setColor(new Color(240, 214, 232));
        g.fillOval(px(left), py(top + 0.04), size(0.10), size(0.05));
        g.fillOval(px(left + 0.04), py(top), size(0.10), size(0.07));
        g.fillOval(px(left + 0.09), py(top + 0.04), size(0.09), size(0.05));
    }

    private void drawBird(Graphics2D g, double cx, double cy) {
        int span = size(0.025);
        g.drawArc(px(cx) - span, py(cy), span, span / 2 + 1, 0, 180);
        g.drawArc(px(cx), py(cy), span, span / 2 + 1, 0, 180);
    }

    // Two rows of purple mountains along the horizon; the tall back ones have snowy tips.
    private void drawMountains(Graphics2D g) {
        double[] backPeaks = {0.10, 0.30, 0.55, 0.78};
        for (double peak : backPeaks) {
            g.setColor(new Color(156, 146, 190));
            g.fillPolygon(new int[] {px(peak - 0.16), px(peak), px(peak + 0.16)},
                    new int[] {py(0.60), py(0.26), py(0.60)}, 3);
            g.setColor(new Color(244, 240, 250));
            g.fillPolygon(new int[] {px(peak - 0.04), px(peak), px(peak + 0.04), px(peak + 0.015), px(peak - 0.015)},
                    new int[] {py(0.345), py(0.26), py(0.345), py(0.33), py(0.35)}, 5);
        }
        double[] frontPeaks = {0.0, 0.22, 0.44, 0.66, 0.90};
        g.setColor(new Color(124, 112, 164));
        for (double peak : frontPeaks) {
            g.fillPolygon(new int[] {px(peak - 0.14), px(peak), px(peak + 0.14)},
                    new int[] {py(0.60), py(0.40), py(0.60)}, 3);
        }
    }

    // A pink cherry-blossom tree: a brown trunk with fluffy pink puffs on top.
    private void drawBlossomTree(Graphics2D g, double cx, double top) {
        g.setColor(BARK);
        g.fillRect(px(cx) - size(0.008), py(top + 0.12), size(0.016), py(0.62) - py(top + 0.12));
        double[][] puffs = {{-0.05, 0.04}, {0.0, 0.0}, {0.01, 0.07}, {-0.035, 0.10}, {0.025, 0.11}};
        for (int i = 0; i < puffs.length; i++) {
            if (i % 2 == 0) {
                g.setColor(new Color(244, 170, 200));
            } else {
                g.setColor(new Color(250, 196, 216));
            }
            g.fillOval(px(cx + puffs[i][0] - 0.03), py(top + puffs[i][1]), size(0.07), size(0.05));
        }
    }

    // The grass: white with a gray outline until painted; then green with darker blades.
    private void drawGrass(Graphics2D g, boolean painted) {
        int top = py(0.60);
        int bottom = y + h;
        if (!painted) {
            g.setColor(Color.WHITE);
            g.fillRect(x, top, w, bottom - top);
            g.setColor(Color.GRAY);
            g.drawRect(x, top, w - 1, bottom - top - 1);
            return;
        }
        g.setPaint(new GradientPaint(0, top, new Color(120, 196, 92), 0, bottom, GRASS_GREEN));
        g.fillRect(x, top, w, bottom - top);
        g.setColor(new Color(50, 130, 50));
        for (int blade = 0; blade < 40; blade++) {
            double bx = (blade * 0.37) % 1.0;
            double by = 0.66 + (blade * 0.13) % 0.32;
            g.drawLine(px(bx), py(by), px(bx) + size(0.006), py(by) - size(0.02));
        }
    }

    private void drawFlowers(Graphics2D g) {
        int petal = size(0.012);
        for (double[] flower : FLOWERS) {
            int cx = px(flower[0]);
            int cy = py(flower[1]);
            g.setColor(FLOWER_COLORS[(int) flower[2]]);
            for (int i = 0; i < 5; i++) {
                double angle = i * Math.PI * 2 / 5;
                g.fillOval(cx + (int) (Math.cos(angle) * petal) - petal / 2 - 1,
                        cy + (int) (Math.sin(angle) * petal) - petal / 2 - 1, petal + 1, petal + 1);
            }
            g.setColor(new Color(255, 240, 150));
            g.fillOval(cx - 1, cy - 1, 3, 3);
        }
    }

    // A dirt path from the cottage door down to the bottom edge, with a few pebbles.
    private void drawPath(Graphics2D g) {
        g.setColor(new Color(196, 154, 108));
        g.fillPolygon(new int[] {px(0.48), px(0.52), px(0.64), px(0.36)},
                new int[] {py(0.62), py(0.62), y + h, y + h}, 4);
        g.setColor(new Color(160, 124, 90));
        double[][] pebbles = {{0.47, 0.72}, {0.53, 0.80}, {0.45, 0.90}, {0.56, 0.94}, {0.50, 0.66}};
        for (double[] pebble : pebbles) {
            g.fillOval(px(pebble[0]), py(pebble[1]), size(0.02), size(0.012));
        }
    }

    // A little cottage: warm walls, a red roof and chimney, a door, and two glowing windows.
    private void drawCottage(Graphics2D g) {
        g.setColor(new Color(236, 200, 150));
        g.fillRect(px(0.43), py(0.47), px(0.57) - px(0.43), py(0.62) - py(0.47));
        g.setColor(new Color(150, 60, 50));
        g.fillRect(px(0.535), py(0.36), size(0.018), py(0.44) - py(0.36));
        g.setColor(new Color(196, 72, 60));
        g.fillPolygon(new int[] {px(0.41), px(0.50), px(0.59)}, new int[] {py(0.48), py(0.37), py(0.48)}, 3);
        g.setColor(new Color(120, 74, 44));
        g.fillRect(px(0.488), py(0.535), px(0.512) - px(0.488), py(0.62) - py(0.535));
        g.setColor(new Color(255, 220, 100));
        g.fillRect(px(0.445), py(0.49), size(0.025), size(0.02));
        g.fillRect(px(0.53), py(0.49), size(0.025), size(0.02));
        g.setColor(new Color(120, 74, 44));
        g.drawRect(px(0.445), py(0.49), size(0.025), size(0.02));
        g.drawRect(px(0.53), py(0.49), size(0.025), size(0.02));
    }

    // A short wooden fence: posts with two rails.
    private void drawFence(Graphics2D g, double from, double to) {
        g.setColor(WOOD);
        g.fillRect(px(from), py(0.565), px(to) - px(from), Math.max(1, h / 90));
        g.fillRect(px(from), py(0.595), px(to) - px(from), Math.max(1, h / 90));
        for (double post = from; post <= to; post += 0.025) {
            g.fillRect(px(post), py(0.545), Math.max(1, w / 160), py(0.625) - py(0.545));
        }
    }

    // A trimmed hedge: a rounded block with a row of puffy bumps along its top. Unpainted it is a coloring-book
    // outline (outlineLeaves) so you can see its shape; painted it is green with light and
    // dark leaf clumps and red berries.
    private void drawHedge(Graphics2D g, int spot, boolean painted) {
        double[] box = SPOTS[spot];
        int bx = px(box[0]);
        int by = py(box[1]);
        int bw = px(box[0] + box[2]) - bx;
        int bh = py(box[1] + box[3]) - by;
        int bumps = 5;
        int bumpW = bw / bumps;
        int bumpH = bh * 2 / 5;
        Area hedge = new Area(new RoundRectangle2D.Double(bx, by + bumpH / 2, bw, bh - bumpH / 2, bh / 3, bh / 3));
        for (int i = 0; i < bumps; i++) {
            hedge.add(new Area(new Ellipse2D.Double(bx + i * bumpW - bumpW * 0.15, by, bumpW * 1.3, bumpH)));
        }
        Graphics2D inside = (Graphics2D) g.create();
        inside.clip(hedge);
        if (painted) {
            paintLeaves(inside, bx, by, bw, bh, bumps, bumpW, bumpH);
        } else {
            outlineLeaves(inside, hedge, bx, by, bw, bh, bumps, bumpW, bumpH);
        }
        inside.dispose();
        g.setColor(Color.GRAY);
        g.draw(hedge);
    }

    // The unpainted hedge, like a page in a coloring book: white, with soft gray outlines exactly where the
    // painted hedge has its leaf clumps, its darker bottom band and its berries.
    private void outlineLeaves(Graphics2D g, Area hedge, int bx, int by, int bw, int bh, int bumps, int bumpW, int bumpH) {
        g.setColor(Color.WHITE);
        g.fill(hedge);
        g.setColor(new Color(196, 196, 204));
        for (int i = 0; i < bumps; i++) {
            g.drawOval(bx + i * bumpW + bumpW / 6, by + bumpH / 6, bumpW * 2 / 3, bumpH * 2 / 3);
        }
        g.drawLine(bx, by + bh * 4 / 5, bx + bw, by + bh * 4 / 5);
        int berry = Math.max(2, bw / 22);
        for (int i = 0; i < bumps; i += 2) {
            g.drawOval(bx + i * bumpW + bumpW / 2, by + bh / 2, berry, berry);
        }
    }

    // The painted hedge's leaves: a green base, a lighter clump on each bump, a darker band at the
    // bottom, and a few red berries.
    private void paintLeaves(Graphics2D g, int bx, int by, int bw, int bh, int bumps, int bumpW, int bumpH) {
        g.setColor(BUSH_GREEN);
        g.fillRect(bx - 2, by - 2, bw + 4, bh + 4);
        g.setColor(new Color(70, 156, 72));
        for (int i = 0; i < bumps; i++) {
            g.fillOval(bx + i * bumpW + bumpW / 6, by + bumpH / 6, bumpW * 2 / 3, bumpH * 2 / 3);
        }
        g.setColor(new Color(28, 96, 44));
        g.fillRect(bx, by + bh * 4 / 5, bw, bh / 5 + 2);
        g.setColor(new Color(220, 50, 60));
        int berry = Math.max(2, bw / 22);
        for (int i = 0; i < bumps; i += 2) {
            g.fillOval(bx + i * bumpW + bumpW / 2, by + bh / 2, berry, berry);
        }
    }
}
