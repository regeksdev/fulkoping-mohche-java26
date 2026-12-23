package se.gritacademy.client;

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

        // TODO: Skapa och starta menyn. Menyn ska ha valen
        //   1. Lista alla annonser
        //   2. Visa annons
        //   3. Skapa annons
        //   4. Ändra pris
        //   5. Radera annons
        //   0. Avsluta
        // och bara använda 'api' för att prata med servern.

        System.out.println(api.listAds());
        System.out.println(api.getAd(1));
        System.out.println(api.getAd(999));

        Seller seller = new Seller("Anna", "anna@example.com", null);
        NewAd newAd = new NewAd("Testcykel", "Skapad från Java-klienten", 300, seller, null);

        Ad created = api.createAd(newAd);
        System.out.println("Skapad annons med id: " + created.id());
        System.out.println(api.getAd(created.id()));

        System.out.println("Uppdatera pris från 300 till 250: " + created.id());
        System.out.println(api.updatePrice(created.id(), 250, null));
        System.out.println(api.getAd(created.id()));
        System.out.println(api.updatePrice(999, 250, null));


        long id = created.id();
        System.out.println(api.deleteAd(id)); // true
        System.out.println(api.getAd(id));   // Optional.empty
        System.out.println(api.deleteAd(id)); // false





        //System.out.println("Fulköpings Köp och Sälj – klienten är inte implementerad än (server: " + baseUrl + ")");
    }
}
