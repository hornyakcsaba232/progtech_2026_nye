package hu.nye.progtech;

import hu.nye.progtech.game.Game;
import hu.nye.progtech.game.MoveValidator;
import hu.nye.progtech.game.RandomAiPlayer;
import hu.nye.progtech.io.BoardLoader;
import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.persistence.JdbcHighScoreRepository;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

public final class Main {
    private static final String DEFAULT_DB_URL = "jdbc:h2:./rushhour-scores;AUTO_SERVER=TRUE";

    private Main() {
    }

    public static void main(final String[] args) {
        final Path boardPath = args.length > 0 ? Path.of(args[0]) : Path.of("board.txt");
        final BoardLoader loader = new BoardLoader();
        final var board = loader.loadOrDefault(boardPath);

        final MoveValidator validator = new MoveValidator();
        final RandomAiPlayer aiPlayer = new RandomAiPlayer(validator, new Random());
        final HighScoreRepository highScoreRepository = new JdbcHighScoreRepository(DEFAULT_DB_URL);

        try (Scanner scanner = new Scanner(System.in)) {
            final Game game = new Game(board, validator, aiPlayer, highScoreRepository, scanner);
            game.start();
        }
    }
}
