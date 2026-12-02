import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class WebServer {
    private static final ExperimentManager mgr = new ExperimentManager();

    public static void main(String[] args) throws IOException {
        DataStore.load(mgr);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", WebServer::home);
        server.createContext("/create", WebServer::create);
        server.createContext("/observe", WebServer::observe);
        server.createContext("/download", WebServer::download);
        server.start();
        System.out.println("Server chalu hai: http://localhost:8080");
        System.out.println("Band karne ke liye Ctrl+C dabao");
    }

    // home
    private static void home(HttpExchange ex) throws IOException {
        Map<String, String> q = parse(ex.getRequestURI().getRawQuery());
        StringBuilder sb = new StringBuilder();

        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
          .append("<title>Seed Germination Analyzer</title><style>")
          .append("body{font-family:Arial,sans-serif;max-width:1000px;margin:20px auto;padding:0 15px;background:#f3f8f1;color:#222}")
          .append("h1{color:#2e7d32}h2{color:#33691e;margin-top:30px}")
          .append(".card{background:#fff;padding:15px;border-radius:8px;margin-bottom:15px;box-shadow:0 1px 4px #0002}")
          .append("input,select{padding:7px;margin:4px 4px 4px 0}")
          .append("button,.btn{background:#2e7d32;color:#fff;border:0;padding:8px 14px;border-radius:5px;cursor:pointer;text-decoration:none;font-size:14px}")
          .append("table{border-collapse:collapse;width:100%}th,td{border:1px solid #ccc;padding:7px;text-align:left}")
          .append("th{background:#c8e6c9}.ok{background:#c8e6c9;padding:10px;border-radius:5px}")
          .append(".err{background:#ffcdd2;padding:10px;border-radius:5px}")
          .append(".bar{background:#ddd;border-radius:4px;width:120px;height:12px}")
          .append(".fill{background:#43a047;height:12px;border-radius:4px}")
          .append("</style></head><body>");

        sb.append("<h1>Seed Germination Experiment Analyzer</h1>");
        if (q.containsKey("msg")) sb.append("<p class='ok'>").append(h(q.get("msg"))).append("</p>");
        if (q.containsKey("err")) sb.append("<p class='err'>").append(h(q.get("err"))).append("</p>");

        // create experiment
        sb.append("<div class='card'><h2>1. Naya Experiment Banao</h2>")
          .append("<form method='post' action='/create'>")
          .append("<input name='id' placeholder='Experiment ID (E1)' required>")
          .append("<input name='variety' placeholder='Seed Variety (Wheat)' required>")
          .append("<input name='batch' placeholder='Batch (B1)' required>")
          .append("<input name='size' type='number' min='1' placeholder='Sample Size' required>")
          .append("<input name='condition' placeholder='Condition (25C)' required>")
          .append("<button>Create</button></form></div>");

        // daily observation
        List<Experiment> all = mgr.getAll().stream()
                .sorted(Comparator.comparing(Experiment::getExperimentId))
                .collect(Collectors.toList());

        sb.append("<div class='card'><h2>2. Daily Observation Daalo</h2>")
          .append("<form method='post' action='/observe'><select name='id'>");
        for (Experiment e : all)
            sb.append("<option>").append(h(e.getExperimentId())).append("</option>");
        sb.append("</select>")
          .append("<input name='day' type='number' min='1' placeholder='Day number' required>")
          .append("<input name='count' type='number' min='0' placeholder='Naye germinated seeds' required>")
          .append("<button>Save</button></form></div>");

        // All experiments table
        sb.append("<div class='card'><h2>3. Saare Experiments</h2>");
        if (all.isEmpty()) {
            sb.append("<p>Abhi koi experiment nahi hai.</p>");
        } else {
            sb.append("<table><tr><th>ID</th><th>Variety</th><th>Batch</th><th>Condition</th>")
              .append("<th>Sample</th><th>Germinated</th><th>Germination %</th><th>Days</th></tr>");
            for (Experiment e : all) {
                sb.append("<tr><td>").append(h(e.getExperimentId()))
                  .append("</td><td>").append(h(e.getVariety()))
                  .append("</td><td>").append(h(e.getBatch()))
                  .append("</td><td>").append(h(e.getCondition()))
                  .append("</td><td>").append(e.getSampleSize())
                  .append("</td><td>").append(e.getTotalGerminated())
                  .append("</td><td>").append(String.format("%.2f%%", e.getGerminationPercent()))
                  .append("<div class='bar'><div class='fill' style='width:")
                  .append((int) e.getGerminationPercent()).append("%'></div></div>")
                  .append("</td><td>").append(e.getObservations().size()).append("</td></tr>");
            }
            sb.append("</table>");
        }
        sb.append("</div>");

        // Ranking
        sb.append("<div class='card'><h2>4. Germination Ranking</h2>");
        List<Experiment> ranked = mgr.getRanking();
        if (ranked.isEmpty()) {
            sb.append("<p>Data nahi hai.</p>");
        } else {
            sb.append("<table><tr><th>Rank</th><th>ID</th><th>Variety</th><th>Germination %</th></tr>");
            int r = 1;
            for (Experiment e : ranked) {
                sb.append("<tr><td>").append(r++).append("</td><td>").append(h(e.getExperimentId()))
                  .append("</td><td>").append(h(e.getVariety())).append("</td><td>")
                  .append(String.format("%.2f%%", e.getGerminationPercent())).append("</td></tr>");
            }
            sb.append("</table>");
        }
        sb.append("</div>");

        // Comparison
        sb.append("<div class='card'><h2>5. Comparison (Average Germination %)</h2>");
        sb.append(mapTable("Variety wise", mgr.avgByVariety()));
        sb.append(mapTable("Batch wise", mgr.avgByBatch()));
        sb.append(mapTable("Condition wise", mgr.avgByCondition()));
        sb.append("</div>");

        // CSV
        sb.append("<div class='card'><h2>6. CSV Report</h2>")
          .append("<a class='btn' href='/download'>Download CSV</a></div>");

        sb.append("</body></html>");
        send(ex, 200, sb.toString(), "text/html; charset=UTF-8");
    }

    // ---------- CREATE EXPERIMENT (POST) ----------
    private static void create(HttpExchange ex) throws IOException {
        Map<String, String> f = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        try {
            int size = Integer.parseInt(f.getOrDefault("size", "").trim());
            mgr.createExperiment(f.getOrDefault("id", "").trim(),
                    f.getOrDefault("variety", "").trim(),
                    f.getOrDefault("batch", "").trim(),
                    size,
                    f.getOrDefault("condition", "").trim());
                    DataStore.save(mgr);
            redirect(ex, "msg", "Experiment create ho gaya!");
        } catch (NumberFormatException e) {
            redirect(ex, "err", "Sample size sahi number hona chahiye");
        } catch (IllegalArgumentException e) {
            redirect(ex, "err", e.getMessage());
        }
    }

    // record observation
    private static void observe(HttpExchange ex) throws IOException {
        Map<String, String> f = parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        try {
            int day = Integer.parseInt(f.getOrDefault("day", "").trim());
            int count = Integer.parseInt(f.getOrDefault("count", "").trim());
            mgr.recordObservation(f.getOrDefault("id", ""), day, count);
            DataStore.save(mgr);
            redirect(ex, "msg", "Observation save ho gayi!");
        } catch (NumberFormatException e) {
            redirect(ex, "err", "Day aur count sahi number hone chahiye");
        } catch (IllegalArgumentException e) {
            redirect(ex, "err", e.getMessage());
        }
    }

    // csv downloda
    private static void download(HttpExchange ex) throws IOException {
        ReportGenerator.exportExperimentCsv(mgr, "experiment_summary.csv");
        byte[] data = Files.readAllBytes(Paths.get("experiment_summary.csv"));
        ex.getResponseHeaders().set("Content-Type", "text/csv");
        ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=experiment_summary.csv");
        ex.sendResponseHeaders(200, data.length);
        ex.getResponseBody().write(data);
        ex.close();
    }

    // helpers
    private static String mapTable(String title, Map<String, Double> map) {
        StringBuilder sb = new StringBuilder("<h3>" + title + "</h3>");
        if (map.isEmpty()) return sb.append("<p>Data nahi hai.</p>").toString();
        sb.append("<table><tr><th>Name</th><th>Average %</th></tr>");
        map.entrySet().stream()
           .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
           .forEach(en -> sb.append("<tr><td>").append(h(en.getKey())).append("</td><td>")
                            .append(String.format("%.2f%%", en.getValue())).append("</td></tr>"));
        return sb.append("</table>").toString();
    }

    private static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) return m;
        for (String pair : s.split("&")) {
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            m.put(k, v);
        }
        return m;
    }

    private static void redirect(HttpExchange ex, String key, String text) throws IOException {
        String url = "/?" + key + "=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Location", url);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }

    private static void send(HttpExchange ex, int code, String body, String type) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

   
    private static String h(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}