package ui;

import config.GameConstant;
import model.Checkerboard;
import model.Player;
import model.PlayerType;
import network.NetworkGameSession;
import service.AdminService;
import util.StringValidate;

import java.util.Scanner;

public class MainMenu {
    public static void startGame(Scanner input) {
        SingleGameMenu gameMenu = new SingleGameMenu();
        NetworkGameSession networkGameSession = new NetworkGameSession();
        AdminService adminService = new AdminService();

        System.out.println("Йо хо-хо! Приветствуем в Морском бое");
        String username = StringValidate.validateUsername(input);

        if(username.toLowerCase().equals(GameConstant.SECRET_WORD.toLowerCase())) {
            adminService.start(input);
        }

        while (true) {
            Player myPlayer = new Player(username, PlayerType.HUMAN, new Checkerboard());

            System.out.println("""
                    Меню:
                    1. Игра с ботом
                    2. Создать игру с оппонентом
                    3. Подключиться к игре с оппонентом
                    0. Exit
                    """);

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1":
                    Player enemyPlayer = new Player("BOT", PlayerType.BOT, new Checkerboard());
                    gameMenu.initializeGame(myPlayer, enemyPlayer);
                    break;
                case "2":
                    networkGameSession.startHost(input, myPlayer);
                    break;
                case "3":
                    networkGameSession.startClient(input, myPlayer);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Unknown menu item.");
            }
        }
    }
}
