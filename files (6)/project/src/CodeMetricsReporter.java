import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Entry point: Code Metrics Reporter
 *
 * Commands:
 *   java CodeMetricsReporter ScanDir <directory> [configFile]
 *   java CodeMetricsReporter Summarize <directory> [configFile]
 *   java CodeMetricsReporter Export <directory> [configFile]
 *
 * Outputs:
 *   - metrics.csv
 *   - hotspots.txt
 */
public class CodeMetricsReporter {

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            return;
        }

        String command = args[0];
        String dirPath = args[1];
        String configPath = args.length >= 3 ? args[2] : null;

        MetricsConfig config;
        try {
            config = MetricsConfig.load(configPath);
        } catch (IOException e) {
            System.err.println("Failed to load config: " + e.getMessage());
            return;
        }

        File root = new File(dirPath);
        if (!root.isDirectory()) {
            System.err.println("Not a directory: " + dirPath);
            return;
        }

        MetricCalculator lineCounter = new LineCounter();
        MetricCalculator cyclomaticCalculator = new CyclomaticCalculator();
        List<MetricCalculator> calculators = Arrays.asList(lineCounter, cyclomaticCalculator);

        CodeScanner scanner = new CodeScanner(calculators);

        try {
            Map<File, Metrics> metricsMap = scanner.scanDirectory(root);

            if ("ScanDir".equalsIgnoreCase(command)) {
                handleScanDir(metricsMap);
            } else if ("Summarize".equalsIgnoreCase(command)) {
                handleSummarize(metricsMap);
            } else if ("Export".equalsIgnoreCase(command)) {
                handleExport(metricsMap, config);
            } else {
                System.err.println("Unknown command: " + command);
                printUsage();
            }

        } catch (PermissionDeniedException e) {
            System.err.println("Permission denied while scanning: " + e.getMessage());
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java CodeMetricsReporter ScanDir <directory> [configFile]");
        System.out.println("  java CodeMetricsReporter Summarize <directory> [configFile]");
        System.out.println("  java CodeMetricsReporter Export <directory> [configFile]");
    }

    private static void handleScanDir(Map<File, Metrics> map) {
        System.out.println("=== Metrics per file ===");
        for (Map.Entry<File, Metrics> entry : map.entrySet()) {
            File file = entry.getKey();
            Metrics m = entry.getValue();
            System.out.printf(
                    "%s -> LOC=%d, Comments=%d, Func=%d, CC=%d, Comment%%=%.2f, CC/100LOC=%.2f%n",
                    file.getPath(), m.getLoc(), m.getCommentLines(),
                    m.getFunctionCount(), m.getCyclomaticComplexity(),
                    m.getCommentPercent(), m.getComplexityPer100Loc()
            );
        }
    }

    private static void handleSummarize(Map<File, Metrics> map) {
        ModuleMetricNode rootModule = new ModuleMetricNode("root");
        for (Map.Entry<File, Metrics> e : map.entrySet()) {
            rootModule.addChild(new FileMetricNode(e.getKey().getName(), e.getValue()));
        }

        Metrics total = rootModule.getMetrics();
        System.out.println("=== Summary (All Files) ===");
        System.out.println("Total LOC: " + total.getLoc());
        System.out.println("Total Comment Lines: " + total.getCommentLines());
        System.out.println("Total Functions: " + total.getFunctionCount());
        System.out.println("Total Cyclomatic Complexity: " + total.getCyclomaticComplexity());
        System.out.printf("Overall Comment %%: %.2f%n", total.getCommentPercent());
        System.out.printf("Overall CC per 100 LOC: %.2f%n", total.getComplexityPer100Loc());
    }

    private static void handleExport(Map<File, Metrics> map, MetricsConfig config) {
        File metricsCsv = new File("metrics.csv");
        File hotspotsTxt = new File("hotspots.txt");

        try (FileWriter csvWriter = new FileWriter(metricsCsv)) {
            csvWriter.write("File,LOC,Comments,Functions,Complexity,Comment%,ComplexityPer100LOC\n");
            for (Map.Entry<File, Metrics> e : map.entrySet()) {
                File f = e.getKey();
                Metrics m = e.getValue();
                csvWriter.write(String.format(
                        "\"%s\",%d,%d,%d,%d,%.2f,%.2f%n",
                        f.getPath(), m.getLoc(), m.getCommentLines(),
                        m.getFunctionCount(), m.getCyclomaticComplexity(),
                        m.getCommentPercent(), m.getComplexityPer100Loc()
                ));
            }
        } catch (IOException e) {
            System.err.println("Error writing metrics.csv: " + e.getMessage());
        }

        try (FileWriter hotWriter = new FileWriter(hotspotsTxt)) {
            hotWriter.write("=== Hotspots (High complexity or low comments) ===\n");
            for (Map.Entry<File, Metrics> e : map.entrySet()) {
                File f = e.getKey();
                Metrics m = e.getValue();
                boolean highComplex = m.getComplexityPer100Loc() > config.getComplexityPer100LocThreshold();
                boolean lowComments = m.getCommentPercent() < config.getCommentPercentThreshold();

                if (highComplex || lowComments) {
                    hotWriter.write(String.format(
                            "%s -> LOC=%d, CC=%d, Comment%%=%.2f, CC/100LOC=%.2f%n",
                            f.getPath(), m.getLoc(),
                            m.getCyclomaticComplexity(),
                            m.getCommentPercent(),
                            m.getComplexityPer100Loc()
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing hotspots.txt: " + e.getMessage());
        }

        System.out.println("Exported metrics to metrics.csv and hotspots.txt");
    }
}

/* ====================== DOMAIN & OOP DESIGN ====================== */

/** Abstract representation of a source file. */
abstract class SourceFile {
    private final File file;
    private final String moduleName;
    protected List<String> lines = new ArrayList<>();

    public SourceFile(File file, String moduleName) {
        this.file = file;
        this.moduleName = moduleName;
    }

    public File getFile() {
        return file;
    }

    public String getModuleName() {
        return moduleName;
    }

    public List<String> getLines() {
        return lines;
    }

    public abstract void load() throws IOException, InvalidSourceException, PermissionDeniedException;
}

/** Concrete Java source file. */
class JavaSourceFile extends SourceFile {

    public JavaSourceFile(File file, String moduleName) {
        super(file, moduleName);
    }

    @Override
    public void load() throws IOException, InvalidSourceException, PermissionDeniedException {
        File f = getFile();
        if (!f.getName().endsWith(".java")) {
            throw new InvalidSourceException("Not a .java file: " + f.getPath());
        }

        if (!f.canRead()) {
            throw new PermissionDeniedException("Cannot read file: " + f.getPath());
        }

        List<String> readLines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                readLines.add(line);
            }
        }
        this.lines = readLines;
    }
}

/** Metrics for a single file. */
class Metrics {
    private int loc;                    // lines of code (non-blank)
    private int commentLines;           // lines that are comment-only
    private int functionCount;          // rough count of methods
    private int cyclomaticComplexity;   // CC = 1 + #decision points

    public int getLoc() {
        return loc;
    }

    public void addLoc(int delta) {
        this.loc += delta;
    }

    public int getCommentLines() {
        return commentLines;
    }

    public void addCommentLines(int delta) {
        this.commentLines += delta;
    }

    public int getFunctionCount() {
        return functionCount;
    }

    public void addFunctionCount(int delta) {
        this.functionCount += delta;
    }

    public int getCyclomaticComplexity() {
        return cyclomaticComplexity;
    }

    public void setCyclomaticComplexity(int cc) {
        this.cyclomaticComplexity = cc;
    }

    public void addCyclomaticComplexity(int delta) {
        this.cyclomaticComplexity += delta;
    }

    public double getCommentPercent() {
        if (loc == 0) return 0.0;
        return (commentLines * 100.0) / loc;
    }

    public double getComplexityPer100Loc() {
        if (loc == 0) return 0.0;
        return cyclomaticComplexity * 100.0 / loc;
    }

    public void merge(Metrics other) {
        this.loc += other.loc;
        this.commentLines += other.commentLines;
        this.functionCount += other.functionCount;
        this.cyclomaticComplexity += other.cyclomaticComplexity;
    }
}

/* ====================== STRATEGY PATTERN ====================== */

/**
 * Strategy: a metric calculator that operates on a source file and fills a Metrics object.
 */
interface MetricCalculator {
    void calculate(JavaSourceFile sourceFile, Metrics metrics) throws InvalidSourceException;
}

/** Counts LOC, comment lines, and functions. */
class LineCounter implements MetricCalculator {

    @Override
    public void calculate(JavaSourceFile sourceFile, Metrics metrics) {
        boolean inBlockComment = false;
        for (String rawLine : sourceFile.getLines()) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            // Simple block comment detection
            if (inBlockComment) {
                metrics.addCommentLines(1);
                if (line.contains("*/")) {
                    inBlockComment = false;
                }
                continue;
            }

            if (line.startsWith("/*")) {
                inBlockComment = !line.contains("*/");
                metrics.addCommentLines(1);
                continue;
            }

            // single line comment
            if (line.startsWith("//")) {
                metrics.addCommentLines(1);
                continue;
            }

            // Now line is non-empty, not pure comment
            metrics.addLoc(1);

            // Very rough method detection: lines containing "(" and ")" and ending with "{"
            if (line.contains("(") && line.contains(")") && line.endsWith("{")
                    && !line.startsWith("if") && !line.startsWith("for")
                    && !line.startsWith("while") && !line.startsWith("switch")) {
                metrics.addFunctionCount(1);
            }
        }
    }
}

