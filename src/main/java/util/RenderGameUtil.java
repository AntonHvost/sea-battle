package util;

import config.GameConstant;
import model.CellAction;
import model.Checkerboard;

import java.util.Scanner;

public class RenderGameUtil {
    public static void clearConsole() {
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

    public static void waitBeforeContinue() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void waitForEnter(Scanner input) {
        System.out.println("\n[Нажмите ENTER для продолжения...]");
        input.nextLine();
    }
}
