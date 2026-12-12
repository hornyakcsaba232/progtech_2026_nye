package hu.nye.progtech.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hu.nye.progtech.game.Board;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class BoardLoaderTest {

    @Test
    void shouldReturnDefaultBoardWhenFileDoesNotExist() {
        final BoardLoader loader = new BoardLoader();
        final Board board = loader.loadOrDefault(Path.of("non-existent-board.txt"));

        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
    }
}
