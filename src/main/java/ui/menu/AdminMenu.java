package ui.menu;

import ioc.annotiation.Component;
import ioc.annotiation.Inject;
import lombok.RequiredArgsConstructor;
import domain.model.GameRecord;
import domain.model.TurnAction;
import service.LogGameService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

@RequiredArgsConstructor(onConstructor_ = @Inject)
@Component
public class AdminMenu {

    private final LogGameService logGameService;

    public void init(Scanner input) {
        while (true) {
            System.out.println("""
                    
                    === Admin mode ===
                    1. Show saved games
                    2. Show game details
                    3. Show statistics
                    4. Delete game
                    0. Back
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
                    System.out.println("Unknown admin command.");
            }
        }
    }

    private void printGames() {
        List<GameRecord> records = logGameService.findAll();
        if (records.isEmpty()) {
            System.out.println("No saved games.");
            return;
        }

        records.forEach(record -> System.out.printf(
                "%s | %s | %s vs %s | winner: %s | ended: %s%n",
                record.getId(),
                record.getMode(),
                record.getPlayer1Name(),
                record.getPlayer2Name(),
                record.getWinnerName(),
                record.getEndTime()
        ));
    }

    private void printGameDetails(Scanner input) {
        System.out.print("Game id: ");
        GameRecord record = logGameService.findById(input.nextLine().trim());
        if (record == null) {
            System.out.println("Game not found.");
            return;
        }

        System.out.printf("%s vs %s%n", record.getPlayer1Name(), record.getPlayer2Name());
        System.out.printf("Mode: %s, winner: %s%n", record.getMode(), record.getWinnerName());
        System.out.printf("Started: %s, ended: %s%n", record.getStartTime(), record.getEndTime());
        System.out.println("Moves:");
        for (TurnAction move : record.getMoveHistory()) {
            char col = (char) ('A' + move.getX());
            System.out.printf("%s -> %c %d: %s at %s%n",
                    move.getPlayerName(),
                    col,
                    move.getY() + 1,
                    move.getResult(),
                    move.getTimestamp());
        }
    }

    private void printStatistics() {
        List<GameRecord> records = logGameService.findAll();
        System.out.println("Total games: " + records.size());
        if (records.isEmpty()) {
            return;
        }

        Map<String, Long> winsByPlayer = records.stream()
                .filter(record -> record.getWinnerName() != null)
                .collect(Collectors.groupingBy(GameRecord::getWinnerName, Collectors.counting()));

        winsByPlayer.forEach((player, wins) -> System.out.printf("%s wins: %d%n", player, wins));
    }

    private void deleteGame(Scanner input) {
        System.out.print("Game id: ");
        boolean deleted = logGameService.delete(input.nextLine().trim());
        System.out.println(deleted ? "Game deleted." : "Game not found.");
    }
}
