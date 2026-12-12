package hu.nye.progtech.model;

import java.util.Objects;

public record Move(String vehicleId, int deltaRow, int deltaCol) {
    public Move {
        Objects.requireNonNull(vehicleId, "vehicleId must not be null");
        if (vehicleId.isBlank()) {
            throw new IllegalArgumentException("vehicleId must not be blank");
        }
    }
}
