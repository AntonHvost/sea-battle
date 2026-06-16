package ui.menu;

import domain.enums.CellAction;
import domain.model.Checkerboard;
import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import domain.model.GameRecord;
import domain.model.TurnAction;
import service.LogGameService;
import ui.view.BoardView;
import ui.view.ConsoleGameView;
import util.ConsoleUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

@RequiredArgsConstructor(onConstructor_ = @Inject)
@Component
public class AdminMenu {

    private final LogGameService logGameService;
    private final BoardView boardView;

    public void init(Scanner input) {
        while (true) {
            System.out.println("""
                    
                    === Меню админа ===
                    1. Посмотреть сохранённые игры
                    2. Посмотреть детали игры
                    3. Посмотреть статистику
                    4. Удалить игру
                    0. Назад
                    """);

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1":
                    printGames();
                    break;
                case "2":
                    printGameDetails(input);
                    break;
                case "3":
                    printStatistics();
                    break;
                case "4":
                    deleteGame(input);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    private void printGames() {
        List<GameRecord> records = logGameService.findAll();
        if (records.isEmpty()) {
            System.out.println("Сохранённые игры отсутствуют.");
            return;
        }

        records.forEach(record -> System.out.printf(
                "%s | %s | %s vs %s | победитель: %s | окончание: %s%n",
                record.getId(),
                record.getMode(),
                record.getPlayer1Name(),
                record.getPlayer2Name(),
                record.getWinnerName(),
                record.getEndTime()
        ));
    }

    private void printGameDetails(Scanner input) {
        System.out.println("Выберите номер игры из списка: ");
        List<GameRecord> records = logGameService.findAll();
        int i = 1;

        for (GameRecord record : records) {
            System.out.println(i++ + ": " + record.getId());
        }
        GameRecord record = logGameService.findById(records.get(Integer.parseInt(input.nextLine().trim())-1).getId());
        if (record == null) {
            System.out.println("Игра не найдена!");
            return;
        }
        System.out.printf("%s vs %s%n", record.getPlayer1Name(), record.getPlayer2Name());
        System.out.printf("Режим игры: %s, Победитель: %s%n", record.getMode(), record.getWinnerName());
        System.out.printf("Начало: %s, Конец: %s%n", record.getStartTime(), record.getEndTime());
        /*while (true) {
            System.out.println("Хотите посмотреть запись игры?: Да/Нет");

            String choice = input.nextLine().trim();

            if (choice.equalsIgnoreCase("да")) {
                System.out.println("Введено: '" + choice + "'");
                printRecordGame(input, record);
                break;
            } else if (choice.equalsIgnoreCase("нет")) {
                break;
            } else {
                System.out.println("Неккоректное значение!");
                continue;
            }
        }*/
    }

    private void printRecordGame(Scanner input, GameRecord record) {
        List<TurnAction> moves = record.getMoveHistory();

        CellAction[][] player1Board = record.getPlayer1Board();
        CellAction[][] player2Board = record.getPlayer2Board();

        String player1Name = record.getPlayer1Name();
        String player2Name = record.getPlayer2Name();

        int step = 0;

        if (moves.isEmpty()) {
            throw new RuntimeException("Некорректная подгрузка игры");
        }

        while (true) {
            List<TurnAction> moveHistoryCopy = new ArrayList<>(moves);
            ConsoleUtil.clearConsole();
            boardView.printBoard(player1Board, player2Board, player1Name, player2Name);
            System.out.println("================================================================================");
            System.out.println("Доступные команды: next<кол-во> - следующий ход, back<кол-во> - предыдущий ход");
            System.out.println("show/hide<ник> - скрыть доску игрока, exit - выйти");
            System.out.println("================================================================================");

            String command = input.nextLine().trim();

            if (command.equalsIgnoreCase("exit")) {
                return;
            }

            if (command.startsWith("next")) {

                int count = parseCount(command);

                for (int i = 0;
                     i < count && step < moves.size();
                     i++) {

                    TurnAction move = moves.get(step);
                    applyMove(
                            move,
                            player1Board,
                            player2Board,
                            player1Name,
                            player2Name
                    );

                    System.out.printf(
                            "%s -> (%d,%d) : %s%n",
                            move.getPlayerName(),
                            move.getX(),
                            move.getY(),
                            move.getResult()
                    );

                    step++;
                }

                if (step >= moves.size()) {
                    System.out.println("Конец игры.");
                }
                continue;
            }

            if (command.startsWith("back")) {

                int count = parseCount(command);

                step = Math.max(0, step - count);

                player1Board = copyBoard(record.getPlayer1Board());

                player2Board = copyBoard(record.getPlayer2Board());

                for (int i = 0; i < step; i++) {
                    applyMove(
                            moves.get(i),
                            player1Board,
                            player2Board,
                            player1Name,
                            player2Name
                    );
                }

                continue;
            }
            System.out.println("Неизвестная команда.");
        }

    }

    private void applyMove(
            TurnAction move,
            CellAction[][] player1Board,
            CellAction[][] player2Board,
            String player1Name,
            String player2Name
    ) {

        int x = move.getX();
        int y = move.getY();

        if (player1Name.equals(move.getPlayerName())) {
            player2Board[x][y] = move.getResult();
        } else if (player2Name.equals(move.getPlayerName())) {
            player1Board[x][y] = move.getResult();
        }
    }

    private int parseCount(String command) {

        String[] parts = command.split("\\s+");

        if (parts.length < 2) {
            return 1;
        }

        try {
            return Math.max(
                    1,
                    Integer.parseInt(parts[1])
            );
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private CellAction[][] copyBoard(
            CellAction[][] board
    ) {

        CellAction[][] copy =
                new CellAction[board.length][];

        for (int i = 0; i < board.length; i++) {

            copy[i] =
                    new CellAction[board[i].length];

            System.arraycopy(
                    board[i],
                    0,
                    copy[i],
                    0,
                    board[i].length
            );
        }

        return copy;
    }

    private void printStatistics() {
        List<GameRecord> records = logGameService.findAll();
        System.out.println("Итоговое количество игр: " + records.size());
        if (records.isEmpty()) {
            return;
        }

        Map<String, Long> winsByPlayer = records.stream()
                .filter(record -> record.getWinnerName() != null)
                .collect(Collectors.groupingBy(GameRecord::getWinnerName, Collectors.counting()));

        winsByPlayer.forEach((player, wins) -> System.out.printf("%s кол-во побед: %d%n", player, wins));
    }

    private void deleteGame(Scanner input) {
        System.out.print("Выберите номер игры из списка: ");
        List<GameRecord> records = logGameService.findAll();
        int i = 0;

        for (GameRecord record : records) {
            System.out.println(i++ + ": " + record.getId());
        }
        boolean deleted = logGameService.delete(input.nextLine().trim());
        System.out.println(deleted ? "Игра удалена." : "Игра не найдена.");
    }
}
