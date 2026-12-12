package hu.nye.progtech.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Coordinate;
import hu.nye.progtech.model.ExitPoint;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MoveValidatorTest {
    private MoveValidator validator;
    private Board board;

    @BeforeEach
    void setUp() {
        validator = new MoveValidator();
        final List<Vehicle> vehicles = List.of(
                new Vehicle("A", Orientation.HORIZONTAL, 2, new Coordinate(1, 1), true, false),
                new Vehicle("B", Orientation.HORIZONTAL, 2, new Coordinate(4, 9), false, true),
                new Vehicle("C1", Orientation.VERTICAL, 3, new Coordinate(0, 5), false, false),
                new Vehicle("C2", Orientation.HORIZONTAL, 2, new Coordinate(1, 6), false, false)
        );
        board = new Board(
                6,
                12,
                vehicles,
                new ExitPoint(new Coordinate(1, 11)),
                new ExitPoint(new Coordinate(4, 0))
        );
    }

    @Test
    void shouldAllowValidLongHorizontalSlide() {
        final Move move = new Move("A", 0, 2);
        final MoveValidator.ValidationResult result = validator.validate(board, move);

        assertTrue(result.valid(), "Expected valid move, reason: " + result.reason());
        assertFalse(result.winningMove());
        assertEquals(new Coordinate(1, 3), result.newHead());
    }

    @Test
    void shouldRejectHorizontalMoveWithNonZeroDeltaRow() {
        final Move move = new Move("A", 1, 1);
        final MoveValidator.ValidationResult result = validator.validate(board, move);

        assertFalse(result.valid());
    }

    @Test
    void shouldRejectMoveBlockedByAnotherVehicle() {
        final Move move = new Move("A", 0, 5);
        final MoveValidator.ValidationResult result = validator.validate(board, move);

        assertFalse(result.valid());
    }

    @Test
    void shouldRejectMoveOutsideBoard() {
        final MoveValidator.ValidationResult result = validator.validate(board, new Move("C1", -1, 0));

        assertFalse(result.valid());
    }

    @Test
    void shouldDetectWinningMoveForHeroA() {
        final Board openPathBoard = new Board(
                6,
                12,
                List.of(new Vehicle("A", Orientation.HORIZONTAL, 2, new Coordinate(1, 9), true, false)),
                new ExitPoint(new Coordinate(1, 11)),
                new ExitPoint(new Coordinate(4, 0))
        );

        final MoveValidator.ValidationResult result = validator.validate(openPathBoard, new Move("A", 0, 2));

        assertTrue(result.valid());
        assertTrue(result.winningMove());
    }
}
