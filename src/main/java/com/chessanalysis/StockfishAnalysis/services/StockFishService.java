package com.chessanalysis.StockfishAnalysis.services;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class StockFishService {

    @Value("${stockfish.engine.path}")
    private String enginePath ;

    private Process process;
    private BufferedWriter writer;
    private BufferedReader reader;

    /** Start engine if not already running */
    public synchronized void start() {
        if (process != null && process.isAlive()) return;

        try {
            process = new ProcessBuilder("cmd.exe" , "/c" , enginePath)
                    .redirectErrorStream(true)
                    .start();
            writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
            reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));

            // Standard UCI handshake
            send("uci");
            waitFor("uciok", Duration.ofSeconds(10));

            send("isready");
            waitFor("readyok", Duration.ofSeconds(2));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start Stockfish at: " + enginePath, e);
        }
    }

    /** Blocking evaluation: returns a parsed result after bestmove arrives */
    public synchronized UciResult goDepthFromStartpos(String allMovesSpaceSeparated, int depth) {
        ensureStarted();

        try {
            // Position from startpos + all moves so far
            if (allMovesSpaceSeparated == null || allMovesSpaceSeparated.isBlank()) {
                send("position startpos");
            } else {
                send("position startpos moves " + allMovesSpaceSeparated.trim());
            }

            // Optional: you can set MultiPV or skill etc. via "setoption" here.
            send("go depth " + depth);

            // Read until bestmove; meanwhile keep last seen score
            String line;
            UciResult result = new UciResult();

            long start = System.currentTimeMillis();
            long commandTimeoutMs = 4000;
            while ((System.currentTimeMillis() - start) < commandTimeoutMs &&
                    (line = pollLine(50)) != null) {

                // Example info lines contain: "info ... score cp 23" or "info ... score mate 3"
                if (line.contains(" score ")) {
                    parseScore(line, result);
                }

                if (line.startsWith("bestmove")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2) {
                        result.setBestMove(parts[1]); // e.g., e2e4
                    }
                    return result;
                }
            }
            // If we timed out, still return whatever we parsed
            return result;

        } catch (IOException e) {
            throw new IllegalStateException("Engine I/O failed", e);
        }
    }

    private void parseScore(String line, UciResult result) {
        try {
            // prefer last reported score
            if (line.contains("score mate")) {
                // ... score mate X ...
                int idx = line.indexOf("score mate") + "score mate".length();
                String rest = line.substring(idx).trim();
                String[] parts = rest.split("\\s+");
                int mateIn = Integer.parseInt(parts[0]);
                result.setMate(mateIn);
                result.setCentipawns(null);
            } else if (line.contains("score cp")) {
                // ... score cp N ...
                int idx = line.indexOf("score cp") + "score cp".length();
                String rest = line.substring(idx).trim();
                String[] parts = rest.split("\\s+");
                int cp = Integer.parseInt(parts[0]);
                result.setCentipawns(cp);
                result.setMate(null);
            }
        } catch (Exception ignore) {
            // Parsing is best-effort; ignore malformed lines
        }
    }

    private void ensureStarted() {
        if (process == null || !process.isAlive()) start();
    }

    private void send(String cmd) throws IOException {
        writer.write(cmd);
        writer.write("\n");
        writer.flush();
    }

    private void waitFor(String token, Duration timeout) throws IOException {
        long deadline = System.currentTimeMillis() + timeout.toMillis();
        String line;
        while (System.currentTimeMillis() < deadline && (line = reader.readLine()) != null) {
            if (line.contains(token)) return;
        }
        throw new IOException("Timeout waiting for: " + token);
    }

    private String pollLine(long waitMs) throws IOException {
        long waited = 0;
        while (waited < waitMs) {
            if (reader.ready()) return reader.readLine();
            try { TimeUnit.MILLISECONDS.sleep(10); } catch (InterruptedException ignored) {}
            waited += 10;
        }
        return null;
    }

    @PreDestroy
    public synchronized void shutdown() {
        if (process != null) {
            try { send("quit"); } catch (Exception ignored) {}
            try { reader.close(); } catch (Exception ignored) {}
            try { writer.close(); } catch (Exception ignored) {}
            process.destroy();
        }
    }

    /** Result container */
    public static class UciResult {
        private String bestMove;     // e.g., "e2e4"
        private Integer centipawns;  // eval in cp; sign is from side-to-move perspective
        private Integer mate;        // mate in N (positive means side-to-move mates)

        public String getBestMove() { return bestMove; }
        public void setBestMove(String bestMove) { this.bestMove = bestMove; }
        public Integer getCentipawns() { return centipawns; }
        public void setCentipawns(Integer centipawns) { this.centipawns = centipawns; }
        public Integer getMate() { return mate; }
        public void setMate(Integer mate) { this.mate = mate; }

        public String prettyScore() {
            if (mate != null) return "M" + mate;
            if (centipawns != null) return String.format("%+.2f", centipawns / 100.0);
            return "0.00";
        }
    }
}

