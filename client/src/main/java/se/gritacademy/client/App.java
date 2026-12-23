package se.gritacademy.client;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

import tools.jackson.core.JacksonException;

/**
 * Startpunkt för klienten.
 *
 * <p>Starta med {@code ./mvnw -q exec:java} (servern på http://localhost:8080) eller
 * ange en annan adress som första argument:
 * {@code ./mvnw -q exec:java -Dexec.args="http://localhost:9090"}.</p>
 */
public class App {

    static final String DEFAULT_BASE_URL = "http://localhost:8080";

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : DEFAULT_BASE_URL;
        AdApi api = new HttpAdApi(baseUrl);

        try (Scanner input = new Scanner(System.in)) {
            runMenu(api, input);
        } catch (NoSuchElementException e) {
            System.out.println("Inmatningen avslutades.");
        }
    }

    private static void runMenu(AdApi api, Scanner input) {
        while (true) {
            System.out.println("""

                    Fulköpings Köp och Sälj
                    1. Lista alla annonser
                    2. Visa annons
                    3. Skapa annons
                    4. Ändra pris
                    5. Radera annons
                    0. Avsluta
                    """);

            try {
                switch (read(input, "Välj: ").strip()) {
                    case "1" -> listAds(api);
                    case "2" -> showAd(api, readId(input));
                    case "3" -> createAd(api, input);
                    case "4" -> updatePrice(api, input);
                    case "5" -> deleteAd(api, readId(input));
                    case "0" -> { return; }
                    default -> System.out.println("Ogiltigt menyval. Välj 0–5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ogiltig inmatning. Ange ett heltal inom tillåtet intervall.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            } catch (JacksonException e) {
                System.out.println("Kunde inte läsa eller skriva JSON för annonsen.");
            }
        }
    }

    private static void listAds(AdApi api) {
        List<Ad> ads = api.listAds();
        if (ads.isEmpty()) {
            System.out.println("Det finns inga annonser.");
            return;
        }
        for (Ad ad : ads) {
            System.out.printf("%d: %s – %d kr%n", ad.id(), ad.subject(), ad.price());
        }
    }

    private static void showAd(AdApi api, long id) {
        api.getAd(id).ifPresentOrElse(ad -> {
            System.out.println("Id: " + ad.id());
            System.out.println("Rubrik: " + ad.subject());
            System.out.println("Beskrivning: " + displayValue(ad.description()));
            System.out.println("Pris: " + ad.price() + " kr");
            System.out.println("Säljare: " + ad.seller().name());
            System.out.println("E-post: " + displayValue(ad.seller().email()));
            System.out.println("Telefon: " + displayValue(ad.seller().phone()));
        }, () -> System.out.println("Annonsen finns inte."));
    }

    private static void createAd(AdApi api, Scanner input) {
        String subject = read(input, "Rubrik: ").strip();
        String description = read(input, "Beskrivning: ");
        int price = readPrice(input, "Pris i hela kronor: ");
        String name = read(input, "Säljarens namn: ").strip();
        String email = read(input, "E-post: ").strip();
        String phone = read(input, "Telefon: ").strip();

        Seller seller = new Seller(name, nullIfEmpty(email), nullIfEmpty(phone));
        Ad created = api.createAd(new NewAd(subject, description, price, seller, null));
        System.out.println("Annonsen skapades med id " + created.id() + ".");
    }

    private static void updatePrice(AdApi api, Scanner input) {
        long id = readId(input);
        int price = readPrice(input, "Nytt pris i hela kronor: ");
        System.out.println(api.updatePrice(id, price, null)
                ? "Priset uppdaterades."
                : "Annonsen finns inte eller fick inte ändras.");
    }

    private static void deleteAd(AdApi api, long id) {
        System.out.println(api.deleteAd(id)
                ? "Annonsen raderades."
                : "Annonsen finns inte eller fick inte raderas.");
    }

    private static long readId(Scanner input) {
        return Long.parseLong(read(input, "Annons-id: ").strip());
    }

    private static int readPrice(Scanner input, String prompt) {
        int price = Integer.parseInt(read(input, prompt).strip());
        if (price < 0) {
            throw new IllegalArgumentException("Priset måste vara minst 0 kr.");
        }
        return price;
    }

    private static String read(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine();
    }

    private static String nullIfEmpty(String value) {
        return value.isEmpty() ? null : value;
    }

    private static String displayValue(String value) {
        return value == null || value.isBlank() ? "–" : value;
    }
}
