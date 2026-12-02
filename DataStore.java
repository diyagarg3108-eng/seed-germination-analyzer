import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DataStore {
    private static final String FILE = "experiments_data.txt";

    // Saara data file mein likho
    public static void save(ExperimentManager mgr) {
        try (PrintWriter pw = new PrintWriter(FILE, StandardCharsets.UTF_8)) {
            for (Experiment e : mgr.getAll()) {
                pw.println("E\t" + clean(e.getExperimentId()) + "\t" + clean(e.getVariety()) + "\t"
                        + clean(e.getBatch()) + "\t" + e.getSampleSize() + "\t" + clean(e.getCondition()));
                for (Observation o : e.getObservations()) {
                    pw.println("O\t" + clean(e.getExperimentId()) + "\t" + o.getDay() + "\t" + o.getNewGerminated());
                }
            }
        } catch (IOException ex) {
            System.out.println("Save error: " + ex.getMessage());
        }
    }

    // Start par file se data wapas lao
    public static void load(ExperimentManager mgr) {
        Path p = Paths.get(FILE);
        if (!Files.exists(p)) return;
        try {
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                String[] t = line.split("\t");
                if (t[0].equals("E") && t.length == 6) {
                    mgr.createExperiment(t[1], t[2], t[3], Integer.parseInt(t[4]), t[5]);
                } else if (t[0].equals("O") && t.length == 4) {
                    mgr.recordObservation(t[1], Integer.parseInt(t[2]), Integer.parseInt(t[3]));
                }
            }
            System.out.println("Purana data load ho gaya: " + mgr.getAll().size() + " experiments");
        } catch (IOException | RuntimeException ex) {
            System.out.println("Load error: " + ex.getMessage());
        }
    }

    private static String clean(String s) {
        return s.replace("\t", " ").replace("\n", " ");
    }
}