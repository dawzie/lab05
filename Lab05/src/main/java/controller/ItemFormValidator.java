package controller;

import java.util.ArrayList;
import java.util.List;

public class ItemFormValidator {

    public static List<String> validate(String name, String price, String quantity) {
        List<String> errors = new ArrayList<>();

        if (name.trim().isEmpty()) {
            errors.add("Pole „Nazwa” nie może być puste.");
        } else if (name.trim().length() > 100) {
            errors.add("Pole „Nazwa” może mieć maksymalnie 100 znaków.");
        }

        try {
            double value = parsePrice(price);
            if (!Double.isFinite(value) || value <= 0) {
                errors.add("Cena musi być większa od zera.");
            }
        } catch (NumberFormatException ex) {
            errors.add("Cena musi być poprawną liczbą (np. 29.99).");
        }

        try {
            if (Integer.parseInt(quantity.trim()) < 0) {
                errors.add("Ilość nie może być ujemna.");
            }
        } catch (NumberFormatException ex) {
            errors.add("Ilość musi być liczbą całkowitą.");
        }

        return errors;
    }

    public static double parsePrice(String price) {
        return Double.parseDouble(price.trim().replace(',', '.'));
    }
}
