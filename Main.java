import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ExperimentManager mgr = new ExperimentManager();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\nSeed Germination Analyzer ");
            System.out.println("1. Create Experiment");
            System.out.println("2. Record Daily Observation");
            System.out.println("3. View All Experiments");
            System.out.println("4. Compare (Variety / Batch / Condition)");
            System.out.println("5. Show Ranking");
            System.out.println("6. Export CSV Reports");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            try {
                int choice = Integer.parseInt(sc.nextLine().trim());
                switch (choice) {
                    case 1 -> {
                        System.out.print("Experiment ID: ");   String id = sc.nextLine();
                        System.out.print("Seed Variety: ");    String v = sc.nextLine();
                        System.out.print("Batch: ");           String b = sc.nextLine();
                        System.out.print("Sample Size: ");     int size = Integer.parseInt(sc.nextLine());
                        System.out.print("Test Condition: ");  String c = sc.nextLine();
                        mgr.createExperiment(id, v, b, size, c);
                        System.out.println("Experiment create ho gaya!");
                    }
                    case 2 -> {
                        System.out.print("Experiment ID: ");   String id = sc.nextLine();
                        System.out.print("Day number: ");      int day = Integer.parseInt(sc.nextLine());
                        System.out.print("Naye germinated seeds: "); int n = Integer.parseInt(sc.nextLine());
                        mgr.recordObservation(id, day, n);
                        System.out.println("Observation save ho gayi!");
                    }
                    case 3 -> mgr.getAll().forEach(System.out::println);
                    case 4 -> {
                        System.out.println("-- By Variety --");
                        print(mgr.avgByVariety());
                        System.out.println("-- By Batch --");
                        print(mgr.avgByBatch());
                        System.out.println("-- By Condition --");
                        print(mgr.avgByCondition());
                    }
                    case 5 -> {
                        int r = 1;
                        for (Experiment e : mgr.getRanking())
                            System.out.println((r++) + ". " + e);
                    }
                    case 6 -> {
                        ReportGenerator.exportExperimentCsv(mgr, "experiment_summary.csv");
                        ReportGenerator.exportDailyCsv(mgr, "daily_observations.csv");
                    }
                    case 0 -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Galat choice");
                }
            } catch (NumberFormatException e) {
                System.out.println("Number sahi se daalo!");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void print(Map<String, Double> map) {
        map.forEach((k, v) -> System.out.printf("%s -> %.2f%%%n", k, v));
    }
}