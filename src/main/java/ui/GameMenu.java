package ui;

import config.GameConstant;
import model.*;
import service.GameService;
import service.PlacementService;

import java.util.Map;
import java.util.Scanner;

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

    private void printBoard(Checkerboard myBoard, Checkerboard enemyBoard, String myNickname, String enemyNickname) {
        System.out.println("================================================================================");
        System.out.printf("  %-25s vs  %-25s%n", myNickname, enemyNickname);
        System.out.println("================================================================================");

        String colHeader = "A B C D E F G H I J K L M N O P";

        System.out.println("   " + colHeader + "       " + colHeader);
        System.out.println(" ".repeat(2) + "-".repeat(32) + "   |   " + "-".repeat(39));

        for (int row = 0; row < GameConstant.BOARD_SIZE; row++) {
            String myRow = boardFormater(row, myBoard, true);
            String rowEnemy = boardFormater(row, enemyBoard, false);

            String rowNumber = String.format("%2d", row + 1);
            System.out.printf("%s %s   |   %s %s%n", rowNumber, myRow, rowNumber, rowEnemy);
        }
        System.out.println("================================================================================");
        System.out.println(" Легенд:  ~ Вода   ■ Корабль   • Мимо   ✖ Попадание/Убит");
        System.out.println("================================================================================");
    }

    private String boardFormater(int rowIndex, Checkerboard board, boolean showShips) {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < GameConstant.BOARD_SIZE; col++) {
            CellAction state = board.getCell(rowIndex, col);
            sb.append(getSymbol(state, showShips) + " ");
        }
        return sb.toString().trim();
    }

    private String getSymbol(CellAction state, boolean showShips) {
        switch (state) {
            case EMPTY:
                return GameConstant.SYMBOL_WATER;
            case HIT:
                return GameConstant.SYMBOL_HIT;
            case MISS:
                return GameConstant.SYMBOL_MISS;
            case SHIP:
                return showShips ? GameConstant.SYMBOL_SHIP : GameConstant.SYMBOL_WATER;
            default:
                return "?";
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
                                            if (placementService.placeShipManual(myPlayer.getCheckerboard(), coords[0], coords[1], shipSize, dir)) {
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

    private static void clearConsole() {
        try {
            if(System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.println("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 20; i++) System.out.println();
        }
    }
}
