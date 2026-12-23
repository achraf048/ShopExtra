package console;

import java.util.Scanner;

public class ConsoleUtils {

    private static final Scanner scanner = new Scanner(System.in);

    private ConsoleUtils() {}

    public static void afficherTitre(String titre) {
        System.out.println();
        System.out.println("===== " + titre + " =====");
    }

    public static void afficherSeparateur() {
        System.out.println("----------------------------------------");
    }

    public static void pause() {
        System.out.print("Appuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }

    public static String lireChaine(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public static String lireChaineObligatoire(String message) {
        while (true) {
            String valeur = lireChaine(message);
            if (!valeur.isEmpty()) {
                return valeur;
            }
            System.out.println("Ce champ est obligatoire.");
        }
    }

    public static int lireEntier(String message) {
        while (true) {
            try {
                return Integer.parseInt(lireChaine(message));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier valide.");
            }
        }
    }

    public static int lireEntierPositif(String message) {
        while (true) {
            int valeur = lireEntier(message);
            if (valeur > 0) return valeur;
            System.out.println("La valeur doit être strictement positive.");
        }
    }

    public static long lireLong(String message) {
        while (true) {
            try {
                return Long.parseLong(lireChaine(message));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un identifiant valide.");
            }
        }
    }

    public static double lireDouble(String message) {
        while (true) {
            try {
                return Double.parseDouble(lireChaine(message).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre décimal valide.");
            }
        }
    }

    public static double lireDoublePositif(String message) {
        while (true) {
            double valeur = lireDouble(message);
            if (valeur >= 0) return valeur;
            System.out.println("La valeur ne peut pas être négative.");
        }
    }
}