package se.gritacademy.client;

import java.util.List;
import java.util.Optional;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;


/**
 * Implementation av {@link AdApi} som anropar servern över HTTP.
 *
 * <p>Klassnamnet och konstruktorn är givna och får inte ändras. Använd
 * java.net.http.HttpClient för anropen och Jackson (ObjectMapper) för JSON.</p>
 */
public class HttpAdApi implements AdApi {

    private final String baseUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final JsonMapper jsonMapper = JsonMapper.builder().build();


    /** @param baseUrl serverns adress, till exempel http://localhost:8080 */
    public HttpAdApi(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public List<Ad> listAds() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/ads"))
                .GET()
                .build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Kunde inte hämta annonser. Servern svarade med HTTP "
                            + response.statusCode());
        }

        return jsonMapper.readValue(response.body(), new TypeReference<List<Ad>>() {});
    }

    @Override
    public List<Ad> listAds(SortOrder order) {
        throw new UnsupportedOperationException("TODO: implementera (VG3)");
    }

    @Override
    public Optional<Ad> getAd(long id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/ads/" + id))
                .GET()
                .build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() == 404) {
            return Optional.empty();
        }

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Kunde inte hämta annonsen. Servern svarade med HTTP "
                            + response.statusCode());
        }

        Ad ad = jsonMapper.readValue(response.body(), Ad.class);
        return Optional.of(ad);
    }

    @Override
    public Ad createAd(NewAd ad) {
        String json = jsonMapper.writeValueAsString(ad);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/ads"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = send(request);

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException("Servern avvisade annonsen: ogiltiga uppgifter.");
        }
        if (response.statusCode() != 201) {
            throw new IllegalStateException(
                    "Kunde inte skapa annonsen. Servern svarade med HTTP "
                            + response.statusCode());
        }

        return jsonMapper.readValue(response.body(), Ad.class);
    }

    @Override
    public boolean updatePrice(long id, int price, String pin) {
        Optional<Ad> existingAd = getAd(id);
        if (existingAd.isEmpty()) {
            return false;
        }

        Ad current = existingAd.get();
        Ad updated = new Ad(
                current.id(),
                current.subject(),
                current.description(),
                price,
                current.seller()
        );

        String json = jsonMapper.writeValueAsString(updated);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/ads/" + id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        int status = send(request).statusCode();
        return switch (status) {
            case 200 -> true;
            case 403, 404 -> false;
            case 400 -> throw new IllegalArgumentException(
                    "Servern avvisade uppdateringen: ogiltiga annonsuppgifter.");
            default -> throw new IllegalStateException(
                    "Kunde inte ändra priset. Servern svarade med HTTP " + status);
        };
    }


    @Override
    public boolean deleteAd(long id) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/ads/" + id))
                .DELETE()
                .build();

        int status = send(request).statusCode();
        return switch (status) {
            case 204 -> true;
            case 403, 404 -> false;
            default -> throw new IllegalStateException(
                    "Kunde inte radera annonsen. Servern svarade med HTTP " + status);
        };
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException("Kunde inte kommunicera med servern.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Anropet till servern avbröts.", e);
        }
    }


}
