import config.GameConstant;
import facade.GameProcessingFacade;
import ioc.DiContainer;
import domain.model.Checkerboard;
import domain.model.Player;
import domain.model.PlayerType;
import service.*;
import ui.menu.AdminMenu;
import ui.menu.MultiGameMenu;
import ui.menu.SingleGameMenu;
import ui.view.BoardView;
import ui.view.ConsoleGameView;
import ui.view.SetupBoardView;
import util.StringValidate;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        DiContainer diContainer = new DiContainer();

        diContainer.loadBeans(Set.of(
                BotService.class,
                PlacementService.class,
                ShootingService.class,
                ReplayService.class,
                LogGameService.class,
                GameProcessingFacade.class,
                SingleGameMenu.class,
                AdminMenu.class,
                SetupBoardView.class,
                BoardView.class,
                ConsoleGameView.class,
                MultiGameMenu.class
        ));

        SingleGameMenu singleGameMenu = diContainer.initBean(SingleGameMenu.class);
        MultiGameMenu multiGameMenu = diContainer.initBean(MultiGameMenu.class);
        AdminMenu adminMenu = diContainer.initBean(AdminMenu.class);

        System.out.println("Йо хо-хо! Приветствуем в Морском бое");
        String username = StringValidate.validateUsername(input);

        if(username.equalsIgnoreCase(GameConstant.SECRET_WORD.toLowerCase())) {
            adminMenu.init(input);
        }

        while (true) {
            Player myPlayer = Player.builder()
                    .username(username)
                    .checkerboard(new Checkerboard())
                    .moveHistory(new ArrayList<>())
                    .build();

            System.out.println("""
                    Меню:
                    1. Игра с ботом
                    2. Создать игру с оппонентом
                    3. Подключиться к игре с оппонентом
                    0. Выход
                    """);

            String choice = input.nextLine().trim();
            switch (choice) {
                case "1":
                    myPlayer.setType(PlayerType.HUMAN);
                    Player enemyPlayer = Player.builder()
                            .username("BOT")
                            .type(PlayerType.BOT)
                            .checkerboard(new Checkerboard())
                            .build();
                    singleGameMenu.startGame(myPlayer, enemyPlayer);
                    break;
                case "2":
                    myPlayer.setType(PlayerType.HUMAN);
                    multiGameMenu.startHost(input,myPlayer);
                    break;
                case "3":
                    multiGameMenu.startClient(input,myPlayer);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Неккоректный пункт меню!");
            }
        }
    }
}
