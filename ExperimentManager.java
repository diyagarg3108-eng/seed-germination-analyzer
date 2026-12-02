
import java.util.*;
import java.util.stream.Collectors;

public class ExperimentManager {
    // Key = experimentId, Value = Experiment 
    private final Map<String, Experiment> experiments = new HashMap<>();

   
    public void createExperiment(String id, String variety, String batch,
                                 int sampleSize, String condition) {
        if (experiments.containsKey(id))
            throw new IllegalArgumentException("Experiment ID " + id + " pehle se exist karti hai");
        experiments.put(id, new Experiment(id, variety, batch, sampleSize, condition));
    }

    public Experiment getExperiment(String id) {
        Experiment e = experiments.get(id);
        if (e == null) throw new IllegalArgumentException("Experiment " + id + " nahi mila");
        return e;
    }

  
    public void recordObservation(String id, int day, int newGerminated) {
        getExperiment(id).addObservation(day, newGerminated);
    }

    public Collection<Experiment> getAll() { return experiments.values(); }

   
    public List<Experiment> getRanking() {
        return experiments.values().stream()
                .sorted(Comparator.comparingDouble(Experiment::getGerminationPercent).reversed()
                        .thenComparing(Experiment::getExperimentId))
                .collect(Collectors.toList());
    }

    // Variety wise average germination %
    public Map<String, Double> avgByVariety() {
        return experiments.values().stream()
                .collect(Collectors.groupingBy(Experiment::getVariety,
                        Collectors.averagingDouble(Experiment::getGerminationPercent)));
    }

    public Map<String, Double> avgByBatch() {
        return experiments.values().stream()
                .collect(Collectors.groupingBy(Experiment::getBatch,
                        Collectors.averagingDouble(Experiment::getGerminationPercent)));
    }

    public Map<String, Double> avgByCondition() {
        return experiments.values().stream()
                .collect(Collectors.groupingBy(Experiment::getCondition,
                        Collectors.averagingDouble(Experiment::getGerminationPercent)));
    }
}