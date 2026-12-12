package hu.nye.progtech.persistence;

import java.util.List;

public interface HighScoreRepository {
    void initializeSchema();

    void recordWin(String playerName);

    List<HighScoreEntry> findAllOrderedByWinsDesc();
}