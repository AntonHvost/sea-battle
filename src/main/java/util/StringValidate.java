package util;

import java.util.Scanner;

public class StringValidate {
    public static String validateUsername(Scanner scanner) {
        while (true) {
            System.out.println("Введите никнейм:");
            String username = scanner.nextLine().trim();
            if (username.matches("^[A-Za-zа-яА-Я0-9_]{2,15}$")) {
                return username;
            } else {
                System.out.println("Неккоректный ник! Используйте только буквы, цифры и '_'. " +
                        "Длинна ника должна быть в диапазоне от 2 до 15 символов");
            }
        }
    }
}
