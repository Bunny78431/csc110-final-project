// The player's choices that aren't part of one game: music on/off and sound effects on/off.
// Kept in data/settings.txt (one "NAME|value" per line) so they stay the same next time the app opens.
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Settings {
    public static final String PATH = "data/settings.txt";

    private boolean musicOn;
    private boolean soundOn;

    // Everything on until the player says otherwise.
    public Settings() {
        musicOn = true;
        soundOn = true;
    }

    public boolean isMusicOn() {
        return musicOn;
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    public void setMusicOn(boolean on) {
        musicOn = on;
    }

    public void setSoundOn(boolean on) {
        soundOn = on;
    }

    public ArrayList<String> toLines() {
        ArrayList<String> lines = new ArrayList<String>();
        lines.add("MUSIC|" + musicOn);
        lines.add("SOUND|" + soundOn);
        return lines;
    }

    // Unknown or broken lines are skipped, so a damaged file just means the defaults.
    public void applyLines(List<String> lines) {
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length < 2) {
                continue;
            }
            if (parts[0].equals("MUSIC")) {
                musicOn = parts[1].equals("true");
            } else if (parts[0].equals("SOUND")) {
                soundOn = parts[1].equals("true");
            }
        }
    }

    public static Settings load() {
        Settings settings = new Settings();
        File file = new File(PATH);
        if (file.exists()) {
            try {
                settings.applyLines(Files.readAllLines(file.toPath()));
            } catch (IOException e) {
                System.out.println("Couldn't read the settings, so the defaults are used.");
            }
        }
        return settings;
    }

    public void save() {
        File file = new File(PATH);
        try {
            file.getParentFile().mkdirs();
            Files.write(file.toPath(), toLines());
        } catch (IOException e) {
            System.out.println("Couldn't save the settings: " + e.getMessage());
        }
    }
}
