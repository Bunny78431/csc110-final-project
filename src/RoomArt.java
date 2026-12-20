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
    // How far the woman's painting and the ferris wheel painting moved when they traded places.
    private static final int GALLERY_SWAP = 300;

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

        // The Gallery: the ferris wheel hangs on the left, the woman's painting on the right (GALLERY_SWAP).
        put(2, "Ferris wheel painting", 140, 40, 134, 164);
        put(2, "Child's drawing", 298, 66, 116, 124);
        put(2, "Woman's painting", 440, 46, 130, 176);
        put(2, "Christmas tree painting", 590, 56, 84, 156);
        put(2, "Shelf", 290, 286, 220, 26);
        put(2, "Neon Ink and Brush", 360, 236, 80, 50);

        // The Kitchen: all four upper cabinet doors are "Cabinet" (extra copies are named "Cabinet 2" and on).
        put(3, "Backsplash", 130, 148, 380, 70);
        put(3, "Sink", 296, 182, 52, 30);
        put(3, "Cabinet", 134, 40, 87, 76);
        put(3, "Cabinet 2", 229, 40, 87, 76);
        put(3, "Cabinet 3", 324, 40, 87, 76);
        put(3, "Cabinet 4", 419, 40, 87, 76);
        put(3, "Canvas", 540, 166, 114, 92);
        put(3, PALETTE, 552, 280, 86, 26);

        put(4, "Dollhouse", 130, 196, 154, 184);
        put(4, "Gray bed frame", 316, 250, 226, 130);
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

    // Adds the thing's box, plus any extra copies ("Cabinet 2", "Cabinet 3", ...) that all act as the same thing.
    private static void addSpot(ArrayList<Hotspot> spots, int room, String name, String kind) {
        Rectangle box = BOXES.get(room + ":" + name);
        int copy = 2;
        while (box != null) {
            spots.add(new Hotspot(name, name, kind, box, 0));
            box = BOXES.get(room + ":" + name + " " + copy);
            copy++;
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
            drawPlayroom(g, house, time);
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
        // The two paintings are drawn in each other's old spot: slide the "page" over, draw, slide it back.
        g.translate(GALLERY_SWAP, 0);
        drawWomansPainting(g, house.isWomanPaintingDone(), time);
        g.translate(-GALLERY_SWAP * 2, 0);
        drawFerrisWheel(g, time);
        g.translate(GALLERY_SWAP, 0);
        drawChildsDrawing(g);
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
            {520, 236, 26, 30}, {250, 236, 30, 26}, {300, 216, 40, 30}};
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

    // The blonde woman in a birthday hat. After the neon ink, a thin green stroke shows a small "1989".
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
            inkSwatch(g, 164, 186, 82, time);
        }
    }

    // One thin brush stroke of the green neon ink, with ragged ends and bristle streaks, and the small
    // date it uncovered: "1989" shows only where the ink was painted.
    private static void inkSwatch(Graphics2D g, int x, int y, int w, double time) {
        int glow = (int) (190 + 40 * Math.sin(time * 3));
        g.setColor(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), glow / 4));
        g.fillRoundRect(x - 3, y - 3, w + 6, 20, 12, 12);
        int[] xs = {x, x + 6, x + w / 2, x + w - 4, x + w + 2, x + w - 2, x + w / 2, x + 4, x - 2};
        int[] ys = {y + 2, y, y + 1, y - 1, y + 5, y + 13, y + 14, y + 15, y + 9};
        g.setColor(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(), glow));
        g.fillPolygon(xs, ys, xs.length);
        g.setColor(new Color(60, 200, 110, 140));
        for (int streak = 0; streak < 3; streak++) {
            g.drawLine(x + 4, y + 4 + streak * 4, x + w - 6, y + 3 + streak * 4);
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(new Color(14, 84, 44));
        centerText(g, "1989", x + w / 2, y + 12);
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

    // A painting of a ferris wheel at sunset. The wheel stands still (it's a painting); its lights twinkle softly.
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
        for (int spoke = 0; spoke < 8; spoke++) {
            double angle = 0.2 + spoke * Math.PI / 4;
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

    // Light dusty rose cabinets: darker than the light yellow wall, lighter than the pink backsplash.
    private static final Color CABINET = new Color(242, 198, 204);
    private static final Color CABINET_LINE = new Color(196, 138, 150);
    // The glued-on flowers along the upper cabinets' lace: {door, x inside the door, color number}.
    private static final int[][] CABINET_FLOWERS = {{0, 16, 0}, {0, 66, 1}, {1, 42, 2}, {2, 22, 3}, {2, 70, 4}, {3, 48, 5}};
    private static final Color[] FLOWER_COLORS = {new Color(240, 120, 150), new Color(176, 140, 226),
        new Color(250, 140, 100), new Color(250, 204, 70), new Color(120, 180, 230), new Color(236, 96, 120)};

    private static void drawKitchen(Graphics2D g, House house, double time) {
        wall(g, new Color(255, 251, 226), new Color(250, 243, 206));
        flowerWallpaper(g);
        plankFloor(g, new Color(222, 225, 230), new Color(190, 195, 204));
        drawUpperCabinets(g, house.wasSearched("Cabinet"), time);
        drawBacksplash(g, time);
        drawLowerCabinets(g, time);
        drawSink(g);
        drawTableAndCanvas(g, house);
    }

    private static void flowerWallpaper(Graphics2D g) {
        for (int y = 20; y < FLOOR; y += 40) {
            for (int x = 10 + (y / 40 % 2) * 20; x < WIDTH; x += 40) {
                g.setColor(new Color(238, 214, 130, 90));
                for (int petal = 0; petal < 4; petal++) {
                    double angle = petal * Math.PI / 2;
                    g.fillOval(x + (int) (Math.cos(angle) * 4) - 3, y + (int) (Math.sin(angle) * 4) - 3, 6, 6);
                }
                g.setColor(new Color(255, 255, 240, 200));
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

    // The four upper cabinets. Every one of them is the "Cabinet": lace along the top of each door, a few
    // glued-on flowers, and a diamond handle. Once searched, the right-hand door hangs open.
    private static void drawUpperCabinets(Graphics2D g, boolean searched, double time) {
        g.setColor(CABINET);
        g.fillRect(130, 36, 380, 84);
        for (int door = 0; door < 4; door++) {
            int x = 134 + door * 95;
            if (searched && door == 3) {
                drawOpenUpperDoor(g, x);
            } else {
                g.setColor(CABINET_LINE);
                g.drawRect(x, 40, 87, 76);
                cabinetLace(g, x + 1, 41, 86);
                diamondHandle(g, x + 44, 104, time + door * 1.3);
            }
        }
        for (int[] flower : CABINET_FLOWERS) {
            if (!(searched && flower[0] == 3)) {
                fivePetalFlower(g, 134 + flower[0] * 95 + flower[1], 50, 4, FLOWER_COLORS[flower[2]]);
            }
        }
    }

    // The searched cabinet: a dark, empty inside, and its door swung out to the right.
    private static void drawOpenUpperDoor(Graphics2D g, int x) {
        g.setColor(new Color(60, 50, 44));
        g.fillRect(x, 40, 87, 76);
        g.setColor(new Color(90, 76, 66));
        g.fillRect(x + 2, 76, 83, 3);
        int[] xs = {x + 87, x + 106, x + 106, x + 87};
        int[] ys = {40, 46, 110, 116};
        g.setColor(CABINET);
        g.fillPolygon(xs, ys, 4);
        g.setColor(CABINET_LINE);
        g.drawPolygon(xs, ys, 4);
    }

    // A narrow strip of lace along the top of a door: a scalloped bottom edge and a row of tiny holes.
    private static void cabinetLace(Graphics2D g, int x, int y, int w) {
        g.setColor(new Color(255, 252, 244));
        g.fillRect(x, y, w, 7);
        for (int sx = x; sx < x + w - 3; sx += 7) {
            g.fillOval(sx, y + 3, 7, 8);
        }
        g.setColor(new Color(214, 200, 180));
        for (int sx = x + 3; sx < x + w - 3; sx += 7) {
            g.fillOval(sx, y + 3, 2, 2);
        }
    }

    // A flower with five round petals and a yellow middle.
    private static void fivePetalFlower(Graphics2D g, int cx, int cy, int petal, Color color) {
        g.setColor(color);
        for (int i = 0; i < 5; i++) {
            double angle = i * Math.PI * 2 / 5 - Math.PI / 2;
            int x = cx + (int) Math.round(Math.cos(angle) * petal);
            int y = cy + (int) Math.round(Math.sin(angle) * petal);
            g.fillOval(x - petal / 2 - 1, y - petal / 2 - 1, petal + 2, petal + 2);
        }
        g.setColor(new Color(255, 236, 140));
        g.fillOval(cx - 2, cy - 2, 5, 5);
    }

    // A small, shiny diamond-shaped handle: a light top facet, a darker bottom one, and a twinkle now and then.
    private static void diamondHandle(Graphics2D g, int cx, int cy, double time) {
        int[] xs = {cx, cx + 5, cx, cx - 5};
        int[] ys = {cy - 6, cy, cy + 6, cy};
        g.setColor(new Color(176, 204, 232));
        g.fillPolygon(xs, ys, 4);
        g.setColor(new Color(236, 248, 255));
        g.fillPolygon(new int[] {cx, cx + 5, cx - 5}, new int[] {cy - 6, cy, cy}, 3);
        g.setColor(new Color(110, 140, 170));
        g.drawPolygon(xs, ys, 4);
        double glow = Math.sin(time * 2.2);
        if (glow > 0.6) {
            sparkle(g, cx + 3, cy - 4, 4, glow);
        }
    }

    // Five plain lower cabinet doors under the countertop bar, with diamond handles (just decoration).
    private static void drawLowerCabinets(Graphics2D g, double time) {
        g.setColor(CABINET);
        g.fillRect(130, 222, 380, 158);
        for (int column = 0; column < 5; column++) {
            int x = 134 + column * 76;
            g.setColor(CABINET_LINE);
            g.drawRect(x, 230, 68, 144);
            diamondHandle(g, x + 34, 244, time + column * 0.9);
        }
    }

    // The countertop is just a thin honey-wood bar (like the Library's window seat), and the sink shows only as
    // its bronze gooseneck faucet standing on top of the bar.
    private static void drawSink(Graphics2D g) {
        Color honey = new Color(204, 160, 102);
        Color honeyDark = new Color(150, 108, 62);
        g.setColor(honey);
        g.fillRoundRect(124, 212, 392, 12, 6, 6);
        g.setColor(new Color(226, 186, 128));
        g.drawLine(128, 215, 512, 215);
        g.setColor(honeyDark);
        g.drawRoundRect(124, 212, 392, 12, 6, 6);
        g.setColor(new Color(130, 84, 42));
        g.fillRect(314, 206, 12, 6);
        g.setStroke(new BasicStroke(4));
        g.drawLine(320, 208, 320, 194);
        g.drawArc(320, 184, 20, 20, 0, 180);
        g.drawLine(340, 194, 340, 200);
        g.setStroke(new BasicStroke(3));
        g.drawLine(306, 210, 306, 202);
        g.drawLine(334, 210, 334, 204);
        g.setStroke(new BasicStroke(1));
    }

    // The dining table under its long lace cloth, a tabletop easel holding the canvas (it turns green as you
    // paint it), and the color palette with all eight colors.
    private static void drawTableAndCanvas(Graphics2D g, House house) {
        g.setColor(WOOD_DARK);
        g.fillRect(528, 330, 8, 50);
        g.fillRect(656, 330, 8, 50);
        g.setColor(WOOD);
        g.fillRect(512, 290, 168, 6);
        drawLace(g, 512, 294, 168, 38);
        drawEaselAndCanvas(g, house);
        g.setColor(new Color(214, 180, 130));
        g.fill(new Ellipse2D.Double(552, 280, 86, 24));
        g.setColor(new Color(176, 140, 96));
        g.fillOval(624, 290, 8, 6);
        Color[] paints = {new Color(220, 40, 40), new Color(250, 140, 30), Color.YELLOW, new Color(250, 150, 190),
            new Color(140, 70, 180), new Color(124, 78, 44), Color.WHITE, Color.BLACK};
        for (int i = 0; i < paints.length; i++) {
            g.setColor(paints[i]);
            g.fillOval(558 + i * 8, 285 + (i % 2) * 7, 7, 7);
        }
    }

    // A wooden tabletop easel: a back leg and two slanted front legs, a ledge the canvas rests on, and a clamp
    // holding the canvas's top edge. The canvas is the same picture as the Room Puzzle tab, just small.
    private static void drawEaselAndCanvas(Graphics2D g, House house) {
        g.setColor(WOOD_DARK);
        g.setStroke(new BasicStroke(4));
        g.drawLine(597, 150, 597, 290);
        g.setColor(WOOD);
        g.setStroke(new BasicStroke(5));
        g.drawLine(597, 148, 556, 292);
        g.drawLine(597, 148, 638, 292);
        g.setStroke(new BasicStroke(1));
        frame(g, 540, 166, 114, 92, new Color(240, 232, 220), new Color(180, 170, 160));
        boolean[] painted = new boolean[LandscapePainting.SPOT_COUNT];
        for (int spot = 0; spot < painted.length; spot++) {
            painted[spot] = house.isCanvasSpotPainted(spot);
        }
        new LandscapePainting(546, 172, 102, 80).draw(g, painted);
        g.setColor(WOOD);
        g.fillRect(532, 256, 130, 8);
        g.fillRect(590, 160, 14, 10);
        g.setColor(WOOD_DARK);
        g.drawLine(532, 263, 661, 263);
        g.drawRect(590, 160, 14, 10);
    }

    // ---------- Room 4: The Playroom ----------

    private static void drawPlayroom(Graphics2D g, House house, double time) {
        wall(g, new Color(196, 220, 238), new Color(176, 200, 226));
        starWallpaper(g);
        drawWallClouds(g);
        drawFairyLights(g, time);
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
    }

    // Puffy cloud decals stuck all over the wall: {x, y, size}.
    private static void drawWallClouds(Graphics2D g) {
        int[][] clouds = {{40, 70, 10}, {180, 120, 8}, {250, 64, 12}, {400, 196, 9}, {480, 70, 11}, {300, 220, 7},
            {700, 120, 9}, {520, 230, 7}, {56, 150, 6}};
        g.setColor(new Color(255, 255, 255, 170));
        for (int[] cloud : clouds) {
            int x = cloud[0];
            int y = cloud[1];
            int s = cloud[2];
            g.fillOval(x, y, s * 6, s * 3);
            g.fillOval(x + s * 2, y - s * 2, s * 4, s * 4);
            g.fillOval(x + s * 4, y - s, s * 4, s * 3);
            g.fillRoundRect(x, y + s, s * 8, s * 2, s * 2, s * 2);
        }
    }

    // Fairy lights strung along the top of the wall in little swoops. Each tiny bulb twinkles on its own.
    private static void drawFairyLights(Graphics2D g, double time) {
        Color[] colors = {new Color(255, 226, 120), new Color(255, 160, 200), new Color(160, 240, 200),
            new Color(255, 190, 140), new Color(200, 170, 255)};
        int bulb = 0;
        for (int x = 0; x < WIDTH; x += 100) {
            GeneralPath wire = new GeneralPath();
            wire.moveTo(x, 12);
            wire.quadTo(x + 50, 52, x + 100, 12);
            g.setColor(new Color(80, 90, 110));
            g.draw(wire);
            // Points along the same curve: the bulbs hang from the wire.
            for (int i = 1; i <= 4; i++) {
                double t = i / 5.0;
                double bx = (1 - t) * (1 - t) * x + 2 * (1 - t) * t * (x + 50) + t * t * (x + 100);
                double by = (1 - t) * (1 - t) * 12 + 2 * (1 - t) * t * 52 + t * t * 12;
                fairyBulb(g, (int) bx, (int) by + 3, colors[bulb % colors.length], time + bulb * 1.7);
                bulb++;
            }
        }
    }

    private static void fairyBulb(Graphics2D g, int x, int y, Color color, double time) {
        double glow = 0.55 + 0.45 * Math.sin(time * 2.6);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (70 * glow)));
        g.fillOval(x - 7, y - 7, 14, 14);
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (130 + 125 * glow)));
        g.fillOval(x - 3, y - 3, 6, 7);
    }

    // Two crayon drawings taped to the wall, a little crooked: a house with a sun, and a rainbow over a
    // smiling flower.
    private static void drawCrayonDrawings(Graphics2D g) {
        AffineTransform saved = g.getTransform();
        g.rotate(-0.05, 354, 146);
        paper(g, 314, 114, 80, 62);
        drawCrayonHouse(g);
        g.setTransform(saved);
        g.rotate(0.06, 442, 140);
        paper(g, 410, 100, 66, 78);
        drawCrayonRainbow(g);
        g.setTransform(saved);
        g.setStroke(new BasicStroke(1));
    }

    private static void paper(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 30));
        g.fillRect(x + 2, y + 3, w, h);
        g.setColor(new Color(252, 250, 244));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(230, 220, 160, 200));
        g.fillRect(x + w / 2 - 10, y - 4, 20, 9);
    }

    // In crayon: a lopsided house with a scribbled roof, a big door and a window, a smiling sun with rays,
    // and zigzag grass.
    private static void drawCrayonHouse(Graphics2D g) {
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(230, 70, 70));
        g.drawPolyline(new int[] {326, 327, 357, 356, 326}, new int[] {144, 168, 167, 143, 144}, 5);
        g.setColor(new Color(70, 110, 220));
        g.drawPolyline(new int[] {322, 342, 361, 322}, new int[] {145, 126, 144, 145}, 4);
        g.drawPolyline(new int[] {330, 336, 340, 344, 348, 353}, new int[] {142, 136, 142, 132, 142, 138}, 6);
        g.setColor(new Color(140, 90, 50));
        g.drawRect(336, 154, 9, 13);
        g.setColor(new Color(250, 190, 40));
        g.drawRect(347, 149, 7, 7);
        g.drawOval(370, 118, 14, 14);
        for (int ray = 0; ray < 8; ray++) {
            double angle = ray * Math.PI / 4;
            g.drawLine(377 + (int) (Math.cos(angle) * 10), 125 + (int) (Math.sin(angle) * 10),
                    377 + (int) (Math.cos(angle) * 14), 125 + (int) (Math.sin(angle) * 14));
        }
        g.drawArc(373, 124, 8, 5, 200, 140);
        g.setColor(new Color(70, 180, 80));
        int[] grassX = new int[19];
        int[] grassY = new int[19];
        for (int i = 0; i < grassX.length; i++) {
            grassX[i] = 318 + i * 4;
            grassY[i] = 172 - (i % 2) * 5;
        }
        g.drawPolyline(grassX, grassY, grassX.length);
    }

    // In crayon: a rainbow, a flower with a smiley face, and a little heart.
    private static void drawCrayonRainbow(Graphics2D g) {
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Color[] bands = {new Color(230, 70, 70), new Color(250, 150, 50), new Color(250, 210, 50),
            new Color(80, 180, 90), new Color(70, 120, 220)};
        for (int i = 0; i < bands.length; i++) {
            int r = 26 - i * 3;
            g.setColor(bands[i]);
            g.drawArc(443 - r, 138 - r, r * 2, r * 2, 0, 180);
        }
        g.setColor(new Color(70, 170, 80));
        g.drawLine(443, 154, 444, 174);
        g.drawOval(445, 162, 8, 4);
        g.setColor(new Color(240, 110, 170));
        for (int petal = 0; petal < 5; petal++) {
            double angle = petal * Math.PI * 2 / 5;
            g.fillOval(443 + (int) (Math.cos(angle) * 7) - 4, 150 + (int) (Math.sin(angle) * 7) - 4, 8, 8);
        }
        g.setColor(new Color(250, 210, 50));
        g.fillOval(438, 145, 10, 10);
        g.setColor(new Color(60, 50, 50));
        g.setStroke(new BasicStroke(1));
        g.fillRect(440, 148, 2, 2);
        g.fillRect(445, 148, 2, 2);
        g.drawArc(440, 149, 6, 4, 200, 140);
        g.setColor(new Color(240, 80, 110));
        heart(g, 464, 166, 9);
    }

    // A pink two-story dollhouse: a shingled roof with a chimney and a round attic window, white trim, windows
    // with shutters, curtains and flower boxes, and a front door under a little porch roof.
    // After it's searched, the tiny front door stands open.
    private static void drawDollhouse(Graphics2D g, boolean searched) {
        g.setColor(new Color(170, 80, 70));
        g.fillRect(246, 208, 14, 34);
        drawDollhouseRoof(g);
        g.setColor(new Color(244, 182, 196));
        g.fillRect(136, 264, 142, 110);
        g.setColor(new Color(232, 164, 180));
        for (int y = 272; y < 374; y += 8) {
            g.drawLine(136, y, 277, y);
        }
        g.setColor(new Color(255, 250, 244));
        g.fillRect(136, 314, 142, 5);
        g.fillRect(136, 264, 5, 110);
        g.fillRect(273, 264, 5, 110);
        dollWindow(g, 152, 276);
        dollWindow(g, 232, 276);
        dollWindow(g, 152, 326);
        dollhouseDoor(g, searched);
        g.setColor(new Color(120, 70, 80));
        g.fillRect(130, 374, 154, 6);
    }

    private static void drawDollhouseRoof(Graphics2D g) {
        g.setColor(new Color(140, 74, 92));
        g.fillPolygon(new int[] {124, 207, 290}, new int[] {264, 200, 264}, 3);
        g.setColor(new Color(176, 104, 122));
        for (int y = 216; y < 262; y += 9) {
            int half = (y - 200) * 83 / 64;
            for (int x = 207 - half + 4; x < 207 + half - 10; x += 10) {
                g.drawArc(x, y - 4, 10, 8, 180, 180);
            }
        }
        g.setColor(new Color(255, 250, 244));
        g.fillRect(120, 262, 174, 4);
        g.fillOval(198, 228, 18, 18);
        g.setColor(new Color(176, 214, 236));
        g.fillOval(201, 231, 12, 12);
        g.setColor(new Color(255, 250, 244));
        g.drawLine(207, 231, 207, 243);
        g.drawLine(201, 237, 213, 237);
    }

    // One dollhouse window: shutters, white frame, pink curtains, a cross in the glass, and a flower box.
    private static void dollWindow(Graphics2D g, int x, int y) {
        g.setColor(new Color(140, 74, 92));
        g.fillRect(x - 7, y, 6, 26);
        g.fillRect(x + 31, y, 6, 26);
        g.setColor(new Color(255, 250, 244));
        g.fillRect(x, y, 30, 26);
        g.setColor(new Color(176, 214, 236));
        g.fillRect(x + 3, y + 3, 24, 20);
        g.setColor(new Color(250, 200, 214));
        g.fillPolygon(new int[] {x + 3, x + 11, x + 3}, new int[] {y + 3, y + 3, y + 22}, 3);
        g.fillPolygon(new int[] {x + 27, x + 19, x + 27}, new int[] {y + 3, y + 3, y + 22}, 3);
        g.setColor(new Color(255, 250, 244));
        g.drawLine(x + 15, y + 3, x + 15, y + 23);
        g.drawLine(x + 3, y + 13, x + 27, y + 13);
        g.setColor(new Color(120, 80, 60));
        g.fillRect(x - 2, y + 26, 34, 5);
        g.setColor(new Color(240, 90, 120));
        for (int i = 0; i < 4; i++) {
            g.fillOval(x + 1 + i * 8, y + 23, 5, 5);
        }
    }

    private static void dollhouseDoor(Graphics2D g, boolean searched) {
        g.setColor(new Color(140, 74, 92));
        g.fillPolygon(new int[] {186, 207, 228}, new int[] {326, 314, 326}, 3);
        g.setColor(new Color(255, 250, 244));
        g.fillRect(190, 326, 34, 48);
        if (searched) {
            g.setColor(new Color(60, 40, 40));
            g.fillRect(194, 330, 26, 44);
            g.setColor(new Color(160, 110, 80));
            g.fillPolygon(new int[] {194, 182, 182, 194}, new int[] {330, 334, 378, 374}, 4);
        } else {
            g.setColor(new Color(160, 110, 80));
            g.fillRect(194, 330, 26, 44);
            g.setColor(new Color(130, 86, 60));
            g.drawRect(198, 335, 18, 14);
            g.drawRect(198, 354, 18, 14);
            g.setColor(GOLD);
            g.fillOval(214, 352, 4, 4);
        }
        g.setColor(new Color(200, 190, 180));
        g.fillRect(186, 372, 42, 4);
    }

    // A daybed (a couch-bed): a solid gray back and two gray arms, a white mattress, one fluffy white pillow
    // leaning against the left arm, and the patchwork blanket hanging over the front.
    private static void drawBed(Graphics2D g) {
        g.setColor(new Color(184, 186, 196));
        g.fillRoundRect(320, 256, 218, 74, 20, 20);
        g.setColor(new Color(206, 208, 216));
        g.drawLine(332, 262, 526, 262);
        g.setColor(new Color(140, 142, 154));
        g.drawRoundRect(320, 256, 218, 74, 20, 20);
        g.setColor(new Color(248, 246, 240));
        g.fillRect(334, 318, 190, 22);
        Color[] patches = {new Color(240, 160, 170), new Color(160, 200, 230), new Color(250, 220, 140), new Color(180, 220, 170)};
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 6; col++) {
                g.setColor(patches[(row + col) % patches.length]);
                g.fillRect(336 + col * 31, 338 + row * 18, 31, 18);
            }
        }
        g.setColor(new Color(220, 210, 200));
        g.fillRect(336, 372, 186, 5);
        bedArm(g, 312);
        bedArm(g, 522);
        // The pillow is tipped over so its top rests on the left arm.
        AffineTransform saved = g.getTransform();
        g.rotate(-0.45, 356, 308);
        pillow(g, 338, 282, 36, 52);
        g.setTransform(saved);
    }

    private static void bedArm(Graphics2D g, int x) {
        g.setColor(new Color(176, 178, 188));
        g.fillRoundRect(x, 282, 24, 98, 12, 12);
        g.setColor(new Color(140, 142, 154));
        g.drawRoundRect(x, 282, 24, 98, 12, 12);
    }

    private static void pillow(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setColor(new Color(204, 204, 212));
        g.drawRoundRect(x, y, w, h, 18, 18);
        g.drawLine(x + w / 2, y + 6, x + w / 2 + 2, y + h - 6);
    }

    // The closet: a sliding door with a mirror (and stickers) on the left; on the right, two rods of small
    // clothes and a pull-out "TOYS" box with a pair of little shoes on top.
    private static void drawCloset(Graphics2D g) {
        g.setColor(new Color(240, 236, 228));
        g.fillRect(560, 56, 114, 324);
        g.setColor(new Color(70, 60, 70));
        g.fillRect(620, 66, 46, 304);
        drawClosetClothes(g);
        drawToyBox(g);
        drawMirrorDoor(g);
        drawStickers(g);
    }

    // Two rods, each with three little outfits on hangers: dresses and T-shirts, taking turns.
    private static void drawClosetClothes(Graphics2D g) {
        Color[] colors = {new Color(240, 140, 160), new Color(250, 220, 120), new Color(140, 190, 230),
            new Color(160, 220, 180), new Color(190, 150, 230), new Color(250, 170, 110)};
        for (int rod = 0; rod < 2; rod++) {
            int rodY = 82 + rod * 92;
            g.setColor(new Color(190, 180, 170));
            g.fillRect(622, rodY, 42, 3);
            for (int i = 0; i < 3; i++) {
                int x = 627 + i * 13;
                int outfit = rod * 3 + i;
                g.setColor(new Color(210, 210, 220));
                g.drawLine(x + 5, rodY + 2, x, rodY + 8);
                g.drawLine(x + 5, rodY + 2, x + 10, rodY + 8);
                g.setColor(colors[outfit]);
                if (outfit % 2 == 0) {
                    g.fillPolygon(new int[] {x + 2, x + 8, x + 13, x - 3}, new int[] {rodY + 7, rodY + 7, rodY + 46, rodY + 46}, 4);
                } else {
                    g.fillRect(x - 2, rodY + 8, 14, 7);
                    g.fillRect(x + 1, rodY + 8, 8, 28);
                }
            }
        }
    }

    // The pull-out toy box at the bottom of the closet (it sticks out a little), with a pair of small shoes on top.
    private static void drawToyBox(Graphics2D g) {
        g.setColor(new Color(250, 186, 80));
        g.fillRoundRect(616, 318, 54, 50, 6, 6);
        g.setColor(new Color(196, 128, 40));
        g.drawRoundRect(616, 318, 54, 50, 6, 6);
        g.setColor(new Color(255, 252, 240));
        g.fillRect(627, 328, 32, 13);
        g.setColor(new Color(196, 128, 40));
        g.drawRect(627, 328, 32, 13);
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        g.setColor(new Color(90, 60, 40));
        centerText(g, "TOYS", 643, 339);
        g.setColor(new Color(150, 96, 30));
        g.fillRoundRect(633, 352, 20, 6, 6, 6);
        smallShoe(g, 622, 311);
        smallShoe(g, 643, 312);
    }

    // A little red shoe with a strap and a gold buckle.
    private static void smallShoe(Graphics2D g, int x, int y) {
        g.setColor(new Color(214, 60, 80));
        g.fillRoundRect(x, y, 19, 7, 7, 7);
        g.setColor(new Color(160, 36, 56));
        g.drawLine(x + 7, y + 1, x + 13, y + 1);
        g.setColor(new Color(250, 220, 120));
        g.fillOval(x + 12, y, 3, 3);
    }

    // The sliding door, closed over the left half of the closet, with a tall mirror on it.
    private static void drawMirrorDoor(Graphics2D g) {
        g.setColor(new Color(236, 230, 220));
        g.fillRect(566, 62, 54, 312);
        g.setColor(new Color(200, 190, 180));
        g.drawRect(566, 62, 54, 312);
        g.setPaint(new GradientPaint(572, 80, new Color(228, 236, 246), 614, 290, new Color(160, 176, 196)));
        g.fillRoundRect(572, 78, 42, 220, 20, 20);
        g.setColor(new Color(176, 156, 124));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(572, 78, 42, 220, 20, 20);
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(255, 255, 255, 170));
        g.drawLine(580, 130, 598, 100);
        g.drawLine(582, 152, 606, 114);
        g.setColor(new Color(200, 190, 180));
        g.fillRect(612, 306, 4, 26);
    }

    // Stickers on the closet: stars, hearts, a smiley and a flower, each with a white sticker edge.
    private static void drawStickers(Graphics2D g) {
        stickerStar(g, 580, 318, 7, new Color(255, 210, 60));
        stickerStar(g, 576, 364, 5, new Color(190, 150, 240));
        stickerStar(g, 642, 61, 4, new Color(140, 220, 180));
        stickerHeart(g, 602, 318, 12, new Color(250, 120, 160));
        stickerHeart(g, 604, 92, 9, new Color(230, 70, 90));
        g.setColor(Color.WHITE);
        g.fillOval(579, 336, 20, 20);
        g.setColor(new Color(255, 214, 60));
        g.fillOval(581, 338, 16, 16);
        g.setColor(new Color(80, 60, 40));
        g.fillRect(585, 343, 2, 3);
        g.fillRect(591, 343, 2, 3);
        g.drawArc(584, 344, 10, 7, 200, 140);
        g.setColor(Color.WHITE);
        g.fillOval(598, 350, 18, 18);
        fivePetalFlower(g, 607, 359, 3, new Color(250, 140, 100));
    }

    private static void stickerStar(Graphics2D g, int cx, int cy, int radius, Color color) {
        g.setColor(Color.WHITE);
        star(g, cx, cy, radius + 3);
        g.setColor(color);
        star(g, cx, cy, radius);
    }

    private static void stickerHeart(Graphics2D g, int cx, int cy, int size, Color color) {
        g.setColor(Color.WHITE);
        heart(g, cx, cy, size + 5);
        g.setColor(color);
        heart(g, cx, cy, size);
    }

    // The shape sorter on the floor: a bright teal box with a yellow lid and shape holes in 2 rows of 3.
    // Each placed shape shows in its hole, in its own color.
    private static void drawShapeSorter(Graphics2D g, ShapeBoard board) {
        g.setColor(new Color(64, 190, 196));
        g.fillRoundRect(378, 404, 108, 48, 12, 12);
        g.setColor(new Color(255, 255, 255, 110));
        for (int i = 0; i < 6; i++) {
            g.fillOval(382 + i * 18, 446, 4, 4);
        }
        g.setColor(new Color(255, 214, 70));
        g.fillRoundRect(374, 394, 116, 14, 10, 10);
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            int cx = 396 + (i % 3) * 36;
            int cy = 419 + (i / 3) * 18;
            if (board.isPlaced(ShapeBoard.SHAPES[i])) {
                g.setColor(ShapeBoardPanel.SHAPE_COLORS[i]);
            } else {
                g.setColor(new Color(30, 70, 90));
            }
            miniShape(g, ShapeBoard.SHAPES[i], cx, cy, 13);
        }
    }

    // A small shape centered at (cx, cy), about size pixels across.
    private static void miniShape(Graphics2D g, String shape, int cx, int cy, int size) {
        int half = size / 2;
        if (shape.equals("Circle")) {
            g.fillOval(cx - half, cy - half, size, size);
        } else if (shape.equals("Square")) {
            g.fillRect(cx - half + 1, cy - half + 1, size - 2, size - 2);
        } else if (shape.equals("Star")) {
            star(g, cx, cy, half + 1);
        } else if (shape.equals("Heart")) {
            heart(g, cx, cy, size);
        } else if (shape.equals("Triangle")) {
            g.fillPolygon(new int[] {cx, cx + half, cx - half}, new int[] {cy - half, cy + half, cy + half}, 3);
        } else {
            g.fillPolygon(new int[] {cx - half / 2, cx + half / 2, cx + half, cx - half},
                    new int[] {cy - half / 2, cy - half / 2, cy + half / 2, cy + half / 2}, 4);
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

    // Planks laid like wood flooring: the two colors take turns along each row, and every row starts a bit
    // further along than the one above, so the seams never line up.
    private static void plankFloor(Graphics2D g, Color light, Color dark) {
        int plank = 80;
        int height = 20;
        for (int row = 0; row * height + FLOOR < HEIGHT; row++) {
            int shift = (row * 30) % plank;
            int y = FLOOR + row * height;
            for (int col = -1; col * plank - shift < WIDTH; col++) {
                if ((row + col + 2) % 2 == 0) {
                    g.setColor(light);
                } else {
                    g.setColor(dark);
                }
                int x = col * plank + shift;
                g.fillRect(x, y, plank, height);
                g.setColor(new Color(120, 124, 134, 110));
                g.drawRect(x, y, plank, height);
            }
        }
        g.setColor(new Color(168, 172, 182));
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
