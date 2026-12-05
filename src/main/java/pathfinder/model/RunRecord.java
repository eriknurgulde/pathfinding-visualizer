package pathfinder.model;

import java.time.LocalDateTime;

/**
 * One finished search, kept in the run history.
 *
 * @param algorithm  algorithm name
 * @param rows       grid rows
 * @param cols       grid columns
 * @param visited    cells explored
 * @param pathLength moves on the path
 * @param cost       total path cost (mud counts 5)
 * @param timeMicros pure compute time in microseconds (animation delay excluded)
 * @param timestamp  when the run finished
 */
public record RunRecord(String algorithm, int rows, int cols, int visited, int pathLength,
                        int cost, long timeMicros, LocalDateTime timestamp) {

    public static final String HEADER = "algorithm,rows,cols,visited,pathLength,cost,timeMicros,timestamp";

    public String toCsvLine() {
        return String.join(",", algorithm, String.valueOf(rows), String.valueOf(cols),
                String.valueOf(visited), String.valueOf(pathLength), String.valueOf(cost),
                String.valueOf(timeMicros), timestamp.toString());
    }

    /**
     * Parses one CSV line.
     *
     * @throws IllegalArgumentException if the line has the wrong shape or a bad number/date
     */
    public static RunRecord fromCsvLine(String line) {
        String[] f = line.split(",");
        if (f.length != 8) {
            throw new IllegalArgumentException("expected 8 fields but found " + f.length);
        }
        try {
            return new RunRecord(f[0].trim(), Integer.parseInt(f[1].trim()), Integer.parseInt(f[2].trim()),
                    Integer.parseInt(f[3].trim()), Integer.parseInt(f[4].trim()), Integer.parseInt(f[5].trim()),
                    Long.parseLong(f[6].trim()), LocalDateTime.parse(f[7].trim()));
        } catch (RuntimeException e) {   // NumberFormatException, DateTimeParseException
            throw new IllegalArgumentException("bad value: " + e.getMessage(), e);
        }
    }
}
