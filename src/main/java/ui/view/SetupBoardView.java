package ui.view;

import config.GameConstant;
import facade.GameProcessingFacade;
import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import domain.model.Checkerboard;
import domain.enums.Direction;
import domain.model.Player;
import domain.enums.ShipType;
import util.ParseUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import static util.ConsoleUtil.*;

@RequiredArgsConstructor(onConstructor_ = @Inject)
@Component
public class SetupBoardView {

    private final GameProcessingFacade gameProcessingFacade;
    private final BoardView boardView;

    public void setupBoard(Player myPlayer, Scanner input) {
        Checkerboard emptyBoard = new Checkerboard();
        System.out.println("""
                Выберите режим расстановки:
                1. Ручная расстановка;
                2. Автоматическая расстановка.""");

        String choice = input.nextLine();
        switch (choice) {
            case "1":
                setupBoardManual(myPlayer, emptyBoard, input);
                break;
            case "2":
                gameProcessingFacade.placeAutoShips(myPlayer.getCheckerboard());
                clearConsole();
                boardView.printBoard(myPlayer.getCheckerboard().getBoard(), emptyBoard.getBoard(), myPlayer.getUsername(), "Opponent");
                break;
            default:
                System.out.println("Неверный ввод!");
                setupBoard(myPlayer, input);
                break;
        }
    }

    private void setupBoardManual(Player myPlayer, Checkerboard opponentBoard, Scanner input) {
        Map<ShipType, Integer> remainingShips = new HashMap<>(GameConstant.INITIAL_SHIP_COUNT);

        do {
            clearConsole();
            boardView.printBoard(myPlayer.getCheckerboard().getBoard(),opponentBoard.getBoard(), myPlayer.getUsername(),"Opponent");
            printRemainingShipsStatus(remainingShips);

            System.out.println("Введите команду формата: БУКВА ЧИСЛО НАПРАВЛЕНИЕ ТИП КОРАБЛЯ (A 1 H SIX_CELL)");

            String command = input.nextLine().trim().toUpperCase();
            System.out.println(command);

            if(command.split("\\s+").length < 4) {
                System.out.println("Неверный формат ввода!");
                waitBeforeContinue();
            }

            int[] coords = ParseUtil.parseCoordinates(command);
            Direction direction = ParseUtil.parseDirection(command);

            Integer requestedSize;
            try {
                requestedSize = Integer.parseInt(command.split("\\s+")[3]);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Размер корабля должен быть числом от 1 до 6.");
                waitBeforeContinue();
                continue;
            }

            ShipType requestedType = ParseUtil.parseShipType(requestedSize);
            if (requestedType == null) {
                System.out.println("Ошибка: Неверный размер корабля. Допустимые размеры: 1, 2, 3, 4, 5, 6.");
                waitBeforeContinue();
                continue;
            }

            if (remainingShips.getOrDefault(requestedType, 0) <= 0) {
                System.out.println("Ошибка: Корабли размера " + requestedSize + " уже закончились!");
                waitBeforeContinue();
                continue;
            }

            boolean isComplete = gameProcessingFacade.placeManualShips(myPlayer.getCheckerboard(), coords[0], coords[1], requestedSize, direction);

            if (coords != null && direction != null && isComplete) {

                remainingShips.put(requestedType, remainingShips.get(requestedType) - 1);
                System.out.println("Корабль успешно размещен!");
                waitBeforeContinue();
            } else {
                System.out.println("Ошибка: Некорректная позиция, выход за границы поля или пересечение с другим кораблем/границей!");
                waitForEnter(input);
            }


        } while(remainingShips.values().stream().mapToInt(Integer::intValue).sum() > 0);

        clearConsole();
        boardView.printBoard(myPlayer.getCheckerboard().getBoard(),opponentBoard.getBoard(), myPlayer.getUsername(),"Opponent");
        System.out.println("Все корабли успешно расставлены!");
        waitBeforeContinue();
    }

    private void printRemainingShipsStatus(Map<ShipType, Integer> remainingShips) {
        System.out.println("\n--- Осталось расставить ---");
        remainingShips.entrySet().stream()
                .sorted(Map.Entry.<ShipType, Integer>comparingByKey().reversed())
                .forEach(entry -> {
                    int size = GameConstant.INITIAL_SHIP_SIZE.get(entry.getKey());
                    int count = entry.getValue();
                    if (count > 0) {
                        System.out.printf("Размер %d: %d шт.%n", size, count);
                    }
                });
        System.out.println("---------------------------");
    }
}
