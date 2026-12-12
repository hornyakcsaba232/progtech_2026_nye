package hu.nye.progtech.game;

import hu.nye.progtech.model.Coordinate;
import hu.nye.progtech.model.ExitPoint;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Board {
    private final int rows;
    private final int cols;
    private final Map<String, Vehicle> vehicles;
    private final ExitPoint exitA;
    private final ExitPoint exitB;

    public Board(
            final int rows,
            final int cols,
            final Collection<Vehicle> initialVehicles,
            final ExitPoint exitA,
            final ExitPoint exitB
    ) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        this.rows = rows;
        this.cols = cols;
        this.exitA = Objects.requireNonNull(exitA, "exitA must not be null");
        this.exitB = Objects.requireNonNull(exitB, "exitB must not be null");

        final Map<String, Vehicle> map = new LinkedHashMap<>();
        if (initialVehicles != null) {
            for (final Vehicle v : initialVehicles) {
                map.put(v.getId(), v);
            }
        }
        this.vehicles = Collections.unmodifiableMap(map);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public ExitPoint getExitA() {
        return exitA;
    }

    public ExitPoint getExitB() {
        return exitB;
    }

    public Optional<Vehicle> getVehicle(final String id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    public Collection<Vehicle> getAllVehicles() {
        return vehicles.values();
    }

    public boolean isInside(final Coordinate coord) {
        return coord.row() >= 0 && coord.row() < rows
                && coord.col() >= 0 && coord.col() < cols;
    }

    public Optional<Vehicle> vehicleAt(final Coordinate coord) {
        for (final Vehicle v : vehicles.values()) {
            if (v.getOccupiedCells().contains(coord)) {
                return Optional.of(v);
            }
        }
        return Optional.empty();
    }

    public boolean isFree(final Coordinate coord) {
        return isInside(coord) && vehicleAt(coord).isEmpty();
    }

    public Map<Coordinate, Vehicle> occupancyMap() {
        final Map<Coordinate, Vehicle> map = new HashMap<>();
        for (final Vehicle v : vehicles.values()) {
            for (final Coordinate c : v.getOccupiedCells()) {
                map.put(c, v);
            }
        }
        return map;
    }

    public Board withUpdatedVehicle(final Vehicle updated) {
        final Map<String, Vehicle> copy = new LinkedHashMap<>(this.vehicles);
        copy.put(updated.getId(), updated);
        return new Board(rows, cols, copy.values(), exitA, exitB);
    }

    public Board withoutVehicle(final String vehicleId) {
        final Map<String, Vehicle> copy = new LinkedHashMap<>(this.vehicles);
        copy.remove(vehicleId);
        return new Board(rows, cols, copy.values(), exitA, exitB);
    }

    public boolean reachesExit(final Vehicle vehicle, final Coordinate candidateHead) {
        final ExitPoint targetExit;
        if (vehicle.isHeroA()) {
            targetExit = exitA;
        } else if (vehicle.isHeroB()) {
            targetExit = exitB;
        } else {
            return false;
        }

        final Vehicle shifted = vehicle.withHead(candidateHead);
        final List<Coordinate> cells = shifted.getOccupiedCells();
        final Coordinate exitCoord = targetExit.coordinate();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            return exitCoord.row() == candidateHead.row()
                    && (exitCoord.col() == candidateHead.col() - 1
                    || exitCoord.col() == candidateHead.col() + vehicle.getLength()
                    || cells.contains(exitCoord));
        }
        return exitCoord.col() == candidateHead.col()
                && (exitCoord.row() == candidateHead.row() - 1
                || exitCoord.row() == candidateHead.row() + vehicle.getLength()
                || cells.contains(exitCoord));
    }
}
