import config.GameConstant;
import facade.GameProcessingFacade;
import ioc.DiContainer;
import model.Checkerboard;
import model.Player;
import model.PlayerType;
import network.NetworkGameSession;
import service.*;
import ui.AdminMenu;
import ui.SingleGameMenu;
import ui.assets.BoardView;
import ui.assets.SetupBoardPart;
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
                NetworkGameSession.class,
                SetupBoardPart.class,
                BoardView.class
        ));

        SingleGameMenu gameMenu = diContainer.initBean(SingleGameMenu.class);
        AdminMenu adminMenu = diContainer.initBean(AdminMenu.class);

        NetworkGameSession networkGameSession = diContainer.initBean(NetworkGameSession.class);

        System.out.println("Йо хо-хо! Приветствуем в Морском бое");
        String username = StringValidate.validateUsername(input);

        if(username.toLowerCase().equals(GameConstant.SECRET_WORD.toLowerCase())) {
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
                    gameMenu.initializeGame(myPlayer, enemyPlayer);
                    break;
                case "2":
                    myPlayer.setType(PlayerType.HUMAN);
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
