package ui;

import model.Checkerboard;
import model.Player;
import model.PlayerType;
import util.StringValidate;

import java.util.Scanner;

public class MainMenu {
    public static void startGame(Scanner input) {
        final GameMenu gameMenu = new GameMenu();
        String username;
        System.out.println("Приветствуем в игре 'Морской бой'");
        username = StringValidate.validateUsername(input);
        Player myPlayer = new Player(username, PlayerType.HUMAN, new Checkerboard());
        Player enemyPlayer;
        System.out.println("Пункты меню:");
        System.out.println("1. Игра с ботом;");
        System.out.println("2. Игра с напарником.");
        String choice = input.nextLine();
        switch (choice) {
            case "1":
                enemyPlayer =  new Player("BOT", PlayerType.BOT, new Checkerboard());
                gameMenu.initializeGame(myPlayer, enemyPlayer, choice);

        }
    }
}
