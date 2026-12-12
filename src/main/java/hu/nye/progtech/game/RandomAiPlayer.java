
package hu.nye.progtech.game;

import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public final class RandomAiPlayer {
    private static final int MAX_ATTEMPTS = 500;

    private final MoveValidator validator;
    private final Random random;

    public RandomAiPlayer(final MoveValidator validator, final Random random) {
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.random = Objects.requireNonNull(random, "random must not be null");
    }

    public Optional<Move> chooseMove(final Board board) {
        if (board == null) {
            return Optional.empty();
        }

        final Optional<Vehicle> heroB = board.getVehicle("B");

        if (heroB.isEmpty() || !heroB.get().isHeroB()) {
            return Optional.empty();
        }

        final List<Move> validMoves = collectValidMoves(board, heroB.get());

        if (validMoves.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                validMoves.get(random.nextInt(validMoves.size()))
        );
    }

    private List<Move> collectValidMoves(final Board board, final Vehicle vehicle) {
        final List<Move> result = new ArrayList<>();
        final int maxSpan = Math.max(board.getRows(), board.getCols()) + 2;

        for (int delta = -maxSpan; delta <= maxSpan; delta++) {
            if (delta == 0) {
                continue;
            }

            final Move candidateMove =
                    vehicle.getOrientation() == Orientation.HORIZONTAL
                            ? new Move(vehicle.getId(), 0, delta)
                            : new Move(vehicle.getId(), delta, 0);

            if (validator.validate(board, candidateMove).valid()) {
                result.add(candidateMove);
            }
        }

        return result;
    }
}
