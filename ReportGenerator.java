
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ReportGenerator {

    // Experiment-wise CSV with rank
    public static void exportExperimentCsv(ExperimentManager mgr, String filePath) {
        List<Experiment> ranked = mgr.getRanking();
        try (PrintWriter pw = new PrintWriter(filePath)) {
            pw.println("Rank,ExperimentID,Variety,Batch,Condition,SampleSize,TotalGerminated,GerminationPercent");
            int rank = 1;
            for (Experiment e : ranked) {
                pw.printf("%d,%s,%s,%s,%s,%d,%d,%.2f%n",
                        rank++, e.getExperimentId(), e.getVariety(), e.getBatch(),
                        e.getCondition(), e.getSampleSize(),
                        e.getTotalGerminated(), e.getGerminationPercent());
            }
            System.out.println("CSV report ban gayi: " + filePath);
        } catch (IOException e) {
            System.out.println("File likhne mein error: " + e.getMessage());
        }
    }

    // Daily observation CSV
    public static void exportDailyCsv(ExperimentManager mgr, String filePath) {
        try (PrintWriter pw = new PrintWriter(filePath)) {
            pw.println("ExperimentID,Day,NewGerminated,Date");
            mgr.getAll().forEach(e ->
                e.getObservations().forEach(o ->
                    pw.printf("%s,%d,%d,%s%n", e.getExperimentId(),
                              o.getDay(), o.getNewGerminated(), o.getDate())));
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}