package hu.nye.progtech.game;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import hu.nye.progtech.model.Coordinate;
import hu.nye.progtech.model.ExitPoint;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.PlayerType;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.HighScoreRepository;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class GameTest {

    @Test
    void shouldRecordWinAndFinishGameWhenHeroReachesExit() {
        final Board board = new Board(
                6,
                12,
                List.of(new Vehicle("A", Orientation.HORIZONTAL, 2, new Coordinate(1, 9), true, false)),
                new ExitPoint(new Coordinate(1, 11)),
                new ExitPoint(new Coordinate(4, 0))
        );
        final MoveValidator validator = new MoveValidator();
        final RandomAiPlayer aiPlayer = new RandomAiPlayer(validator, new Random(1L));
        final HighScoreRepository repository = mock(HighScoreRepository.class);
        final Game game = new Game(board, validator, aiPlayer, repository, new Scanner(""));

        final boolean applied = game.applyMove(new Move("A", 0, 2), PlayerType.HUMAN);

        assertTrue(applied);
        assertTrue(game.isFinished());
        verify(repository).recordWin("Player");
    }
}