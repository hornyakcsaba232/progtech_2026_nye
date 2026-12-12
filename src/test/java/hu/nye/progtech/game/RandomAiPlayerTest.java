package hu.nye.progtech.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Coordinate;
import hu.nye.progtech.model.ExitPoint;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class RandomAiPlayerTest {

    @Test
    void shouldChooseValidMoveWhenAvailable() {
        final Board board = new Board(
                6,
                12,
                List.of(
                        new Vehicle("A", Orientation.HORIZONTAL, 2, new Coordinate(1, 1), true, false),
                        new Vehicle("B", Orientation.HORIZONTAL, 2, new Coordinate(4, 5), false, true)
                ),
                new ExitPoint(new Coordinate(1, 11)),
                new ExitPoint(new Coordinate(4, 0))
        );
        final MoveValidator validator = new MoveValidator();
        final RandomAiPlayer ai = new RandomAiPlayer(validator, new Random(42L));

        final Optional<Move> chosen = ai.chooseMove(board);

        assertTrue(chosen.isPresent());
        assertTrue(validator.validate(board, chosen.get()).valid());
    }

    @Test
    void shouldReturnEmptyWhenNoVehicleCanMove() {
        final Board fullBoard = new Board(
                1,
                2,
                List.of(new Vehicle("A", Orientation.HORIZONTAL, 2, new Coordinate(0, 0), true, false)),
                new ExitPoint(new Coordinate(5, 5)),
                new ExitPoint(new Coordinate(5, 6))
        );
        final MoveValidator validator = new MoveValidator();
        final RandomAiPlayer ai = new RandomAiPlayer(validator, new Random(1L));

        final Optional<Move> chosen = ai.chooseMove(fullBoard);

        assertEquals(Optional.empty(), chosen);
    }
}