/** Calculates cyclomatic complexity by counting decision points. */
class CyclomaticCalculator implements MetricCalculator {

    private static final String[] KEYWORDS = {
            " if ", " for ", " while ", " case ", " catch ", "&&", "||", "?",
            " if(", " for(", " while(", "switch("  // for cases like "if(x)"
    };

    @Override
    public void calculate(JavaSourceFile sourceFile, Metrics metrics) {
        int decisions = 0;
        boolean inBlockComment = false;

        for (String rawLine : sourceFile.getLines()) {
            String line = rawLine;

            String trimmed = line.trim();
            if (inBlockComment) {
                if (trimmed.contains("*/")) {
                    inBlockComment = false;
                }
                continue;
            }
            if (trimmed.startsWith("/*")) {
                inBlockComment = !trimmed.contains("*/");
                continue;
            }
            if (trimmed.startsWith("//") || trimmed.isEmpty()) {
                continue;
            }

            // Count occurrences of keywords
            String lowered = " " + line + " ";
            for (String kw : KEYWORDS) {
                decisions += countOccurrences(lowered, kw);
            }
        }

        // CC = 1 + decision points
        metrics.setCyclomaticComplexity(1 + decisions);
    }

    private int countOccurrences(String text, String keyword) {
        int count = 0;
        int index = text.indexOf(keyword);
        while (index != -1) {
            count++;
            index = text.indexOf(keyword, index + keyword.length());
        }
        return count;
    }
}

