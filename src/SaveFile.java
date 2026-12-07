// Reads and writes save files in data/. It only moves lines of text to and from the disk:
// House.toSaveLines() and House.applySaveLines() decide what the lines say.
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;

public class SaveFile {
    public static final String SAVE_PATH = "data/save.txt";
    public static final String SAMPLE_PATH = "data/sample-save.txt";

    // Writes the whole game, one line per fact. If it fails, the game keeps going unsaved.
    public static void save(House house, String path) {
        File file = new File(path);
        // BEYOND CSC110: try/catch runs the code in "try"; if the disk refuses, "catch" runs instead of crashing.
        try {
            // BEYOND CSC110: mkdirs makes the data folder if it doesn't exist yet.
            file.getParentFile().mkdirs();
            // BEYOND CSC110: Files.write writes each String in the list as one line of the file.
            Files.write(file.toPath(), house.toSaveLines());
        } catch (IOException e) {
            System.out.println("Couldn't save the game: " + e.getMessage());
        }
    }

    // Reads a save into a new House. Returns null if the file is missing or damaged.
    public static House load(String path) {
        if (!exists(path)) {
            return null;
        }
        try {
            // BEYOND CSC110: Files.readAllLines reads the whole file, one String per line.
            ArrayList<String> lines = new ArrayList<String>(Files.readAllLines(new File(path).toPath()));
            House house = new House();
            house.applySaveLines(lines);
            return house;
        } catch (IOException e) {
            return null;
        } catch (RuntimeException e) {
            // BEYOND CSC110: a damaged line (like a missing number) throws a RuntimeException; treat it as no save.
            return null;
        }
    }

    // The start screen shows Continue only if a save exists.
    public static boolean exists(String path) {
        return new File(path).exists();
    }
}
