import java.util.ArrayList;
import java.util.List;

public class Experiment {
    private final String experimentId;
    private final String variety;     //  Wheat-HD2967
    private final String batch;       //  B101
    private final String condition;   // "25C-HighMoisture"
    private final int sampleSize;
    private final List<Observation> observations = new ArrayList<>();

    public Experiment(String experimentId, String variety, String batch,
                      int sampleSize, String condition) {
        if (experimentId == null || experimentId.isBlank())
            throw new IllegalArgumentException("Experiment ID empty nahi ho sakti");
        if (sampleSize <= 0)
            throw new IllegalArgumentException("Sample size 0 se bada hona chahiye");
        this.experimentId = experimentId;
        this.variety = variety;
        this.batch = batch;
        this.sampleSize = sampleSize;
        this.condition = condition;
    }

    // ---------- VALIDATION (Requirement 3) ----------
    public void addObservation(int day, int newGerminated) {
        if (day <= 0)
            throw new IllegalArgumentException("Day positive hona chahiye");
        if (newGerminated < 0)
            throw new IllegalArgumentException("Count negative nahi ho sakta");

        boolean duplicate = observations.stream().anyMatch(o -> o.getDay() == day);
        if (duplicate)
            throw new IllegalArgumentException("Day " + day + " ki entry pehle se hai");

        if (getTotalGerminated() + newGerminated > sampleSize)
            throw new IllegalArgumentException("Total germinated (" +
                (getTotalGerminated() + newGerminated) +
                ") sample size " + sampleSize + " se zyada ho gaya");

        observations.add(new Observation(day, newGerminated));
    }
// calculation
    public int getTotalGerminated() {
        return observations.stream().mapToInt(Observation::getNewGerminated).sum();
    }

    public double getGerminationPercent() {
        return getTotalGerminated() * 100.0 / sampleSize;
    }

    // Getters
    public String getExperimentId() { return experimentId; }
    public String getVariety() { return variety; }
    public String getBatch() { return batch; }
    public String getCondition() { return condition; }
    public int getSampleSize() { return sampleSize; }
    public List<Observation> getObservations() { return observations; }

    @Override
    public String toString() {
        return String.format("%s | %s | Batch %s | %s | Sample=%d | Germinated=%d | %.2f%%",
                experimentId, variety, batch, condition, sampleSize,
                getTotalGerminated(), getGerminationPercent());
    }
}