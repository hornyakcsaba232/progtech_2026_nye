package hu.nye.progtech.io;

import hu.nye.progtech.game.Board;
import hu.nye.progtech.model.Vehicle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BoardExporter {

    public void exportToTxt(final Board board, final Path targetPath) throws IOException {
        final List<String> lines = new ArrayList<>();
        lines.add(board.getRows() + " " + board.getCols());
        lines.add(board.getExitA().coordinate().row() + " "
                + board.getExitA().coordinate().col() + " "
                + board.getExitB().coordinate().row() + " "
                + board.getExitB().coordinate().col());

        for (final Vehicle v : board.getAllVehicles()) {
            lines.add(v.getId() + " " + v.getOrientation() + " " + v.getLength()
                    + " " + v.getHead().row() + " " + v.getHead().col());
        }

        if (targetPath.getParent() != null) {
            Files.createDirectories(targetPath.getParent());
        }
        Files.write(targetPath, lines);
    }
}