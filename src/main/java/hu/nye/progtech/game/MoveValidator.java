
package hu.nye.progtech.game;

import hu.nye.progtech.model.Coordinate;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;

import java.util.Optional;

public final class MoveValidator {

    public ValidationResult validate(final Board board, final Move move) {
        if (board == null || move == null) {
            return ValidationResult.invalid("Board and move must not be null");
        }

        final Optional<Vehicle> optionalVehicle =
                board.getVehicle(move.vehicleId());

        if (optionalVehicle.isEmpty()) {
            return ValidationResult.invalid(
                    "Vehicle not found: " + move.vehicleId());
        }

        final Vehicle vehicle = optionalVehicle.get();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if (move.deltaRow() != 0 || move.deltaCol() == 0) {
                return ValidationResult.invalid(
                        "Horizontal vehicle can only move along columns");
            }
        } else {
            if (move.deltaCol() != 0 || move.deltaRow() == 0) {
                return ValidationResult.invalid(
                        "Vertical vehicle can only move along rows");
            }
        }

        final Coordinate newHead = new Coordinate(
                vehicle.getHead().row() + move.deltaRow(),
                vehicle.getHead().col() + move.deltaCol()
        );

        final Vehicle movedVehicle = vehicle.withHead(newHead);

        final boolean winningMove = board.reachesExit(vehicle, newHead);

        // Check every newly occupied cell.
        for (final Coordinate cell : movedVehicle.getOccupiedCells()) {

            if (!board.isInside(cell)) {
                if (winningMove) {
                    continue;
                }

                return ValidationResult.invalid(
                        "Move goes outside the board");
            }

            final Optional<Vehicle> occupant = board.vehicleAt(cell);

            if (occupant.isPresent()
                    && !occupant.get().getId().equals(vehicle.getId())) {
                return ValidationResult.invalid("Path is blocked");
            }
        }

        if (winningMove) {
            return ValidationResult.winningMove(newHead);
        }

        return ValidationResult.validNormalMove(newHead);
    }

    public record ValidationResult(
            boolean valid,
            boolean winningMove,
            Coordinate newHead,
            String reason
    ) {

        public static ValidationResult invalid(final String reason) {
            return new ValidationResult(false, false, null, reason);
        }

        public static ValidationResult validNormalMove(
                final Coordinate newHead) {
            return new ValidationResult(true, false, newHead, "OK");
        }

        public static ValidationResult winningMove(
                final Coordinate newHead) {
            return new ValidationResult(
                    true, true, newHead, "EXIT_REACHED");
        }
    }
}
