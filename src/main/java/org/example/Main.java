package org.example;

import org.example.game.GameController;
import org.example.db.DatabaseManager;
import org.example.db.FileManager;

public class Main {
    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        FileManager fileManager = new FileManager();

        GameController game = new GameController(dbManager, fileManager);

        game.start();
    }
}