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

        try {
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Kunde inte hämta annonser. Servern svarade med HTTP "
                                + response.statusCode());
            }

            return jsonMapper.readValue(response.body(), new TypeReference<List<Ad>>() {});
        } catch (IOException e) {
            throw new IllegalStateException("Kunde inte kommunicera med servern.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Anropet till servern avbröts.", e);
        }
    }

    @Override
    public List<Ad> listAds(SortOrder order) {
        throw new UnsupportedOperationException("TODO: implementera (VG3)");
    }

    @Override
    public Optional<Ad> getAd(long id) {
        throw new UnsupportedOperationException("TODO: implementera");
    }

    @Override
    public Ad createAd(NewAd ad) {
        throw new UnsupportedOperationException("TODO: implementera");
    }

    @Override
    public boolean updatePrice(long id, int price, String pin) {
        throw new UnsupportedOperationException("TODO: implementera");
    }

    @Override
    public boolean deleteAd(long id, String pin) {
        throw new UnsupportedOperationException("TODO: implementera");
    }
}