/* ====================== COMPOSITE PATTERN ====================== */

interface MetricNode {
    String getName();
    Metrics getMetrics();
}

/** Leaf: represents a single file. */
class FileMetricNode implements MetricNode {
    private final String name;
    private final Metrics metrics;

    public FileMetricNode(String name, Metrics metrics) {
        this.name = name;
        this.metrics = metrics;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Metrics getMetrics() {
        return metrics;
    }
}

/** Composite: module that aggregates children (files or nested modules). */
class ModuleMetricNode implements MetricNode {
    private final String name;
    private final List<MetricNode> children = new ArrayList<>();

    public ModuleMetricNode(String name) {
        this.name = name;
    }

    public void addChild(MetricNode node) {
        children.add(node);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Metrics getMetrics() {
        Metrics total = new Metrics();
        for (MetricNode child : children) {
            total.merge(child.getMetrics());
        }
        return total;
    }
}

/* ====================== SCANNING & COLLECTIONS ====================== */

/**
 * Scans directories and computes metrics.
 * Uses Map<File, Metrics> to store results.
 */
class CodeScanner {
    private final List<MetricCalculator> calculators;

    public CodeScanner(List<MetricCalculator> calculators) {
        this.calculators = calculators;
    }

    public Map<File, Metrics> scanDirectory(File root) throws PermissionDeniedException {
        Map<File, Metrics> result = new LinkedHashMap<>();
        scanRecursive(root, result);
        return result;
    }

