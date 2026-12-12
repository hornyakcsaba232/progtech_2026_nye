package hu.nye.progtech.game;

import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.PlayerType;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.HighScoreRepository;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Game {
    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final MoveValidator validator;
    private final RandomAiPlayer aiPlayer;
    private final HighScoreRepository highScoreRepository;
    private final Scanner scanner;

    private Board board;
    private PlayerType currentTurn;
    private String playerName;
    private boolean finished;

    public Game(
            final Board initialBoard,
            final MoveValidator validator,
            final RandomAiPlayer aiPlayer,
            final HighScoreRepository highScoreRepository,
            final Scanner scanner
    ) {
        this.board = Objects.requireNonNull(initialBoard, "initialBoard must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.aiPlayer = Objects.requireNonNull(aiPlayer, "aiPlayer must not be null");
        this.highScoreRepository = Objects.requireNonNull(
                highScoreRepository, "highScoreRepository must not be null");
        this.scanner = Objects.requireNonNull(scanner, "scanner must not be null");
        this.currentTurn = PlayerType.HUMAN;
        this.playerName = "Player";
        this.finished = false;
    }

    public void start() {
        LOGGER.info("Starting Rush Hour NxM game");
        System.out.println("=== RUSH HOUR NxM ===");
        System.out.print("Add meg a neved: ");
        if (scanner.hasNextLine()) {
            final String inputName = scanner.nextLine().trim();
            if (!inputName.isEmpty()) {
                this.playerName = inputName;
            }
        }

        highScoreRepository.initializeSchema();

        while (!finished) {
            printBoard();
            if (currentTurn == PlayerType.HUMAN) {
                handleHumanTurn();
            } else {
                handleAiTurn();
            }
        }

        printHighScores();
    }

    public boolean applyMove(final Move move, final PlayerType actor) {
        if (finished) {
            return false;
        }
        final MoveValidator.ValidationResult result = validator.validate(board, move);
        if (!result.valid()) {
            LOGGER.warn("Invalid move {} by {}: {}", move, actor, result.reason());
            return false;
        }

        final Optional<Vehicle> optVehicle = board.getVehicle(move.vehicleId());
        if (optVehicle.isEmpty()) {
            return false;
        }

        final Vehicle vehicle = optVehicle.get();
        if (result.winningMove()) {
            board = board.withoutVehicle(vehicle.getId());
            finished = true;
            final String winnerName = actor == PlayerType.HUMAN ? playerName : "AI";
            highScoreRepository.recordWin(winnerName);
            System.out.println("Győzelem! Nyertes: " + winnerName);
            LOGGER.info("Game won by {} with vehicle {}", winnerName, vehicle.getId());
            return true;
        }

        board = board.withUpdatedVehicle(vehicle.withHead(result.newHead()));
        LOGGER.info("Applied move {} by {} -> new head {}", move, actor, result.newHead());
        return true;
    }

    private void handleHumanTurn() {
        System.out.println("Következő: " + playerName + " (A céljármű). "
                + "Add meg a lépést (<id> <dRow> <dCol>) vagy 'score' / 'quit':");
        if (!scanner.hasNextLine()) {
            finished = true;
            return;
        }

        final String line = scanner.nextLine().trim();
        if (line.equalsIgnoreCase("quit")) {
            finished = true;
            return;
        }
        if (line.equalsIgnoreCase("score")) {
            printHighScores();
            return;
        }

        final String[] parts = line.split("\\s+");
        if (parts.length != 3) {
            System.out.println("Hibás formátum! Példa: A 0 2");
            return;
        }

        try {
            final String vehicleId = parts[0];
            final int dRow = Integer.parseInt(parts[1]);
            final int dCol = Integer.parseInt(parts[2]);
            final Move move = new Move(vehicleId, dRow, dCol);

            if (applyMove(move, PlayerType.HUMAN)) {
                if (!finished) {
                    currentTurn = PlayerType.AI;
                }
            } else {
                System.out.println("Érvénytelen lépés, próbáld újra!");
            }
        } catch (final NumberFormatException ex) {
            System.out.println("A sor- és oszlopeltolásnak egész számnak kell lennie.");
        }
    }

    private void handleAiTurn() {
        System.out.println("A gépi ellenfél (AI - B céljármű) gondolkodik...");
        final Optional<Move> aiMove = aiPlayer.chooseMove(board);
        if (aiMove.isEmpty()) {
            System.out.println("Az AI-nak nincs érvényes lépése. Döntetlen / kör vége.");
            currentTurn = PlayerType.HUMAN;
            return;
        }

        final Move move = aiMove.get();
        System.out.println("AI lépése: " + move.vehicleId()
                + " (dRow=" + move.deltaRow() + ", dCol=" + move.deltaCol() + ")");
        if (applyMove(move, PlayerType.AI) && !finished) {
            currentTurn = PlayerType.HUMAN;
        }
    }

    public void printBoard() {
        final var occupancy = board.occupancyMap();
        System.out.print("   ");
        for (int c = 0; c < board.getCols(); c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < board.getRows(); r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < board.getCols(); c++) {
                final var coord = new hu.nye.progtech.model.Coordinate(r, c);
                final Vehicle v = occupancy.get(coord);
                if (v != null) {
                    System.out.print(v.getId().charAt(0) + " ");
                } else if (coord.equals(board.getExitA().coordinate())) {
                    System.out.print("1 ");
                } else if (coord.equals(board.getExitB().coordinate())) {
                    System.out.print("2 ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
    }

    private void printHighScores() {
        System.out.println("--- High Score ---");
        highScoreRepository.findAllOrderedByWinsDesc()
                .forEach(entry -> System.out.println(entry.playerName() + ": " + entry.wins() + " győzelem"));
    }

    public Board getBoard() {
        return board;
    }

    public PlayerType getCurrentTurn() {
        return currentTurn;
    }

    public boolean isFinished() {
        return finished;
    }
}
