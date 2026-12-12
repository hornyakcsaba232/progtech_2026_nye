package hu.nye.progtech.model;

import java.util.Objects;

public record ExitPoint(Coordinate coordinate) {
    public ExitPoint {
        Objects.requireNonNull(coordinate, "coordinate must not be null");
    }
}
