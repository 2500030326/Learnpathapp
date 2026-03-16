# Code Metrics Reporter (assembled project)

This folder contains the Java source and CSV files you provided, assembled into a small project.

Project layout:
- src/CodeMetricsReporter.java  — main Java source you provided
- metrics.csv                  — CSV you provided (kept as-is)
- summary.csv                  — CSV you provided (kept as-is)
- hotspots.csv                 — CSV you provided (kept as-is)
- config.csv                   — CSV you provided (kept as-is)
- config.properties            — added key=value config file matching the program's expected format
- .gitignore

Quick build & run (Java 8+):
1. From the project root, compile:
   javac -d out src/CodeMetricsReporter.java

2. Run the tool. Examples:
   - Scan directory (prints per-file metrics):
     java -cp out CodeMetricsReporter ScanDir <directory> config.properties

   - Summarize (aggregated totals):
     java -cp out CodeMetricsReporter Summarize <directory> config.properties

   - Export (writes metrics.csv and hotspots.txt):
     java -cp out CodeMetricsReporter Export <directory> config.properties

Notes:
- The program's MetricsConfig.load(...) expects a simple key=value file (one per line). I added `config.properties` with keys:
  - complexityPer100LocThreshold
  - commentPercentThreshold
  Use that file when running the program, or adapt your `config.csv` into the key=value form.

- The original CSV files you provided are retained verbatim in the project root.

If you'd like:
- I can create a zip archive of this "project" folder and provide it for download.
- I can initialize a git repository and make a first commit.
- I can add a small Gradle/Maven wrapper or a build script (shell/batch) to automate compile/run.
Tell me which of those you want and I'll proceed.