// Draws the five rooms as pictures and says where the clickable things are. Every picture is drawn fresh
// from the House each frame, so the rooms change as you play: curtains pull back, the neon ink glows,
// the canvas turns green, the Family Room's light comes on. Everything is drawn on an 800 x 480 "page".
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class RoomArt {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 480;
    public static final int FLOOR = 380;
    public static final String WORD_PUZZLE = House.WORD_PUZZLE;
    public static final String PALETTE = House.PALETTE;
    public static final String SORTER = House.SORTER;

    // Every door is the same size, shaped like a real door (about 2.3 times taller than wide).
    private static final Rectangle LEFT_DOOR = new Rectangle(24, 160, 94, 220);
    private static final Rectangle RIGHT_DOOR = new Rectangle(682, 160, 94, 220);
    private static final int KNICK_KNACK_SHELF = 1;   // the bookshelf's second shelf (its bottom is at y = 178)
    private static final Color WOOD_DARK = new Color(84, 54, 36);
    private static final Color WOOD = new Color(128, 86, 56);
    private static final Color GOLD = new Color(201, 162, 82);
    private static final Color GOLD_DARK = new Color(140, 105, 45);
    private static final Color NEON = new Color(120, 255, 170);
    private static final Color NEON_PINK = new Color(255, 110, 200);

    // Where each thing sits, keyed "room:name". Objects and items not listed here just aren't drawn as clickable.
    private static final HashMap<String, Rectangle> BOXES = new HashMap<String, Rectangle>();

    static {
        // The Library: knick knacks sit on the bookshelf's second shelf; the safe stands beside the
        // shelves with books stacked on its lace cloth; the word board hangs on the wall above it.
        put(1, "Bookshelves", 130, 40, 190, 340);
        put(1, "Knick knacks", 142, 117, 166, 61);
        put(1, "Books", 340, 222, 96, 56);
        put(1, "Safe", 330, 278, 124, 102);
        put(1, WORD_PUZZLE, 334, 66, 160, 100);
        put(1, "Pink curtains", 500, 36, 170, 250);
        put(1, "Master Key", 703, 104, 52, 44);
        put(1, "Birthday card", 340, 402, 44, 34);
        put(1, "Cassette tape", 396, 410, 50, 30);
        put(1, "Letter from Mom", 458, 402, 50, 34);

        put(2, "Woman's painting", 140, 46, 130, 176);
        put(2, "Child's drawing", 298, 66, 116, 124);
        put(2, "Ferris wheel painting", 440, 40, 134, 164);
        put(2, "Christmas tree painting", 590, 56, 84, 156);
        put(2, "Shelf", 290, 286, 220, 26);
        put(2, "Neon Ink and Brush", 360, 236, 80, 50);

        put(3, "Backsplash", 130, 148, 380, 70);
        put(3, "Countertops", 130, 218, 380, 26);
        put(3, "Sink", 290, 204, 100, 38);
        put(3, "Cabinet", 400, 246, 100, 130);
        put(3, "Canvas", 540, 166, 114, 92);
        put(3, PALETTE, 552, 280, 86, 26);

        put(4, "Dollhouse", 130, 196, 154, 184);
        put(4, "White bed frame", 316, 250, 226, 130);
        put(4, "Closet", 560, 56, 114, 324);
        put(4, SORTER, 378, 392, 108, 60);

        put(5, "Lamp", 136, 186, 70, 96);
        put(5, "Worn couch", 238, 268, 284, 112);
        put(5, "TV", 556, 226, 118, 96);
        put(5, "Light switch", 536, 136, 30, 46);
        put(5, "???", 290, 48, 204, 154);
        put(5, "Family painting", 290, 48, 204, 154);
        put(5, "Heart Key", 486, 190, 40, 46);
        put(5, "Silver Key", 446, 404, 56, 34);
    }

    private static void put(int room, String name, int x, int y, int w, int h) {
        BOXES.put(room + ":" + name, new Rectangle(x, y, w, h));
    }

    // ---------- Clickable areas ----------

    // Every clickable thing in the current room, worked out from the House (only what's really there).
    public static ArrayList<Hotspot> hotspots(House house) {
        ArrayList<Hotspot> spots = new ArrayList<Hotspot>();
        Room room = house.getCurrentRoom();
        int number = room.getNumber();
        for (RoomObject object : room.getObjects()) {
            addSpot(spots, number, object.getName(), Hotspot.OBJECT);
        }
        for (Item item : room.getItems()) {
            addSpot(spots, number, item.getName(), Hotspot.ITEM);
        }
        addPuzzleSpot(spots, number);
        addDoorSpots(spots, house, number);
        return spots;
    }

    private static void addSpot(ArrayList<Hotspot> spots, int room, String name, String kind) {
        Rectangle box = BOXES.get(room + ":" + name);
        if (box != null) {
            spots.add(new Hotspot(name, name, kind, box, 0));
        }
    }

    private static void addPuzzleSpot(ArrayList<Hotspot> spots, int room) {
        if (room == 1) {
            addSpot(spots, room, WORD_PUZZLE, Hotspot.PUZZLE);
        } else if (room == 3) {
            addSpot(spots, room, PALETTE, Hotspot.PUZZLE);
        } else if (room == 4) {
            addSpot(spots, room, SORTER, Hotspot.PUZZLE);
        }
    }

    // The left door goes back (or out the front door in Room 1); the right door leads on, once it appears.
    private static void addDoorSpots(ArrayList<Hotspot> spots, House house, int number) {
        if (number == 1) {
            spots.add(new Hotspot("Front door", "Front door", Hotspot.FRONT_DOOR, LEFT_DOOR, 0));
        } else {
            spots.add(new Hotspot("Back door", "Back to " + house.getRoom(number - 1).getName(), Hotspot.DOOR, LEFT_DOOR, number - 1));
        }
        if (number < house.getRoomCount()) {
            Room next = house.getRoom(number + 1);
            if (next.getDoorStatus().equals(Room.LOCKED)) {
                spots.add(new Hotspot("Next door", "Locked door", Hotspot.DOOR, RIGHT_DOOR, number + 1));
            } else if (next.getDoorStatus().equals(Room.OPEN)) {
                spots.add(new Hotspot("Next door", "Door to " + next.getName(), Hotspot.DOOR, RIGHT_DOOR, number + 1));
            }
        }
    }

    // ---------- Drawing ----------

    // Draws the whole room. time (in seconds) drives the small animations.
    public static void draw(Graphics2D g, House house, double time) {
        int number = house.getCurrentRoom().getNumber();
        if (number == 1) {
            drawLibrary(g, house, time);
        } else if (number == 2) {
            drawGallery(g, house, time);
        } else if (number == 3) {
            drawKitchen(g, house, time);
        } else if (number == 4) {
            drawPlayroom(g, house);
        } else {
            drawFamilyRoom(g, house, time);
        }
        drawDoors(g, house);
        for (Item item : house.getCurrentRoom().getItems()) {
            Rectangle box = BOXES.get(number + ":" + item.getName());
            if (box != null) {
                drawItem(g, item.getName(), box, time);
            }
        }
        if (number == 5 && !house.isLightOn()) {
            drawDarkness(g, time);
        }
        drawVignette(g);
    }

    // ---------- Room 1: The Library ----------

    private static void drawLibrary(Graphics2D g, House house, double time) {
        wall(g, new Color(104, 58, 54), new Color(70, 38, 38));
        stripes(g, new Color(255, 255, 255, 10), 22);
        woodFloor(g, new Color(112, 74, 50));
        rug(g, 250, 400, 300, 60, new Color(176, 98, 112), new Color(214, 160, 150));
        drawBookshelves(g);
        drawKnickKnacks(g, time);
        drawWordBoard(g, house);
        drawWindowAndCurtains(g, house.wasSearched("Pink curtains"), time);
        drawWindowSeat(g);
        drawSafe(g, house.isSafeOpen());
        drawBookPile(g);
        // Just for looks (not clickable): a little flower painting above the front door.
        drawLittleFlowers(g, 38, 64, 66, 60);
    }

    // The tall bookshelf. The second shelf has no books: the knick knacks sit there instead.
    private static void drawBookshelves(Graphics2D g) {
        g.setColor(WOOD_DARK);
        g.fillRect(130, 40, 190, 340);
        g.setColor(new Color(60, 38, 26));
        g.fillRect(142, 52, 166, 316);
        Random random = new Random(42);
        Color[] spines = {new Color(140, 50, 50), new Color(46, 90, 80), new Color(180, 140, 70), new Color(70, 70, 120),
            new Color(120, 90, 60), new Color(160, 110, 120), new Color(60, 100, 60)};
        for (int shelf = 0; shelf < 5; shelf++) {
            int bottom = 52 + (shelf + 1) * 63;
            int x = 144;
            if (shelf == KNICK_KNACK_SHELF) {
                x = 306;   // skip the books on this shelf
            }
            while (x < 300) {
                int width = 9 + random.nextInt(9);
                int height = 38 + random.nextInt(18);
                g.setColor(spines[random.nextInt(spines.length)]);
                g.fillRect(x, bottom - height, Math.min(width, 306 - x), height);
                g.setColor(new Color(255, 230, 180, 50));
                g.drawLine(x + 2, bottom - height + 6, Math.min(x + width - 3, 304), bottom - height + 6);
                x += width + 1;
            }
            g.setColor(WOOD);
            g.fillRect(136, bottom, 178, 6);
        }
        g.setColor(new Color(150, 110, 70));
        g.drawRect(130, 40, 190, 340);
    }

    // A dusty stack of books sitting on the safe's lace cloth.
    private static void drawBookPile(Graphics2D g) {
        Color[] colors = {new Color(90, 60, 100), new Color(150, 70, 60), new Color(60, 90, 110), new Color(170, 140, 90)};
        for (int i = 0; i < 4; i++) {
            int y = 264 - i * 13;
            int x = 346 + (i % 2) * 7;
            int width = 84 - (i % 2) * 12;
            g.setColor(colors[i]);
            g.fillRoundRect(x, y, width, 12, 4, 4);
            g.setColor(new Color(240, 230, 210));
            g.fillRect(x + width - 5, y + 2, 3, 8);
        }
        g.setColor(new Color(220, 220, 210, 60));
        g.fillRect(352, 225, 66, 3);
    }

    // On the bookshelf's second shelf: a silver constellation, a little vase, and the calico cat missing an ear.
    private static void drawKnickKnacks(Graphics2D g, double time) {
        int shelf = 178;
        drawConstellation(g, 150, shelf, time);
        g.setColor(new Color(150, 190, 200));
        g.fillOval(222, shelf - 20, 18, 20);
        g.fillRect(227, shelf - 28, 8, 10);
        g.setColor(new Color(230, 140, 160));
        g.fillOval(225, shelf - 36, 6, 6);
        g.fillOval(231, shelf - 38, 6, 6);

        drawCalicoCat(g, 256, shelf);
    }

    // A small, dainty silver constellation on a thin stand: tiny stars joined by fine silver wire.
    // The stars twinkle, so it sparkles. left is its left edge, shelf is where its base sits.
    private static void drawConstellation(Graphics2D g, int left, int shelf, double time) {
        Color silver = new Color(206, 212, 222);
        g.setColor(new Color(150, 156, 166));
        g.fillOval(left + 18, shelf - 5, 26, 6);
        g.setColor(silver);
        g.fillOval(left + 18, shelf - 6, 26, 5);
        g.drawLine(left + 31, shelf - 6, left + 31, shelf - 30);
        int[] xs = {left + 4, left + 15, left + 26, left + 34, left + 47, left + 56, left + 44};
        int[] ys = {shelf - 30, shelf - 38, shelf - 33, shelf - 44, shelf - 38, shelf - 26, shelf - 22};
        g.setColor(new Color(206, 212, 222, 200));
        for (int i = 0; i < xs.length - 1; i++) {
            g.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
        }
        g.drawLine(xs[2], ys[2], xs[6], ys[6]);
        for (int i = 0; i < xs.length; i++) {
            double twinkle = 0.6 + 0.4 * Math.sin(time * 3 + i * 1.7);
            sparkle(g, xs[i], ys[i], 2 + (int) Math.round(twinkle * 2), twinkle);
        }
    }

    // A tiny four-pointed silver star with a soft glow. glow (0 to 1) sets how bright it is right now.
    private static void sparkle(Graphics2D g, int cx, int cy, int size, double glow) {
        g.setColor(new Color(255, 255, 255, (int) (70 * glow)));
        g.fillOval(cx - size - 1, cy - size - 1, size * 2 + 2, size * 2 + 2);
        g.setColor(new Color(235, 240, 250));
        g.fillPolygon(new int[] {cx, cx + 1, cx + size, cx + 1, cx, cx - 1, cx - size, cx - 1},
                new int[] {cy - size, cy - 1, cy, cy + 1, cy + size, cy + 1, cy, cy - 1}, 8);
    }

    // A white ceramic cat with orange and grey calico patches, sitting up. It's missing one ear.
    private static void drawCalicoCat(Graphics2D g, int x, int shelf) {
        g.setColor(new Color(236, 236, 230));
        g.fillOval(x, shelf - 26, 26, 26);
        g.fillOval(x + 4, shelf - 42, 20, 20);
        g.fillPolygon(new int[] {x + 6, x + 10, x + 14}, new int[] {shelf - 38, shelf - 50, shelf - 40}, 3);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(x + 18, shelf - 16, 16, 14, -90, 150);
        g.setStroke(new BasicStroke(1));
        Color orange = new Color(226, 146, 74);
        Color grey = new Color(120, 118, 116);
        g.setColor(orange);
        g.fillOval(x + 3, shelf - 22, 10, 9);
        g.fillOval(x + 15, shelf - 10, 8, 7);
        g.fillOval(x + 5, shelf - 41, 8, 7);
        g.setColor(grey);
        g.fillOval(x + 16, shelf - 23, 7, 7);
        g.fillOval(x + 5, shelf - 9, 6, 5);
        g.fillOval(x + 16, shelf - 40, 6, 5);
        g.setColor(new Color(60, 60, 60));
        g.fillOval(x + 10, shelf - 34, 3, 3);
        g.fillOval(x + 17, shelf - 34, 3, 3);
        g.setColor(new Color(220, 140, 150));
        g.fillOval(x + 13, shelf - 30, 3, 2);
    }

    // The letter board shows the last Wordle guess in its colors, or REVEAL in green once solved.
    // It's drawn inside its clickable box, so moving the box moves the board.
    private static void drawWordBoard(Graphics2D g, House house) {
        Rectangle box = BOXES.get("1:" + WORD_PUZZLE);
        frame(g, box.x, box.y, box.width, box.height, WOOD, WOOD_DARK);
        g.setColor(new Color(40, 34, 32));
        g.fillRect(box.x + 8, box.y + 8, box.width - 16, box.height - 16);
        WordPuzzle puzzle = house.getWordPuzzle();
        String word = "??????";
        String colors = "      ";
        if (puzzle.getGuesses().size() > 0) {
            word = puzzle.getGuesses().get(puzzle.getGuesses().size() - 1);
            colors = puzzle.colorLetters(word);
        }
        int gap = 3;
        int tile = (box.width - 20 - gap * (WordPuzzle.LENGTH - 1)) / WordPuzzle.LENGTH;
        int top = box.y + box.height / 2 - tile * 6 / 10;
        g.setFont(new Font("SansSerif", Font.BOLD, tile * 3 / 4));
        for (int i = 0; i < WordPuzzle.LENGTH; i++) {
            int x = box.x + 10 + i * (tile + gap);
            g.setColor(tileColor(colors.charAt(i)));
            g.fillRoundRect(x, top, tile, tile * 6 / 5, 4, 4);
            g.setColor(Color.WHITE);
            centerText(g, ("" + word.charAt(i)).toUpperCase(), x + tile / 2, top + tile * 9 / 10);
        }
    }

    private static Color tileColor(char code) {
        if (code == WordPuzzle.GREEN) {
            return new Color(106, 170, 100);
        } else if (code == WordPuzzle.YELLOW) {
            return new Color(201, 180, 88);
        } else if (code == WordPuzzle.GRAY) {
            return new Color(110, 112, 114);
        }
        return new Color(80, 70, 66);
    }

    // A night window with silky pink curtains that sway a little. Once searched, they're pulled back.
    private static void drawWindowAndCurtains(Graphics2D g, boolean pulledBack, double time) {
        g.setPaint(new GradientPaint(0, 56, new Color(24, 30, 70), 0, 250, new Color(70, 60, 110)));
        g.fillRect(522, 56, 126, 196);
        g.setColor(new Color(250, 245, 220));
        g.fillOval(600, 76, 26, 26);
        g.setColor(new Color(24, 30, 70));
        g.fillOval(608, 72, 24, 24);
        g.setColor(new Color(255, 255, 255, 180));
        int[][] stars = {{540, 80}, {570, 120}, {552, 170}, {620, 150}, {590, 200}, {632, 210}};
        for (int[] star : stars) {
            int twinkle = (int) (1.5 + Math.sin(time * 2 + star[0]) * 1.2);
            g.fillOval(star[0], star[1], 2 + twinkle, 2 + twinkle);
        }
        g.setColor(WOOD_DARK);
        g.fillRect(522, 150, 126, 5);
        g.fillRect(583, 56, 5, 196);
        g.setStroke(new BasicStroke(6));
        g.drawRect(522, 56, 126, 196);
        g.setStroke(new BasicStroke(1));
        g.setColor(GOLD);
        g.fillRoundRect(500, 40, 170, 8, 6, 6);

        double sway = Math.sin(time * 0.9) * 4;
        int reach = 62;
        if (pulledBack) {
            reach = 22;
        }
        drawCurtain(g, 504, reach, sway, 1);
        drawCurtain(g, 666, reach, -sway, -1);
    }

    // One curtain hanging from the rod: wide at the top, gathered in the middle, flaring at the bottom.
    private static void drawCurtain(Graphics2D g, int edge, int reach, double sway, int direction) {
        int inner = edge + direction * reach;
        GeneralPath path = new GeneralPath();
        path.moveTo(edge, 44);
        path.lineTo(inner, 44);
        path.quadTo(inner - direction * reach * 0.35 + sway, 170, inner + sway, 286);
        path.lineTo(edge, 286);
        path.closePath();
        g.setPaint(new GradientPaint(edge, 0, new Color(232, 150, 176), inner, 0, new Color(250, 196, 214)));
        g.fill(path);
        g.setColor(new Color(190, 100, 130, 120));
        for (int fold = 1; fold <= 3; fold++) {
            int x = edge + direction * reach * fold / 4;
            g.drawLine(x, 48, (int) (x + sway * fold / 3), 282);
        }
    }

    // A big heavy safe beside the bookshelf. A lace cloth is draped over its top half, "hiding" it, but the
    // steel box, its dial and keypad still show underneath. Opened, its door swings out and it's empty.
    private static void drawSafe(Graphics2D g, boolean open) {
        int x = 330;
        int y = 282;
        int w = 124;
        int h = 98;
        g.setColor(new Color(40, 40, 44));
        g.fillRect(x + 8, y + h - 2, 12, 4);
        g.fillRect(x + w - 20, y + h - 2, 12, 4);
        g.setPaint(new GradientPaint(x, y, new Color(124, 128, 134), x + w, y + h, new Color(66, 68, 74)));
        g.fillRoundRect(x, y, w, h - 2, 8, 8);
        if (open) {
            g.setColor(new Color(28, 26, 30));
            g.fillRect(x + 10, y + 44, w - 20, h - 56);
            int[] doorX = {x + w, x + w + 38, x + w + 38, x + w};
            int[] doorY = {y + 40, y + 34, y + h + 2, y + h - 8};
            g.setColor(new Color(110, 114, 120));
            g.fillPolygon(doorX, doorY, 4);
            g.setColor(new Color(80, 82, 88));
            g.drawPolygon(doorX, doorY, 4);
        } else {
            g.setColor(new Color(92, 94, 100));
            g.drawRoundRect(x + 10, y + 10, w - 20, h - 22, 6, 6);
            g.setColor(new Color(200, 200, 205));
            g.fillOval(x + 24, y + 54, 26, 26);
            g.setColor(new Color(80, 82, 88));
            g.drawLine(x + 37, y + 67, x + 37, y + 57);
            g.setColor(new Color(50, 54, 52));
            g.fillRect(x + 80, y + 52, 22, 30);
            g.setColor(new Color(130, 220, 150));
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 2; col++) {
                    g.fillRect(x + 84 + col * 8, y + 56 + row * 8, 5, 5);
                }
            }
        }
        drawLace(g, x - 6, y - 4, w + 12, 46);
    }

    // The lace cloth: cream with a scalloped bottom edge and little holes that let the grey steel show through.
    private static void drawLace(Graphics2D g, int x, int y, int w, int drop) {
        Color lace = new Color(250, 246, 236);
        g.setColor(lace);
        g.fillRoundRect(x, y, w, drop, 6, 6);
        for (int sx = x; sx < x + w - 4; sx += 12) {
            g.fillOval(sx, y + drop - 7, 13, 13);
        }
        g.setColor(new Color(110, 112, 118, 170));
        for (int row = 0; row < 3; row++) {
            for (int sx = x + 8 + (row % 2) * 8; sx < x + w - 8; sx += 16) {
                g.fillOval(sx, y + 12 + row * 10, 5, 5);
            }
        }
        g.setColor(new Color(222, 212, 196));
        g.drawLine(x + 2, y + 6, x + w - 2, y + 6);
        for (int sx = x + 6; sx < x + w - 4; sx += 12) {
            g.fillOval(sx, y + drop + 1, 3, 3);
        }
    }

    // Decoration only: a plain wooden bench under the window, in a light honey wood so it stands out
    // from the dark wall and floor.
    private static void drawWindowSeat(Graphics2D g) {
        Color honey = new Color(204, 160, 102);
        Color honeyDark = new Color(150, 108, 62);
        g.setColor(honeyDark);
        g.fillRect(522, 322, 9, 58);
        g.fillRect(639, 322, 9, 58);
        g.fillRect(531, 352, 108, 5);
        g.setColor(honey);
        g.fillRoundRect(512, 306, 146, 16, 6, 6);
        g.setColor(new Color(226, 186, 128));
        g.drawLine(516, 309, 654, 309);
        g.setColor(honeyDark);
        g.drawRoundRect(512, 306, 146, 16, 6, 6);
    }

    // Decoration only: a tiny framed vase of pink flowers.
    private static void drawLittleFlowers(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(244, 232, 214));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(100, 150, 150));
        g.fillOval(x + w / 2 - 9, y + h - 24, 18, 18);
        g.setColor(new Color(90, 140, 80));
        g.drawLine(x + w / 2, y + h - 22, x + w / 2 - 10, y + 16);
        g.drawLine(x + w / 2, y + h - 22, x + w / 2 + 10, y + 14);
        g.drawLine(x + w / 2, y + h - 22, x + w / 2, y + 10);
        g.setColor(new Color(230, 130, 160));
        g.fillOval(x + w / 2 - 15, y + 11, 10, 10);
        g.fillOval(x + w / 2 + 5, y + 9, 10, 10);
        g.setColor(new Color(245, 180, 200));
        g.fillOval(x + w / 2 - 5, y + 5, 10, 10);
        g.setColor(GOLD);
        g.setStroke(new BasicStroke(4));
        g.drawRect(x + 2, y + 2, w - 4, h - 4);
        g.setStroke(new BasicStroke(1));
    }

    // ---------- Room 2: The Gallery ----------

    private static void drawGallery(Graphics2D g, House house, double time) {
        wall(g, new Color(44, 72, 80), new Color(30, 48, 56));
        g.setColor(new Color(36, 58, 64));
        g.fillRect(0, 300, WIDTH, 80);
        g.setColor(new Color(170, 140, 90, 120));
        g.drawLine(0, 300, WIDTH, 300);
        woodFloor(g, new Color(96, 66, 46));
        drawSmallFrames(g);
        spotlight(g, 205);
        spotlight(g, 356);
        spotlight(g, 507);
        spotlight(g, 632);
        drawWomansPainting(g, house.isWomanPaintingDone(), time);
        drawChildsDrawing(g);
        drawFerrisWheel(g, time);
        drawChristmasTree(g, time);
        g.setColor(WOOD);
        g.fillRect(290, 286, 220, 10);
        g.setColor(WOOD_DARK);
        g.fillPolygon(new int[] {306, 326, 306}, new int[] {296, 296, 316}, 3);
        g.fillPolygon(new int[] {494, 474, 494}, new int[] {296, 296, 316}, 3);
    }

    // "Covered in paintings": little frames everywhere that you can't inspect.
    private static void drawSmallFrames(Graphics2D g) {
        int[][] frames = {{140, 240, 40, 34}, {196, 250, 30, 40}, {560, 236, 46, 34}, {620, 244, 30, 30},
            {430, 216, 26, 30}, {250, 236, 30, 26}, {300, 216, 40, 30}};
        Color[] fills = {new Color(190, 140, 110), new Color(120, 150, 170), new Color(200, 180, 120),
            new Color(150, 110, 140), new Color(110, 140, 100), new Color(210, 160, 150), new Color(170, 170, 200)};
        for (int i = 0; i < frames.length; i++) {
            int[] f = frames[i];
            frame(g, f[0], f[1], f[2], f[3], GOLD_DARK, new Color(90, 70, 40));
            g.setColor(fills[i]);
            g.fillRect(f[0] + 4, f[1] + 4, f[2] - 8, f[3] - 8);
        }
    }

    private static void spotlight(Graphics2D g, int x) {
        g.setPaint(new GradientPaint(x, 0, new Color(255, 240, 200, 60), x, 260, new Color(255, 240, 200, 0)));
        g.fillPolygon(new int[] {x - 12, x + 12, x + 80, x - 80}, new int[] {0, 0, 260, 260}, 4);
    }

    // The blonde woman in a birthday hat. After the neon ink, "1989" glows across her painting.
    private static void drawWomansPainting(Graphics2D g, boolean inked, double time) {
        frame(g, 140, 46, 130, 176, GOLD, GOLD_DARK);
        g.setPaint(new GradientPaint(0, 58, new Color(250, 214, 200), 0, 210, new Color(236, 180, 170)));
        g.fillRect(152, 58, 106, 152);
        g.setColor(new Color(250, 214, 110));
        g.fillOval(172, 104, 66, 84);
        g.setColor(new Color(110, 160, 190));
        g.fillRoundRect(170, 168, 70, 44, 30, 30);
        g.setColor(new Color(248, 210, 180));
        g.fillOval(181, 112, 48, 56);
        g.setColor(new Color(250, 214, 110));
        g.fillArc(176, 104, 58, 40, 0, 180);
        g.setColor(new Color(70, 50, 50));
        g.fillOval(194, 134, 5, 5);
        g.fillOval(211, 134, 5, 5);
        g.setColor(new Color(200, 80, 90));
        g.setStroke(new BasicStroke(2));
        g.drawArc(196, 142, 18, 12, 200, 140);
        g.setStroke(new BasicStroke(1));
        partyHat(g, 205, 70, 34, 44, new Color(120, 190, 210), new Color(250, 120, 160));
        if (inked) {
            neonText(g, "1989", 205, 200, 30, NEON_PINK, time);
        }
    }

    private static void drawChildsDrawing(Graphics2D g) {
        AffineTransform saved = g.getTransform();
        g.rotate(-0.04, 356, 128);
        g.setColor(new Color(252, 250, 244));
        g.fillRect(298, 66, 116, 124);
        g.setColor(new Color(230, 220, 160, 200));
        g.fillRect(340, 60, 32, 12);
        g.setColor(new Color(250, 200, 40));
        g.fillOval(380, 74, 22, 22);
        g.setStroke(new BasicStroke(2.5f));
        int[] people = {318, 346, 372};
        Color[] crayons = {new Color(220, 70, 80), new Color(60, 110, 200), new Color(230, 120, 190)};
        for (int i = 0; i < people.length; i++) {
            int x = people[i];
            int size = 1;
            if (i == 2) {
                size = 0;
            }
            g.setColor(crayons[i]);
            g.drawOval(x - 6, 112 + (1 - size) * 10, 12, 12);
            g.drawLine(x, 124 + (1 - size) * 10, x, 152);
            g.drawLine(x - 9, 134, x + 9, 134);
            g.drawLine(x, 152, x - 7, 170);
            g.drawLine(x, 152, x + 7, 170);
        }
        g.setColor(new Color(140, 90, 50));
        g.drawOval(388, 152, 18, 11);
        g.drawLine(390, 162, 389, 172);
        g.drawLine(403, 162, 404, 172);
        g.drawOval(400, 146, 9, 9);
        g.setColor(new Color(80, 170, 80));
        g.drawLine(302, 176, 410, 178);
        g.setStroke(new BasicStroke(1));
        g.setTransform(saved);
    }

    // A ferris wheel at sunset. It turns slowly and its lights twinkle.
    private static void drawFerrisWheel(Graphics2D g, double time) {
        frame(g, 440, 40, 134, 164, GOLD, GOLD_DARK);
        g.setPaint(new GradientPaint(0, 52, new Color(250, 150, 110), 0, 192, new Color(160, 80, 130)));
        g.fillRect(452, 52, 110, 140);
        g.setColor(new Color(255, 210, 120));
        g.fillOval(480, 150, 54, 54);
        g.setColor(new Color(90, 50, 80));
        g.fillRect(452, 176, 110, 16);
        int cx = 507;
        int cy = 116;
        int radius = 44;
        g.setColor(new Color(70, 40, 70));
        g.setStroke(new BasicStroke(2));
        g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g.drawLine(cx, cy, cx - 22, 178);
        g.drawLine(cx, cy, cx + 22, 178);
        double turn = time * 0.25;
        for (int spoke = 0; spoke < 8; spoke++) {
            double angle = turn + spoke * Math.PI / 4;
            int x = cx + (int) (Math.cos(angle) * radius);
            int y = cy + (int) (Math.sin(angle) * radius);
            g.setColor(new Color(70, 40, 70));
            g.drawLine(cx, cy, x, y);
            int glow = (int) (180 + 70 * Math.sin(time * 3 + spoke));
            g.setColor(new Color(255, glow, 120));
            g.fillOval(x - 5, y - 5, 10, 10);
        }
        g.setStroke(new BasicStroke(1));
    }

    private static void drawChristmasTree(Graphics2D g, double time) {
        frame(g, 590, 56, 84, 156, GOLD, GOLD_DARK);
        g.setColor(new Color(30, 40, 60));
        g.fillRect(600, 66, 64, 136);
        g.setColor(new Color(40, 110, 60));
        g.fillPolygon(new int[] {632, 604, 660}, new int[] {84, 140, 140}, 3);
        g.fillPolygon(new int[] {632, 600, 664}, new int[] {110, 178, 176}, 3);
        g.setColor(new Color(110, 70, 40));
        g.fillRect(626, 177, 12, 14);
        g.setColor(new Color(255, 220, 80));
        g.fillOval(626, 76, 12, 12);
        Color[] baubles = {Color.RED, new Color(80, 160, 255), new Color(255, 200, 60), new Color(230, 110, 220)};
        int[][] spots = {{620, 126}, {641, 120}, {612, 160}, {634, 150}, {650, 166}, {628, 170}, {646, 136}};
        for (int i = 0; i < spots.length; i++) {
            int shine = (int) (Math.sin(time * 2 + i) * 1.5);
            g.setColor(baubles[i % baubles.length]);
            g.fillOval(spots[i][0], spots[i][1] + (i % 3), 6 + shine, 6 + shine);
        }
    }

    // ---------- Room 3: The Kitchen ----------

    private static void drawKitchen(Graphics2D g, House house, double time) {
        wall(g, new Color(250, 238, 222), new Color(236, 220, 200));
        flowerWallpaper(g);
        checkerFloor(g, new Color(246, 236, 224), new Color(222, 186, 186));
        // Upper cabinets.
        g.setColor(new Color(244, 232, 210));
        g.fillRect(130, 36, 380, 84);
        g.setColor(new Color(200, 180, 150));
        for (int x = 130; x < 510; x += 95) {
            g.drawRect(x + 4, 40, 87, 76);
            g.fillOval(x + 82, 74, 5, 5);
        }
        drawBacksplash(g, time);
        g.setColor(new Color(214, 184, 140));
        g.fillRect(124, 218, 392, 26);
        g.setColor(new Color(186, 154, 110));
        g.drawLine(124, 243, 516, 243);
        drawLowerCabinets(g, house.wasSearched("Cabinet"));
        drawSink(g);
        drawTableAndCanvas(g, house);
    }

    private static void flowerWallpaper(Graphics2D g) {
        for (int y = 20; y < FLOOR; y += 40) {
            for (int x = 10 + (y / 40 % 2) * 20; x < WIDTH; x += 40) {
                g.setColor(new Color(232, 170, 180, 110));
                for (int petal = 0; petal < 4; petal++) {
                    double angle = petal * Math.PI / 2;
                    g.fillOval(x + (int) (Math.cos(angle) * 4) - 3, y + (int) (Math.sin(angle) * 4) - 3, 6, 6);
                }
                g.setColor(new Color(240, 210, 120, 140));
                g.fillOval(x - 2, y - 2, 4, 4);
            }
        }
    }

    // Pink tiles with sparkles that twinkle on and off.
    private static void drawBacksplash(Graphics2D g, double time) {
        g.setColor(new Color(236, 160, 182));
        g.fillRect(130, 148, 380, 70);
        g.setColor(new Color(250, 200, 214));
        for (int x = 130; x <= 510; x += 19) {
            g.drawLine(x, 148, x, 218);
        }
        for (int y = 148; y <= 218; y += 14) {
            g.drawLine(130, y, 510, y);
        }
        Random random = new Random(9);
        for (int i = 0; i < 26; i++) {
            int x = 134 + random.nextInt(372);
            int y = 152 + random.nextInt(62);
            double glow = Math.sin(time * 2.4 + i * 1.7);
            if (glow > 0.3) {
                int size = (int) (glow * 7);
                g.setColor(new Color(255, 255, 255, (int) (glow * 230)));
                g.drawLine(x - size, y, x + size, y);
                g.drawLine(x, y - size, x, y + size);
            }
        }
    }

    // Plain cabinet doors, and the special Cabinet: flowers glued to its corner and lace along the bottom.
    private static void drawLowerCabinets(Graphics2D g, boolean searched) {
        g.setColor(new Color(244, 232, 210));
        g.fillRect(130, 244, 380, 136);
        g.setColor(new Color(200, 180, 150));
        for (int x = 130; x < 400; x += 90) {
            g.drawRect(x + 4, 250, 82, 124);
            g.fillOval(x + 74, 306, 5, 5);
        }
        g.setColor(new Color(250, 240, 222));
        if (searched) {
            g.setColor(new Color(60, 50, 44));
            g.fillRect(404, 250, 92, 124);
            g.setColor(new Color(250, 240, 222));
            g.fillPolygon(new int[] {404, 380, 380, 404}, new int[] {250, 258, 368, 374}, 4);
        } else {
            g.fillRect(404, 250, 92, 124);
            g.setColor(new Color(200, 180, 150));
            g.drawRect(404, 250, 92, 124);
            g.fillOval(410, 306, 5, 5);
        }
        Color[] petals = {new Color(240, 120, 150), new Color(250, 200, 90), new Color(170, 130, 220)};
        for (int i = 0; i < 3; i++) {
            int x = 478 - i * 10;
            int y = 258 + i * 8;
            g.setColor(petals[i]);
            g.fillOval(x - 5, y - 5, 10, 10);
            g.setColor(new Color(255, 240, 160));
            g.fillOval(x - 2, y - 2, 4, 4);
        }
        g.setColor(Color.WHITE);
        for (int x = 400; x < 500; x += 7) {
            g.drawOval(x, 368, 7, 7);
        }
    }

    private static void drawSink(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 214, new Color(190, 130, 70), 0, 240, new Color(120, 76, 40)));
        g.fillRoundRect(296, 218, 88, 18, 10, 10);
        g.setColor(new Color(170, 116, 60));
        g.setStroke(new BasicStroke(4));
        g.drawArc(326, 196, 24, 26, 0, 180);
        g.drawLine(326, 210, 326, 220);
        g.setStroke(new BasicStroke(1));
    }

    // The dining table with the color palette, and the canvas on an easel (it turns green as you paint it).
    private static void drawTableAndCanvas(Graphics2D g, House house) {
        g.setColor(WOOD);
        g.fillRect(540, 258, 6, 50);
        g.fillRect(648, 258, 6, 50);
        g.setColor(new Color(250, 248, 242));
        g.fillRect(516, 296, 160, 14);
        for (int x = 516; x < 676; x += 10) {
            g.fillOval(x, 304, 10, 10);
        }
        g.setColor(WOOD_DARK);
        g.fillRect(528, 314, 8, 66);
        g.fillRect(656, 314, 8, 66);
        frame(g, 540, 166, 114, 92, new Color(240, 232, 220), new Color(180, 170, 160));
        drawMiniCanvas(g, house, 546, 172, 102, 80);
        g.setColor(new Color(214, 180, 130));
        g.fill(new Ellipse2D.Double(552, 280, 86, 24));
        Color[] paints = {Color.BLACK, Color.YELLOW, Color.WHITE, Color.RED};
        for (int i = 0; i < paints.length; i++) {
            g.setColor(paints[i]);
            g.fillOval(562 + i * 17, 286, 11, 11);
        }
    }

    // The same landscape as CanvasPanel, small: sky, sun, path, and three spots that are white until painted.
    private static void drawMiniCanvas(Graphics2D g, House house, int x, int y, int w, int h) {
        int horizon = y + h * 60 / 100;
        g.setColor(new Color(170, 215, 245));
        g.fillRect(x, y, w, horizon - y);
        g.setColor(Color.YELLOW);
        g.fillOval(x + w * 78 / 100, y + 6, 12, 12);
        g.setColor(spotColor(house, 0, new Color(70, 170, 70)));
        g.fillRect(x, horizon, w, y + h - horizon);
        g.setColor(new Color(170, 130, 90));
        g.fillPolygon(new int[] {x + w * 48 / 100, x + w * 52 / 100, x + w * 64 / 100, x + w * 36 / 100},
                new int[] {horizon, horizon, y + h, y + h}, 4);
        g.setColor(spotColor(house, 1, new Color(35, 120, 50)));
        g.fillOval(x + w * 8 / 100, y + h * 42 / 100, w * 22 / 100, h * 26 / 100);
        g.setColor(spotColor(house, 2, new Color(35, 120, 50)));
        g.fillOval(x + w * 68 / 100, y + h * 40 / 100, w * 24 / 100, h * 28 / 100);
    }

    private static Color spotColor(House house, int spot, Color green) {
        if (house.isCanvasSpotPainted(spot)) {
            return green;
        }
        return Color.WHITE;
    }

    // ---------- Room 4: The Playroom ----------

    private static void drawPlayroom(Graphics2D g, House house) {
        wall(g, new Color(196, 220, 238), new Color(176, 200, 226));
        starWallpaper(g);
        woodFloor(g, new Color(186, 150, 112));
        rug(g, 300, 410, 260, 56, new Color(250, 200, 120), new Color(240, 150, 150));
        drawCrayonDrawings(g);
        drawDollhouse(g, house.wasSearched("Dollhouse"));
        drawBed(g);
        drawCloset(g);
        drawShapeSorter(g, house.getShapeBoard());
    }

    private static void starWallpaper(Graphics2D g) {
        Random random = new Random(4);
        for (int i = 0; i < 40; i++) {
            int x = random.nextInt(WIDTH);
            int y = random.nextInt(FLOOR - 20);
            g.setColor(new Color(255, 255, 255, 120));
            star(g, x, y, 5 + random.nextInt(4));
        }
        g.setColor(new Color(255, 255, 255, 140));
        g.fillOval(330, 60, 60, 26);
        g.fillOval(352, 48, 44, 32);
        g.fillOval(460, 90, 50, 22);
    }

    private static void drawCrayonDrawings(Graphics2D g) {
        g.setColor(new Color(252, 250, 244));
        g.fillRect(320, 120, 70, 54);
        g.fillRect(410, 104, 60, 70);
        g.setStroke(new BasicStroke(2));
        g.setColor(new Color(240, 90, 90));
        g.drawPolygon(new int[] {330, 355, 380}, new int[] {164, 132, 164}, 3);
        g.setColor(new Color(90, 140, 230));
        g.drawOval(426, 116, 28, 28);
        g.setColor(new Color(250, 190, 40));
        g.drawLine(420, 160, 460, 160);
        g.setStroke(new BasicStroke(1));
    }

    // A pink dollhouse with a tiny front door. After it's searched, the tiny door stands open.
    private static void drawDollhouse(Graphics2D g, boolean searched) {
        g.setColor(new Color(150, 80, 90));
        g.fillPolygon(new int[] {120, 207, 294}, new int[] {262, 196, 262}, 3);
        g.setColor(new Color(244, 182, 196));
        g.fillRect(134, 262, 146, 118);
        g.setColor(new Color(255, 250, 230));
        g.fillRect(148, 276, 32, 28);
        g.fillRect(234, 276, 32, 28);
        g.fillRect(148, 322, 32, 28);
        g.setColor(new Color(150, 80, 90));
        g.drawLine(164, 276, 164, 304);
        g.drawLine(250, 276, 250, 304);
        if (searched) {
            g.setColor(new Color(60, 40, 40));
            g.fillRect(194, 330, 26, 50);
            g.setColor(new Color(160, 110, 80));
            g.fillPolygon(new int[] {194, 182, 182, 194}, new int[] {330, 334, 384, 380}, 4);
        } else {
            g.setColor(new Color(160, 110, 80));
            g.fillRect(194, 330, 26, 50);
            g.setColor(GOLD);
            g.fillOval(214, 354, 4, 4);
        }
    }

    // A small bed with a white frame and a patchwork blanket.
    private static void drawBed(Graphics2D g) {
        g.setColor(new Color(250, 250, 248));
        g.fillRoundRect(316, 250, 18, 130, 8, 8);
        g.fillRoundRect(524, 290, 18, 90, 8, 8);
        g.fillRoundRect(316, 252, 60, 50, 20, 20);
        g.setColor(Color.WHITE);
        g.fillRoundRect(338, 290, 70, 26, 16, 16);
        Color[] patches = {new Color(240, 160, 170), new Color(160, 200, 230), new Color(250, 220, 140), new Color(180, 220, 170)};
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 6; col++) {
                g.setColor(patches[(row + col) % patches.length]);
                g.fillRect(334 + col * 32, 312 + row * 18, 32, 18);
            }
        }
        g.setColor(new Color(220, 210, 200));
        g.fillRect(334, 366, 192, 10);
    }

    private static void drawCloset(Graphics2D g) {
        g.setColor(new Color(240, 236, 228));
        g.fillRect(560, 56, 114, 324);
        g.setColor(new Color(70, 60, 70));
        g.fillRect(620, 66, 46, 304);
        g.setColor(new Color(180, 170, 160));
        g.drawLine(622, 84, 664, 84);
        Color[] clothes = {new Color(240, 140, 160), new Color(250, 220, 120), new Color(140, 190, 230)};
        for (int i = 0; i < 3; i++) {
            int x = 626 + i * 13;
            g.setColor(clothes[i]);
            g.fillPolygon(new int[] {x, x + 12, x + 14, x - 2}, new int[] {88, 88, 130, 130}, 4);
        }
        g.setColor(new Color(200, 80, 80));
        g.fillOval(628, 352, 14, 8);
        g.fillOval(644, 352, 14, 8);
        g.setColor(new Color(200, 190, 180));
        g.drawRect(566, 62, 52, 312);
        g.fillOval(608, 210, 6, 6);
    }

    // The shape sorter box: each placed shape shows in its hole, in color.
    private static void drawShapeSorter(Graphics2D g, ShapeBoard board) {
        g.setColor(new Color(220, 70, 70));
        g.fillRoundRect(378, 404, 108, 48, 8, 8);
        g.setColor(new Color(250, 210, 80));
        g.fillRect(378, 396, 108, 10);
        Color[] colors = {new Color(80, 150, 230), new Color(90, 190, 110), new Color(250, 200, 50),
            new Color(240, 110, 160), new Color(170, 110, 220), new Color(250, 150, 70)};
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            int x = 386 + (i % 3) * 32;
            int y = 410 + (i / 3) * 20;
            if (board.isPlaced(ShapeBoard.SHAPES[i])) {
                g.setColor(colors[i]);
            } else {
                g.setColor(new Color(90, 30, 30));
            }
            g.fillOval(x, y, 22, 14);
        }
    }

    // ---------- Room 5: The Family Room ----------

    private static void drawFamilyRoom(Graphics2D g, House house, double time) {
        wall(g, new Color(150, 122, 92), new Color(120, 96, 72));
        g.setColor(new Color(110, 86, 62));
        g.fillRect(0, 290, WIDTH, 90);
        g.setColor(new Color(90, 70, 50));
        g.drawLine(0, 290, WIDTH, 290);
        carpet(g);
        drawWallPainting(g, house, time);
        drawLightSwitch(g, house.isLightOn());
        drawLampAndStand(g, time);
        drawCouch(g);
        drawTV(g, time);
    }

    private static void carpet(Graphics2D g) {
        g.setColor(new Color(140, 96, 80));
        g.fillRect(0, FLOOR, WIDTH, HEIGHT - FLOOR);
        g.setColor(new Color(160, 112, 92));
        for (int x = 0; x < WIDTH; x += 6) {
            g.drawLine(x, FLOOR, x + 3, HEIGHT);
        }
    }

    // An empty nail at first. At 4/4 photo pieces something hangs in the dark ("???"). When the light comes
    // on, it's the Family painting (and the cloth that covered it lies on the floor).
    private static void drawWallPainting(Graphics2D g, House house, double time) {
        Room room = house.getCurrentRoom();
        if (room.findObject("Family painting") != null) {
            g.setColor(new Color(220, 210, 200));
            g.fillOval(290, 388, 130, 34);
            g.fillOval(330, 378, 90, 30);
            drawFamilyPainting(g, house.isFamilyInked(), time);
        } else if (room.findObject("???") != null) {
            g.setColor(new Color(210, 200, 190));
            g.fillRoundRect(296, 52, 192, 150, 20, 20);
            g.setColor(new Color(180, 170, 160));
            for (int x = 310; x < 480; x += 26) {
                g.drawLine(x, 56, x - 6, 200);
            }
        } else {
            g.setColor(new Color(70, 60, 50));
            g.fillOval(388, 60, 6, 6);
        }
    }

    // The woman, the dad, the child and the dog, with birthday hats stickered on, and the date in the corner.
    private static void drawFamilyPainting(Graphics2D g, boolean inked, double time) {
        frame(g, 290, 48, 204, 154, GOLD, GOLD_DARK);
        g.setPaint(new GradientPaint(0, 60, new Color(200, 226, 240), 0, 190, new Color(250, 236, 210)));
        g.fillRect(302, 60, 180, 130);
        g.setColor(new Color(150, 200, 130));
        g.fillRect(302, 168, 180, 22);
        person(g, 336, 112, new Color(250, 214, 110), new Color(110, 160, 190), 1.0);
        person(g, 384, 108, new Color(110, 70, 40), new Color(90, 110, 80), 1.1);
        person(g, 418, 134, new Color(250, 214, 110), new Color(240, 150, 170), 0.65);
        g.setColor(new Color(170, 120, 70));
        g.fillOval(442, 164, 30, 16);
        g.fillOval(462, 154, 14, 14);
        g.fillRect(446, 176, 4, 8);
        g.fillRect(464, 176, 4, 8);
        partyHat(g, 336, 92, 14, 18, new Color(250, 120, 160), new Color(255, 230, 120));
        partyHat(g, 384, 88, 14, 18, new Color(120, 190, 210), new Color(255, 230, 120));
        partyHat(g, 418, 116, 12, 15, new Color(170, 230, 140), new Color(255, 230, 120));
        g.setColor(new Color(90, 70, 60));
        g.setFont(new Font("Serif", Font.ITALIC, 10));
        g.drawString("May 10th, 1989", 306, 186);
        if (inked) {
            Random random = new Random(3);
            for (int i = 0; i < 7; i++) {
                int x = 432 + random.nextInt(40);
                int y = 140 + random.nextInt(40);
                handprint(g, x, y, time + i);
            }
        }
    }

    private static void person(Graphics2D g, int x, int y, Color hair, Color shirt, double size) {
        int head = (int) (24 * size);
        g.setColor(shirt);
        g.fillRoundRect(x - (int) (16 * size), y + head - 2, (int) (32 * size), (int) (52 * size), 14, 14);
        g.setColor(hair);
        g.fillOval(x - head / 2 - 3, y - 3, head + 6, head + 4);
        g.setColor(new Color(248, 210, 180));
        g.fillOval(x - head / 2, y, head, head);
    }

    private static void handprint(Graphics2D g, int x, int y, double time) {
        int alpha = (int) (150 + 90 * Math.sin(time * 2.5));
        g.setColor(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), alpha));
        g.fillOval(x, y + 4, 8, 8);
        for (int finger = 0; finger < 4; finger++) {
            g.fillOval(x - 1 + finger * 3, y, 2, 5);
        }
    }

    private static void drawLightSwitch(Graphics2D g, boolean on) {
        g.setColor(new Color(240, 234, 220));
        g.fillRoundRect(538, 140, 26, 40, 5, 5);
        g.setColor(new Color(170, 160, 150));
        g.drawRoundRect(538, 140, 26, 40, 5, 5);
        g.setColor(new Color(220, 214, 200));
        if (on) {
            g.fillRect(546, 148, 10, 12);
        } else {
            g.fillRect(546, 160, 10, 12);
        }
    }

    // The night stand and the pretty lamp, the room's only light. Its glow flickers a little.
    private static void drawLampAndStand(Graphics2D g, double time) {
        float flicker = (float) (0.85 + 0.1 * Math.sin(time * 7) + 0.05 * Math.sin(time * 13));
        Point2D center = new Point2D.Float(171, 220);
        Color[] glow = {new Color(255, 220, 150, (int) (140 * flicker)), new Color(255, 220, 150, 0)};
        g.setPaint(new RadialGradientPaint(center, 140, new float[] {0f, 1f}, glow));
        g.fillOval(31, 80, 280, 280);
        g.setColor(WOOD_DARK);
        g.fillRect(130, 280, 82, 100);
        g.setColor(WOOD);
        g.fillRect(126, 276, 90, 8);
        g.setColor(GOLD_DARK);
        g.fillOval(158, 268, 26, 10);
        g.fillRect(168, 230, 6, 40);
        g.setColor(new Color(255, 236, 200));
        g.fillPolygon(new int[] {150, 192, 204, 138}, new int[] {190, 190, 234, 234}, 4);
        g.setColor(Color.WHITE);
        for (int x = 138; x < 204; x += 6) {
            g.fillOval(x, 230, 7, 7);
        }
    }

    // The worn couch: sagging cushions and a patch.
    private static void drawCouch(Graphics2D g) {
        Color fabric = new Color(130, 90, 110);
        g.setColor(fabric.darker());
        g.fillRoundRect(250, 268, 260, 70, 30, 30);
        g.setColor(fabric);
        g.fillRoundRect(238, 300, 40, 80, 20, 20);
        g.fillRoundRect(482, 300, 40, 80, 20, 20);
        g.fillRect(270, 330, 220, 40);
        g.setColor(fabric.brighter());
        for (int i = 0; i < 3; i++) {
            g.fill(new Arc2D.Double(272 + i * 72, 316, 72, 34, 0, -180, Arc2D.CHORD));
            g.fillRect(272 + i * 72, 316, 72, 16);
        }
        g.setColor(new Color(180, 150, 100));
        g.fillRect(420, 342, 22, 16);
        g.setColor(new Color(120, 90, 60));
        g.drawRect(420, 342, 22, 16);
        g.setColor(WOOD_DARK);
        g.fillRect(256, 370, 8, 10);
        g.fillRect(496, 370, 8, 10);
    }

    // An old TV on a small table. The screen shows flickering static.
    private static void drawTV(Graphics2D g, double time) {
        g.setColor(WOOD);
        g.fillRect(552, 318, 126, 10);
        g.fillRect(560, 328, 8, 52);
        g.fillRect(662, 328, 8, 52);
        g.setColor(new Color(70, 62, 56));
        g.fillRoundRect(560, 232, 110, 86, 12, 12);
        g.setColor(new Color(40, 40, 44));
        g.fillRoundRect(570, 242, 76, 64, 14, 14);
        Random random = new Random((long) (time * 12));
        for (int i = 0; i < 120; i++) {
            int shade = 90 + random.nextInt(120);
            g.setColor(new Color(shade, shade, shade, 120));
            g.fillRect(574 + random.nextInt(68), 246 + random.nextInt(56), 2, 2);
        }
        g.setColor(new Color(160, 150, 140));
        g.fillOval(652, 252, 10, 10);
        g.fillOval(652, 272, 10, 10);
        g.setColor(new Color(60, 56, 54));
        g.drawLine(600, 232, 582, 204);
        g.drawLine(630, 232, 650, 204);
    }

    // Before the light comes on, the room is dark except around the lamp.
    private static void drawDarkness(Graphics2D g, double time) {
        float flicker = (float) (0.04 * Math.sin(time * 7));
        Point2D center = new Point2D.Float(171, 230);
        Color[] shade = {new Color(10, 6, 14, 0), new Color(10, 6, 14, (int) (205 * (1 - flicker)))};
        g.setPaint(new RadialGradientPaint(center, 300, new float[] {0.15f, 1f}, shade));
        g.fillRect(0, 0, WIDTH, HEIGHT);
    }

    // ---------- Doors and items ----------

    private static void drawDoors(Graphics2D g, House house) {
        int number = house.getCurrentRoom().getNumber();
        if (number == 1) {
            drawFrontDoor(g);
        } else {
            drawDoor(g, LEFT_DOOR, Room.OPEN);
        }
        if (number < house.getRoomCount()) {
            drawDoor(g, RIGHT_DOOR, house.getRoom(number + 1).getDoorStatus());
        }
    }

    // A hidden door isn't drawn at all. A locked one has a padlock; an open one shows the dark room beyond.
    private static void drawDoor(Graphics2D g, Rectangle box, String status) {
        if (status.equals(Room.HIDDEN)) {
            return;
        }
        g.setColor(new Color(60, 40, 28));
        g.fillRect(box.x - 6, box.y - 6, box.width + 12, box.height + 6);
        if (status.equals(Room.OPEN)) {
            g.setPaint(new GradientPaint(box.x, box.y, new Color(20, 14, 12), box.x + box.width, box.y + box.height, new Color(60, 44, 36)));
            g.fillRect(box.x, box.y, box.width, box.height);
            g.setColor(WOOD);
            g.fillPolygon(new int[] {box.x, box.x + 24, box.x + 24, box.x},
                    new int[] {box.y, box.y + 12, box.y + box.height - 4, box.y + box.height}, 4);
            return;
        }
        g.setColor(WOOD);
        g.fillRect(box.x, box.y, box.width, box.height);
        g.setColor(WOOD_DARK);
        g.drawRect(box.x + 10, box.y + 12, box.width - 20, 80);
        g.drawRect(box.x + 10, box.y + 106, box.width - 20, 90);
        padlock(g, box.x + box.width - 30, box.y + 104);
    }

    // The front door: a heavy wooden door with a small half-round stained-glass window near the top and two
    // panels below. Two quiet brass keyholes sit right above the handle; the top one's plate is a little heart.
    private static void drawFrontDoor(Graphics2D g) {
        Rectangle box = LEFT_DOOR;
        g.setColor(new Color(50, 32, 24));
        g.fillRect(box.x - 6, box.y - 6, box.width + 12, box.height + 6);
        g.setColor(new Color(96, 40, 40));
        g.fillRect(box.x, box.y, box.width, box.height);
        drawMosaicWindow(g, box.x + 21, box.y + 18, 46, 37);
        g.setColor(new Color(74, 30, 30));
        g.drawRect(box.x + 12, box.y + 70, box.width - 40, 62);
        g.drawRect(box.x + 12, box.y + 146, box.width - 24, 58);

        int handleX = box.x + box.width - 14;
        int handleY = box.y + 126;
        keyhole(g, handleX, handleY - 42, true);
        keyhole(g, handleX, handleY - 20, false);
        g.setColor(GOLD_DARK);
        g.fillOval(handleX - 6, handleY - 5, 12, 12);
        g.setColor(GOLD);
        g.fillOval(handleX - 6, handleY - 6, 11, 11);
    }

    // Stained glass: jagged triangles of pink, blue and yellow glass between dark lead lines,
    // inside a window shaped like a half circle sitting on a short, wide rectangle, with a little rose at the top.
    private static void drawMosaicWindow(Graphics2D g, int x, int y, int w, int h) {
        Area arch = new Area(new Ellipse2D.Double(x, y, w, w));
        arch.intersect(new Area(new Rectangle(x, y, w, w / 2)));
        arch.add(new Area(new Rectangle(x, y + w / 2, w, h - w / 2)));
        Shape oldClip = g.getClip();
        g.clip(arch);
        Color[] glass = {new Color(226, 120, 150), new Color(110, 170, 210), new Color(244, 208, 110),
            new Color(246, 170, 190), new Color(160, 206, 226), new Color(250, 228, 160)};
        int cols = 3;
        int rows = 3;
        int[][] px = new int[rows + 1][cols + 1];
        int[][] py = new int[rows + 1][cols + 1];
        Random random = new Random(11);
        for (int r = 0; r <= rows; r++) {
            for (int c = 0; c <= cols; c++) {
                px[r][c] = x + c * w / cols + jitter(random, c, cols);
                py[r][c] = y + r * h / rows + jitter(random, r, rows);
            }
        }
        g.setStroke(new BasicStroke(1.6f));
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int[] xs1 = {px[r][c], px[r][c + 1], px[r + 1][c]};
                int[] ys1 = {py[r][c], py[r][c + 1], py[r + 1][c]};
                int[] xs2 = {px[r][c + 1], px[r + 1][c + 1], px[r + 1][c]};
                int[] ys2 = {py[r][c + 1], py[r + 1][c + 1], py[r + 1][c]};
                glassPiece(g, xs1, ys1, glass[random.nextInt(glass.length)]);
                glassPiece(g, xs2, ys2, glass[random.nextInt(glass.length)]);
            }
        }
        g.setColor(new Color(236, 110, 140));
        g.fillOval(x + w / 2 - 6, y + w / 2 - 17, 12, 12);
        g.setColor(new Color(38, 30, 30));
        g.drawOval(x + w / 2 - 6, y + w / 2 - 17, 12, 12);
        g.setClip(oldClip);
        g.setStroke(new BasicStroke(3));
        g.draw(arch);
        g.setStroke(new BasicStroke(1));
    }

    // Moves a mosaic corner a few pixels at random, but never on the outside edge.
    private static int jitter(Random random, int index, int last) {
        if (index == 0 || index == last) {
            return 0;
        }
        return random.nextInt(11) - 5;
    }

    private static void glassPiece(Graphics2D g, int[] xs, int[] ys, Color color) {
        g.setColor(color);
        g.fillPolygon(xs, ys, 3);
        g.setColor(new Color(38, 30, 30));
        g.drawPolygon(xs, ys, 3);
    }

    // A realistic keyhole on a brass plate: a round top and a narrow slot below it. heartPlate gives the
    // plate a heart shape (the Heart Key's lock), so you only notice it if you look closely.
    private static void keyhole(Graphics2D g, int cx, int cy, boolean heartPlate) {
        g.setColor(GOLD_DARK);
        if (heartPlate) {
            heart(g, cx, cy - 1, 16);
            g.setColor(GOLD);
            heart(g, cx, cy - 2, 14);
        } else {
            g.fillRoundRect(cx - 5, cy - 8, 10, 17, 5, 5);
            g.setColor(GOLD);
            g.fillRoundRect(cx - 5, cy - 9, 9, 16, 5, 5);
        }
        g.setColor(new Color(24, 18, 16));
        g.fillOval(cx - 2, cy - 5, 4, 4);
        g.fillPolygon(new int[] {cx - 1, cx + 1, cx + 2, cx - 2}, new int[] {cy - 2, cy - 2, cy + 3, cy + 3}, 4);
    }

    private static void drawItem(Graphics2D g, String name, Rectangle box, double time) {
        int cx = box.x + box.width / 2;
        int cy = box.y + box.height / 2;
        double bob = Math.sin(time * 2) * 2;
        if (name.equals("Master Key")) {
            key(g, cx, (int) (cy + bob), GOLD);
        } else if (name.equals("Heart Key")) {
            g.setColor(GOLD);
            g.drawLine(cx, box.y, cx, cy - 8);
            heartKey(g, cx, (int) (cy + bob));
        } else if (name.equals("Silver Key")) {
            key(g, cx, cy, new Color(200, 205, 215));
        } else if (name.equals("Neon Ink and Brush")) {
            drawInk(g, box, time);
        } else if (name.equals("Birthday card")) {
            g.setColor(new Color(244, 170, 196));
            g.fillRect(box.x + 4, box.y + 4, 36, 26);
            g.setColor(new Color(255, 230, 120));
            centerText(g, "4", box.x + 22, box.y + 24);
        } else if (name.equals("Cassette tape")) {
            g.setColor(new Color(50, 50, 56));
            g.fillRoundRect(box.x + 3, box.y + 4, 44, 24, 4, 4);
            g.setColor(new Color(250, 240, 220));
            g.fillRect(box.x + 8, box.y + 8, 34, 8);
            g.setColor(new Color(120, 120, 130));
            g.fillOval(box.x + 12, box.y + 18, 7, 7);
            g.fillOval(box.x + 31, box.y + 18, 7, 7);
        } else if (name.equals("Letter from Mom")) {
            g.setColor(new Color(250, 246, 236));
            g.fillRect(box.x + 4, box.y + 6, 40, 26);
            g.setColor(new Color(200, 120, 140));
            g.drawLine(box.x + 4, box.y + 6, box.x + 24, box.y + 20);
            g.drawLine(box.x + 44, box.y + 6, box.x + 24, box.y + 20);
            heart(g, box.x + 24, box.y + 22, 8);
        }
    }

    // A jar of glowing ink and a little brush on the shelf.
    private static void drawInk(Graphics2D g, Rectangle box, double time) {
        int alpha = (int) (110 + 60 * Math.sin(time * 3));
        g.setColor(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), alpha / 2));
        g.fillOval(box.x - 4, box.y + 2, 60, 52);
        g.setColor(new Color(220, 240, 240, 200));
        g.fillRoundRect(box.x + 10, box.y + 16, 30, 34, 8, 8);
        g.setColor(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), 230));
        g.fillRoundRect(box.x + 13, box.y + 26, 24, 22, 6, 6);
        g.setColor(new Color(60, 60, 60));
        g.fillRect(box.x + 12, box.y + 10, 26, 7);
        g.setColor(WOOD);
        g.setStroke(new BasicStroke(3));
        g.drawLine(box.x + 48, box.y + 48, box.x + 72, box.y + 18);
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(50, 40, 40));
        g.fillOval(box.x + 68, box.y + 12, 8, 10);
    }

    // ---------- Small drawing helpers ----------

    private static void wall(Graphics2D g, Color top, Color bottom) {
        g.setPaint(new GradientPaint(0, 0, top, 0, FLOOR, bottom));
        g.fillRect(0, 0, WIDTH, FLOOR);
    }

    private static void stripes(Graphics2D g, Color color, int gap) {
        g.setColor(color);
        for (int x = 0; x < WIDTH; x += gap) {
            g.fillRect(x, 0, gap / 2, FLOOR);
        }
    }

    private static void woodFloor(Graphics2D g, Color color) {
        g.setPaint(new GradientPaint(0, FLOOR, color, 0, HEIGHT, color.darker()));
        g.fillRect(0, FLOOR, WIDTH, HEIGHT - FLOOR);
        g.setColor(new Color(0, 0, 0, 40));
        for (int y = FLOOR + 14; y < HEIGHT; y += 16) {
            g.drawLine(0, y, WIDTH, y);
        }
        for (int x = 40; x < WIDTH; x += 90) {
            for (int row = 0; row < 7; row++) {
                int y = FLOOR + row * 16;
                g.drawLine(x + (row % 2) * 45, y, x + (row % 2) * 45, y + 14);
            }
        }
        g.setColor(new Color(60, 40, 30));
        g.fillRect(0, FLOOR - 6, WIDTH, 8);
    }

    private static void checkerFloor(Graphics2D g, Color light, Color dark) {
        for (int row = 0; row * 25 + FLOOR < HEIGHT; row++) {
            for (int col = 0; col * 40 < WIDTH; col++) {
                if ((row + col) % 2 == 0) {
                    g.setColor(light);
                } else {
                    g.setColor(dark);
                }
                g.fillRect(col * 40, FLOOR + row * 25, 40, 25);
            }
        }
        g.setColor(new Color(200, 180, 160));
        g.fillRect(0, FLOOR - 4, WIDTH, 5);
    }

    private static void rug(Graphics2D g, int x, int y, int w, int h, Color outer, Color inner) {
        g.setColor(outer);
        g.fillOval(x, y, w, h);
        g.setColor(inner);
        g.fillOval(x + 16, y + 8, w - 32, h - 16);
        g.setColor(outer);
        g.fillOval(x + 40, y + 18, w - 80, h - 36);
    }

    private static void frame(Graphics2D g, int x, int y, int w, int h, Color light, Color dark) {
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRect(x + 4, y + 5, w, h);
        g.setPaint(new GradientPaint(x, y, light, x + w, y + h, dark));
        g.fillRect(x, y, w, h);
    }

    private static void partyHat(Graphics2D g, int x, int y, int w, int h, Color hat, Color pom) {
        g.setColor(hat);
        g.fillPolygon(new int[] {x, x - w / 2, x + w / 2}, new int[] {y, y + h, y + h}, 3);
        g.setColor(new Color(255, 255, 255, 160));
        g.drawLine(x - w / 4, y + h / 2, x + w / 4, y + h / 2 + 4);
        g.setColor(pom);
        g.fillOval(x - 4, y - 5, 8, 8);
    }

    // Glowing text: a soft blurred halo drawn a few times, then the bright letters on top.
    private static void neonText(Graphics2D g, String text, int centerX, int baseline, int size, Color color, double time) {
        g.setFont(new Font("SansSerif", Font.BOLD, size));
        int pulse = (int) (60 + 50 * Math.sin(time * 3));
        for (int spread = 4; spread >= 1; spread--) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), pulse / spread));
            for (int dx = -spread; dx <= spread; dx += spread) {
                centerText(g, text, centerX + dx, baseline);
                centerText(g, text, centerX, baseline + dx);
            }
        }
        g.setColor(new Color(255, 240, 250));
        centerText(g, text, centerX, baseline);
    }

    private static void centerText(Graphics2D g, String text, int centerX, int baseline) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }

    private static void padlock(Graphics2D g, int x, int y) {
        g.setColor(new Color(200, 170, 80));
        g.setStroke(new BasicStroke(3));
        g.drawArc(x + 3, y - 10, 14, 18, 0, 180);
        g.setStroke(new BasicStroke(1));
        g.fillRoundRect(x, y, 20, 18, 4, 4);
        g.setColor(new Color(80, 60, 30));
        g.fillOval(x + 8, y + 5, 4, 6);
    }

    private static void key(Graphics2D g, int cx, int cy, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(3));
        g.drawOval(cx - 18, cy - 7, 14, 14);
        g.drawLine(cx - 4, cy, cx + 18, cy);
        g.drawLine(cx + 12, cy, cx + 12, cy + 6);
        g.drawLine(cx + 17, cy, cx + 17, cy + 5);
        g.setStroke(new BasicStroke(1));
    }

    private static void heartKey(Graphics2D g, int cx, int cy) {
        g.setColor(GOLD);
        heart(g, cx, cy - 2, 16);
        g.setStroke(new BasicStroke(3));
        g.drawLine(cx, cy + 4, cx, cy + 18);
        g.drawLine(cx, cy + 14, cx + 5, cy + 14);
        g.setStroke(new BasicStroke(1));
    }

    // A heart centered at (cx, cy), made of two circles and a triangle.
    private static void heart(Graphics2D g, int cx, int cy, int size) {
        int half = size / 2;
        g.fillOval(cx - half, cy - half, half + 1, half + 1);
        g.fillOval(cx, cy - half, half + 1, half + 1);
        g.fillPolygon(new int[] {cx - half, cx + half + 1, cx}, new int[] {cy - 1, cy - 1, cy + half + 2}, 3);
    }

    private static void star(Graphics2D g, int cx, int cy, int radius) {
        Polygon star = new Polygon();
        for (int point = 0; point < 10; point++) {
            double angle = -Math.PI / 2 + point * Math.PI / 5;
            int r = radius;
            if (point % 2 == 1) {
                r = radius / 2;
            }
            star.addPoint(cx + (int) (Math.cos(angle) * r), cy + (int) (Math.sin(angle) * r));
        }
        g.fillPolygon(star);
    }

    // Soft dark edges around the picture, like an old photograph.
    private static void drawVignette(Graphics2D g) {
        Point2D center = new Point2D.Float(WIDTH / 2f, HEIGHT / 2f);
        Color[] edge = {new Color(0, 0, 0, 0), new Color(20, 10, 10, 110)};
        g.setPaint(new RadialGradientPaint(center, 520, new float[] {0.55f, 1f}, edge));
        g.fill(new RoundRectangle2D.Double(0, 0, WIDTH, HEIGHT, 0, 0));
    }
}