    private void scanRecursive(File file, Map<File, Metrics> result) throws PermissionDeniedException {
        if (!file.canRead()) {
            throw new PermissionDeniedException("Cannot read: " + file.getPath());
        }

        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    scanRecursive(child, result);
                }
            }
        } else if (file.getName().endsWith(".java")) {
            JavaSourceFile jsf = new JavaSourceFile(file, moduleNameFor(file));
            try {
                jsf.load();
                Metrics m = new Metrics();
                // Strategy pattern: apply each metric calculator
                for (MetricCalculator calc : calculators) {
                    calc.calculate(jsf, m);
                }
                result.put(file, m);
            } catch (IOException e) {
                System.err.println("IO error reading " + file.getPath() + ": " + e.getMessage());
            } catch (InvalidSourceException e) {
                System.err.println("Invalid source " + file.getPath() + ": " + e.getMessage());
            }
        }
    }

    private String moduleNameFor(File file) {
        Path path = file.toPath().getParent();
        if (path == null) {
            return "";
        }
        return path.getFileName().toString();
    }
}

/* ====================== CONFIG & EXCEPTIONS ====================== */

/**
 * Simple configuration holder.
 * Config file format (key=value per line), e.g.:
 *   complexityPer100LocThreshold=20.0
 *   commentPercentThreshold=25.0
 */
class MetricsConfig {
    private double complexityPer100LocThreshold = 20.0;
    private double commentPercentThreshold = 25.0;

    public double getComplexityPer100LocThreshold() {
        return complexityPer100LocThreshold;
    }

    public double getCommentPercentThreshold() {
        return commentPercentThreshold;
    }

    public static MetricsConfig load(String path) throws IOException {
        MetricsConfig config = new MetricsConfig();
        if (path == null) {
            // default config
            return config;
        }

        File f = new File(path);
        if (!f.exists()) {
            System.err.println("Config file not found, using defaults: " + path);
            return config;
        }

        List<String> lines = Files.readAllLines(f.toPath());
        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split("=");
            if (parts.length != 2) continue;
            String key = parts[0].trim();
            String value = parts[1].trim();
            try {
                if ("complexityPer100LocThreshold".equalsIgnoreCase(key)) {
                    config.complexityPer100LocThreshold = Double.parseDouble(value);
                } else if ("commentPercentThreshold".equalsIgnoreCase(key)) {
                    config.commentPercentThreshold = Double.parseDouble(value);
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid config value for " + key + ": " + value);
            }
        }
        return config;
    }
}

/** Thrown when a file is not a valid source or cannot be parsed. */
class InvalidSourceException extends Exception {
    public InvalidSourceException(String message) {
        super(message);
    }
}

/** Thrown when file permissions prevent reading. */
class PermissionDeniedException extends Exception {
    public PermissionDeniedException(String message) {
        super(message);
    }
}