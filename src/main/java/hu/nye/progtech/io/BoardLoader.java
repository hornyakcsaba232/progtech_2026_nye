package hu.nye.progtech.io;

import hu.nye.progtech.game.Board;
import hu.nye.progtech.model.Coordinate;
import hu.nye.progtech.model.ExitPoint;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BoardLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(BoardLoader.class);

    public Board loadOrDefault(final Path path) {
        if (path == null || !Files.exists(path) || !Files.isRegularFile(path)) {
            LOGGER.warn("Input board file not found ({}), loading default board", path);
            return defaultBoard();
        }

        try {
            final List<String> lines = Files.readAllLines(path).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .toList();

            if (lines.size() < 2) {
                LOGGER.warn("Board file {} has too few lines, loading default board", path);
                return defaultBoard();
            }

            final String[] dims = lines.get(0).split("\\s+");
            final int rows = Integer.parseInt(dims[0]);
            final int cols = Integer.parseInt(dims[1]);

            final String[] exits = lines.get(1).split("\\s+");
            final ExitPoint exitA = new ExitPoint(new Coordinate(
                    Integer.parseInt(exits[0]), Integer.parseInt(exits[1])));
            final ExitPoint exitB = new ExitPoint(new Coordinate(
                    Integer.parseInt(exits[2]), Integer.parseInt(exits[3])));

            final List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 2; i < lines.size(); i++) {
                final String[] parts = lines.get(i).split("\\s+");
                if (parts.length < 5) {
                    continue;
                }
                final String id = parts[0];
                final Orientation orientation = Orientation.valueOf(parts[1].toUpperCase());
                final int length = Integer.parseInt(parts[2]);
                final Coordinate head = new Coordinate(
                        Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
                final boolean heroA = "A".equalsIgnoreCase(id);
                final boolean heroB = "B".equalsIgnoreCase(id);
                vehicles.add(new Vehicle(id, orientation, length, head, heroA, heroB));
            }

            return new Board(rows, cols, vehicles, exitA, exitB);
        } catch (final IOException | RuntimeException ex) {
            LOGGER.warn("Failed to parse board file {}, falling back to default board", path, ex);
            return defaultBoard();
        }
    }

    public Board defaultBoard() {
        final List<Vehicle> vehicles = List.of(
                new Vehicle("A", Orientation.HORIZONTAL, 2, new Coordinate(1, 1), true, false),
                new Vehicle("B", Orientation.HORIZONTAL, 2, new Coordinate(4, 9), false, true),
                new Vehicle("C1", Orientation.VERTICAL, 3, new Coordinate(0, 4), false, false),
                new Vehicle("C2", Orientation.VERTICAL, 2, new Coordinate(2, 7), false, false),
                new Vehicle("C3", Orientation.HORIZONTAL, 3, new Coordinate(3, 2), false, false)
        );
        return new Board(
                6,
                12,
                vehicles,
                new ExitPoint(new Coordinate(1, 11)),
                new ExitPoint(new Coordinate(4, 0))
        );
    }
}
