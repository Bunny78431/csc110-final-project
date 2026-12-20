// Plays the game's sound effects and its looping music-box tune. Every sound is built from math
// (sine waves with a fading volume), so there are no audio files. If the computer has no sound device,
// it quietly does nothing. House.soundFor(message) picks which effect a reply plays.
import java.util.HashMap;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

public class SoundPlayer {
    public static final String HOUSE_TUNE = "house";
    public static final String LULLABY = "lullaby";

    private static final float RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);

    // The house tune: a slow waltz in A minor. One String per bar (3 beats), "note:beats".
    private static final String[] HOUSE_MELODY = {
        "E5:1 A5:1 C6:1", "B5:2 A5:1", "F5:1 A5:1 C6:1", "D6:2 C6:1",
        "C6:1 G5:1 E5:1", "G5:2 E5:1", "D5:1 G5:1 B5:1", "G#5:3",
        "E5:1 A5:1 C6:1", "E6:2 D6:1", "D6:1 F5:1 A5:1", "A5:2 F5:1",
        "A5:1 C6:1 B5:1", "G#5:2 B5:1", "A5:1 E5:1 C5:1", "A5:3" };
    // Each bar's chord: the low bass note, then two soft notes for beats 2 and 3.
    private static final String[] HOUSE_CHORDS = {
        "A2 C4 E4", "A2 C4 E4", "F2 A3 C4", "F2 A3 C4", "C3 E4 G4", "C3 E4 G4", "G2 B3 D4", "E2 G#3 B3",
        "A2 C4 E4", "A2 C4 E4", "D3 F4 A4", "D3 F4 A4", "F2 A3 C4", "E2 G#3 B3", "A2 C4 E4", "A2 C4 E4" };
    // The lullaby from the cassette tape in the safe: the same kind of waltz, in C major and slower.
    private static final String[] LULLABY_MELODY = {
        "G5:2 E5:1", "G5:2 E5:1", "A5:1 G5:1 F5:1", "E5:3",
        "D5:1 F5:1 A5:1", "G5:2 F5:1", "E5:1 D5:1 C5:1", "D5:3",
        "G5:2 E5:1", "A5:2 C6:1", "C6:1 A5:1 F5:1", "G5:3",
        "A5:1 G5:1 F5:1", "E5:1 D5:1 B4:1", "C5:2 E5:1", "C5:3" };
    private static final String[] LULLABY_CHORDS = {
        "C3 E4 G4", "C3 E4 G4", "F2 A3 C4", "C3 E4 G4", "D3 F4 A4", "G2 B3 D4", "C3 E4 G4", "G2 B3 D4",
        "C3 E4 G4", "A2 C4 E4", "F2 A3 C4", "C3 E4 G4", "F2 A3 C4", "G2 B3 D4", "C3 E4 G4", "C3 E4 G4" };

    private Settings settings;
    private boolean available;
    private HashMap<String, byte[]> effects;
    private Clip music;
    private String playingTune;
    private String wantedTune;
    private Random random;
    // One background worker builds and starts sounds, so the window never freezes while a sound is made.
    private ExecutorService worker;

    public SoundPlayer(Settings settings) {
        this.settings = settings;
        available = true;
        effects = new HashMap<String, byte[]>();
        playingTune = "";
        wantedTune = HOUSE_TUNE;
        random = new Random(7);
        worker = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "sound");
            thread.setDaemon(true);
            return thread;
        });
        worker.submit(this::updateMusic);
    }

    // ---------- What the rest of the game calls ----------

    public void play(String sound) {
        if (settings.isSoundOn() && available && !sound.equals("")) {
            worker.submit(() -> playNow(sound));
        }
    }

    // HOUSE_TUNE normally; LULLABY once you carry the cassette tape.
    public void setTune(String tune) {
        if (!tune.equals(wantedTune)) {
            wantedTune = tune;
            worker.submit(this::updateMusic);
        }
    }

    public void setMusicOn(boolean on) {
        settings.setMusicOn(on);
        settings.save();
        worker.submit(this::updateMusic);
    }

    public void setSoundOn(boolean on) {
        settings.setSoundOn(on);
        settings.save();
    }

    public boolean isMusicOn() {
        return settings.isMusicOn();
    }

    public boolean isSoundOn() {
        return settings.isSoundOn();
    }

    // ---------- Playing (on the worker thread) ----------

    private void playNow(String sound) {
        byte[] data = effects.get(sound);
        if (data == null) {
            data = toBytes(buildEffect(sound), 0.8);
            effects.put(sound, data);
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            // When the sound finishes, give its speaker line back to the computer.
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            available = false;
            System.out.println("No sound device, so the game stays quiet.");
        }
    }

    // Starts, stops or swaps the music to match the settings and the wanted tune.
    private void updateMusic() {
        boolean shouldPlay = settings.isMusicOn() && available;
        if (!shouldPlay || !wantedTune.equals(playingTune)) {
            stopMusic();
        }
        if (!shouldPlay || music != null) {
            return;
        }
        try {
            byte[] data = toBytes(buildTune(wantedTune), 0.55);
            music = AudioSystem.getClip();
            music.open(FORMAT, data, 0, data.length);
            music.loop(Clip.LOOP_CONTINUOUSLY);
            playingTune = wantedTune;
        } catch (Exception e) {
            available = false;
            music = null;
        }
    }

    private void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
        playingTune = "";
    }

    // ---------- Building sounds ----------

    private float[] buildEffect(String sound) {
        if (sound.equals(House.SOUND_PICKUP)) {
            return notes(0.6, "E6 0 0.35 0.35", "B6 0.07 0.4 0.3");
        } else if (sound.equals(House.SOUND_SUCCESS)) {
            return notes(1.0, "C5 0 0.6 0.3", "E5 0.07 0.6 0.3", "G5 0.14 0.6 0.3", "C6 0.21 0.8 0.3");
        } else if (sound.equals(House.SOUND_DISCOVER)) {
            return discover();
        } else if (sound.equals(House.SOUND_UNLOCK)) {
            float[] buffer = notes(1.0, "G5 0.2 0.6 0.3", "D6 0.28 0.7 0.25");
            click(buffer, 0, 0.5);
            click(buffer, 0.12, 0.6);
            return buffer;
        } else if (sound.equals(House.SOUND_MISTAKE)) {
            return softNotes(0.55, "A3 0 0.16 0.4", "F3 0.17 0.3 0.4");
        } else if (sound.equals(House.SOUND_DEATH)) {
            return softNotes(2.4, "E4 0 0.5 0.3", "C4 0.45 0.5 0.3", "A3 0.9 1.4 0.35", "A2 0.9 1.4 0.2");
        } else if (sound.equals(House.SOUND_SHOT)) {
            return shotgunPump();
        } else if (sound.equals(House.SOUND_DOOR_LOCK)) {
            return deadbolt();
        } else if (sound.equals(House.SOUND_LIGHT)) {
            float[] buffer = softNotes(1.2, "A4 0.08 1.0 0.12", "E5 0.12 1.0 0.08");
            click(buffer, 0, 0.7);
            return buffer;
        } else if (sound.equals(House.SOUND_HINT)) {
            return notes(1.0, "A5 0 0.7 0.25", "E6 0.1 0.8 0.22");
        } else if (sound.equals(House.SOUND_EERIE)) {
            return softNotes(2.2, "A3 0 2.0 0.18", "A#3 0 2.0 0.16", "E5 0.4 1.6 0.05");
        } else if (sound.equals(House.SOUND_ESCAPE)) {
            return notes(3.0, "C5 0 1.5 0.25", "E5 0.12 1.5 0.25", "G5 0.24 1.5 0.25", "C6 0.36 2.2 0.3",
                    "E6 0.6 2.2 0.2", "G4 0.6 2.2 0.15", "C4 0.6 2.2 0.15");
        }
        return notes(0.12, "G6 0 0.08 0.22");    // SOUND_TICK
    }

    // A sparkle: a quick climb up a C major chord over a soft, low hum.
    private float[] discover() {
        float[] buffer = notes(2.0, "C5 0 1.2 0.25", "E5 0.09 1.2 0.25", "G5 0.18 1.2 0.25",
                "C6 0.27 1.2 0.25", "E6 0.36 1.4 0.22", "G6 0.45 1.4 0.2");
        addSoft(buffer, freq("C4"), 0, 1.6, 0.12);
        addSoft(buffer, freq("G4"), 0, 1.6, 0.08);
        return buffer;
    }

    // "Chk-chk": a shotgun pump sliding back, then forward. Then the sad death notes play after a pause.
    private float[] shotgunPump() {
        double deathStart = 0.85;
        float[] buffer = new float[(int) ((deathStart + 2.4) * RATE)];
        clack(buffer, 0, 0.9);
        clack(buffer, 0.2, 1.0);
        addSoft(buffer, freq("E4"), deathStart, 0.5, 0.3);
        addSoft(buffer, freq("C4"), deathStart + 0.45, 0.5, 0.3);
        addSoft(buffer, freq("A3"), deathStart + 0.9, 1.4, 0.35);
        addSoft(buffer, freq("A2"), deathStart + 0.9, 1.4, 0.2);
        return buffer;
    }

    // The front door locking behind you: one crisp metal "Click!" (no scrape), then a faint, uneasy note.
    private float[] deadbolt() {
        float[] buffer = new float[(int) (1.4 * RATE)];
        metalTick(buffer, 0, 2600, 0.9);
        metalTick(buffer, 0.035, 1700, 0.5);
        click(buffer, 0, 0.6);
        addSoft(buffer, freq("D3"), 0.15, 1.1, 0.08);
        addSoft(buffer, freq("D#3"), 0.15, 1.1, 0.05);
        return buffer;
    }

    // A tiny, bright metal "tick": a high tone that dies away in a few milliseconds.
    private void metalTick(float[] buffer, double start, double hz, double volume) {
        int first = (int) (start * RATE);
        int count = (int) (0.03 * RATE);
        for (int i = 0; i < count; i++) {
            double t = i / RATE;
            double wave = Math.sin(2 * Math.PI * hz * t) + 0.4 * Math.sin(2 * Math.PI * hz * 2.7 * t);
            addSample(buffer, first + i, wave * Math.exp(-t * 160) * volume, false);
        }
    }

    // One metal "chk": a low thump under a scrape of noise and a sharp click.
    private void clack(float[] buffer, double start, double volume) {
        int first = (int) (start * RATE);
        int count = (int) (0.07 * RATE);
        double smooth = 0;
        for (int i = 0; i < count; i++) {
            double t = i / RATE;
            smooth = smooth * 0.3 + (random.nextDouble() * 2 - 1) * 0.7;
            double scrape = smooth * Math.exp(-t * 60);
            double thump = Math.sin(2 * Math.PI * 130 * t) * Math.exp(-t * 45);
            addSample(buffer, first + i, (scrape * 0.8 + thump * 0.6) * volume, false);
        }
        click(buffer, start + 0.045, volume);
    }

    // Renders a whole tune once, as one loop. Notes that ring past the end wrap around to the start.
    private float[] buildTune(String tune) {
        String[] melody = HOUSE_MELODY;
        String[] chords = HOUSE_CHORDS;
        double beat = 0.46;
        if (tune.equals(LULLABY)) {
            melody = LULLABY_MELODY;
            chords = LULLABY_CHORDS;
            beat = 0.58;
        }
        float[] buffer = new float[(int) (melody.length * 3 * beat * RATE)];
        for (int bar = 0; bar < melody.length; bar++) {
            double barStart = bar * 3 * beat;
            addBar(buffer, melody[bar], barStart, beat);
            String[] chord = chords[bar].split(" ");
            addBell(buffer, freq(chord[0]), barStart, beat * 3.2, 0.16, true);
            for (int b = 1; b <= 2; b++) {
                addBell(buffer, freq(chord[1]), barStart + b * beat, beat * 1.2, 0.06, true);
                addBell(buffer, freq(chord[2]), barStart + b * beat, beat * 1.2, 0.06, true);
            }
        }
        return buffer;
    }

    // One bar of melody, e.g. "B5:2 A5:1" = B5 for two beats, then A5 for one.
    private void addBar(float[] buffer, String bar, double barStart, double beat) {
        double time = barStart;
        for (String token : bar.split(" ")) {
            String[] parts = token.split(":");
            int beats = Integer.parseInt(parts[1]);
            addBell(buffer, freq(parts[0]), time, Math.max(1.2, beats * beat * 1.8), 0.2, true);
            time += beats * beat;
        }
    }

    // A buffer of bell notes. Each note is "name start length volume", e.g. "C5 0.1 0.6 0.3".
    private float[] notes(double seconds, String... list) {
        float[] buffer = new float[(int) (seconds * RATE)];
        for (String note : list) {
            String[] p = note.split(" ");
            addBell(buffer, freq(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]), false);
        }
        return buffer;
    }

    // Like notes(), but with soft, rounded tones instead of bells.
    private float[] softNotes(double seconds, String... list) {
        float[] buffer = new float[(int) (seconds * RATE)];
        for (String note : list) {
            String[] p = note.split(" ");
            addSoft(buffer, freq(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]));
        }
        return buffer;
    }

    // A music-box tine: a sine wave plus quieter overtones, a tiny attack, then a fading ring.
    private void addBell(float[] buffer, double hz, double start, double length, double volume, boolean wrap) {
        int first = (int) (start * RATE);
        int count = (int) (length * RATE);
        for (int i = 0; i < count; i++) {
            double t = i / RATE;
            double envelope = Math.min(1, t / 0.004) * Math.exp(-t * 4.0 / length) * fadeOut(i, count);
            double wave = Math.sin(2 * Math.PI * hz * t)
                    + 0.35 * Math.sin(2 * Math.PI * hz * 2 * t) * Math.exp(-t * 6)
                    + 0.12 * Math.sin(2 * Math.PI * hz * 3 * t) * Math.exp(-t * 9);
            addSample(buffer, first + i, wave * envelope * volume, wrap);
        }
    }

    // A soft tone: fades in and out smoothly, with a little warmth from its second overtone.
    private void addSoft(float[] buffer, double hz, double start, double length, double volume) {
        int first = (int) (start * RATE);
        int count = (int) (length * RATE);
        for (int i = 0; i < count; i++) {
            double t = i / RATE;
            double envelope = Math.min(1, t / 0.03) * fadeOut(i, count) * (1 - 0.5 * t / length);
            double wave = Math.sin(2 * Math.PI * hz * t) + 0.25 * Math.sin(2 * Math.PI * hz * 2 * t);
            addSample(buffer, first + i, wave * envelope * volume, false);
        }
    }

    // A short burst of noise, like a key or switch clicking.
    private void click(float[] buffer, double start, double volume) {
        int first = (int) (start * RATE);
        int count = (int) (0.02 * RATE);
        double smooth = 0;
        for (int i = 0; i < count; i++) {
            smooth = smooth * 0.5 + (random.nextDouble() * 2 - 1) * 0.5;
            addSample(buffer, first + i, smooth * volume * (1 - i / (double) count), false);
        }
    }

    // The last 15 ms of a note fade to zero, so it never ends with a pop.
    private double fadeOut(int i, int count) {
        int fade = (int) (0.015 * RATE);
        if (i > count - fade) {
            return (count - i) / (double) fade;
        }
        return 1;
    }

    private void addSample(float[] buffer, int index, double value, boolean wrap) {
        if (wrap) {
            index = index % buffer.length;
        }
        if (index >= 0 && index < buffer.length) {
            buffer[index] += (float) value;
        }
    }

    // A note name like "A4", "C#5" or "G#3" to its frequency in Hz (A4 = 440 Hz, 12 notes per octave).
    private static double freq(String name) {
        String letters = "C D EF G A B";
        int semitone = letters.indexOf(name.charAt(0));
        int octaveAt = 1;
        if (name.charAt(1) == '#') {
            semitone++;
            octaveAt = 2;
        }
        int octave = Integer.parseInt(name.substring(octaveAt));
        int fromA4 = semitone - 9 + (octave - 4) * 12;
        return 440 * Math.pow(2, fromA4 / 12.0);
    }

    // Turns the wave (-1 to 1) into 16-bit sound bytes. tanh gently squashes anything too loud.
    private static byte[] toBytes(float[] buffer, double gain) {
        byte[] bytes = new byte[buffer.length * 2];
        for (int i = 0; i < buffer.length; i++) {
            int sample = (int) (Math.tanh(buffer[i] * gain) * 32000);
            bytes[i * 2] = (byte) sample;
            bytes[i * 2 + 1] = (byte) (sample >> 8);
        }
        return bytes;
    }
}
