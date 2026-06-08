package ui;

import config.GameConstant;
import model.*;
import service.GameService;
import service.PlacementService;

import java.util.Map;
import java.util.Scanner;

import static util.RenderGameUtil.clearConsole;
import static util.RenderGameUtil.printBoard;

public class GameMenu {
    private final Scanner input = new Scanner(System.in);
    private final GameService gameService = new GameService();
    private final PlacementService placementService = new PlacementService();
    public void initializeGame(Player myPlayer, Player enemyPlayer) {

        boolean isRunning = true;
        printBoard(myPlayer.getCheckerboard(),enemyPlayer.getCheckerboard(),myPlayer.getUsername(),enemyPlayer.getUsername());
        setupBoard(myPlayer, enemyPlayer);
        while(isRunning) {

        }
    }

    private void setupBoard(Player myPlayer, Player enemyPlayer){
        System.out.println("Выберите режим расстановки:\n" +
                "1. Ручная расстановка;" +
                "2. Автоматическая расстановка.");
        String choice = input.nextLine();
        switch (choice) {
            case "1":
                System.out.println("Введите команду формата: БУКВА ЧИСЛО НАПРАВЛЕНИЕ (А 1 H)");
                GameConstant.INITIAL_SHIP_COUNT.entrySet().stream()
                        .sorted(Map.Entry.<ShipType, Integer>comparingByKey().reversed())
                        .forEach(entry -> {
                            int shipSize = GameConstant.INITIAL_SHIP_SIZE.get(entry.getKey());
                            int shipCount = entry.getValue();
                            for (int i = 0; i < entry.getValue(); i++) {
                                boolean placed = false;
                                while (!placed) {
                                    clearConsole();
                                    printBoard(myPlayer.getCheckerboard(), enemyPlayer.getCheckerboard(), myPlayer.getUsername(), enemyPlayer.getUsername());
                                    System.out.printf("Разместите корабль длиной %d (осталось %d): ", shipSize, entry.getValue() - i);
                                    String cmd  = input.nextLine().trim().toUpperCase();
                                    int[] coords = parseCoordinates(cmd);
                                    Direction dir = parseDirection(cmd);
                                    try {
                                        if (coords != null && dir != null) {
                                            if (placementService.placeShipsManual(myPlayer.getCheckerboard(), coords[0], coords[1], shipSize, dir)) {
                                                placed = true;
                                            } else {
                                                System.out.println("Ошибка: некорректная позиция или пересечение!");
                                                Thread.sleep(1000);
                                            }
                                        } else {
                                            System.out.println("Ошибка формата ввода!");
                                        }
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }

                                }
                            }
                        });
                case "2":
                    placementService.placeShipsAuto(myPlayer.getCheckerboard());
                    clearConsole();
                    System.out.println("ABOBA");
                    printBoard(myPlayer.getCheckerboard(), enemyPlayer.getCheckerboard(), myPlayer.getUsername(), enemyPlayer.getUsername());
            }
    }

    public int[] parseCoordinates(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length >= 2) {
            int col = parts[0].charAt(0) - 'A'; // A=0, B=1 ... P=15
            int row = Integer.parseInt(parts[1]) - 1; // 1=0, 2=1 ... 16=15
            if (row >= 0 && row < 16 && col >= 0 && col < 16) {
                return new int[]{row, col};
            }
        }
        return null; // Ошибка парсинга
    }

    public Direction parseDirection(String input) {
        String[] parts = input.split("\\s+");
        if (parts.length >= 3) {
            if (parts[2].equals("H") || parts[2].equals("Г")) return Direction.HORIZONTAL;
            if (parts[2].equals("V") || parts[2].equals("В")) return Direction.VERTICAL;
        }
        return null;
    }
}
