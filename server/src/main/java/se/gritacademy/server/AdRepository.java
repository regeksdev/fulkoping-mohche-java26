package se.gritacademy.server;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class AdRepository {

    //Minneslagring, lol
    private final Map<Long, Ad> ads = new ConcurrentHashMap<>();
    //Incrementer för id't
    private final AtomicLong lastId = new AtomicLong();

    //Returnerar en Arraylist med all Ads objekt (k, v) map
    public List<Ad> findAll() {
        return new ArrayList<>(ads.values());
    }

    //Hitta en ad med hjälp av id (key)
    public Optional<Ad> findById(long id) {
        return Optional.ofNullable(ads.get(id));
    }

    //Sparar en ny ad för POST request
    public Ad saveNew(AdRequest request) {
        //incrementerar atomic idt efter varje ny annons, så man inte råkar få samma id
        //Startar på 0
        long id = lastId.incrementAndGet();

        Ad ad = new Ad(
                id,
                request.subject(),
                request.description(),
                request.price(),
                request.seller()
        );

        // lägg till ad med id i ads och samt returnerar vår ad objekt ifall den behövs
        ads.put(id, ad);
        return ad;
    }

    public Optional<Ad> update(long id, AdRequest request) {
        Ad updatedAd = ads.computeIfPresent(id, (existingId, oldAd) ->
                new Ad(
                        existingId,
                        request.subject(),
                        request.description(),
                        request.price(),
                        request.seller()
                )
        );

        return Optional.ofNullable(updatedAd);
    }

    public boolean deleteById(long id) {
        return ads.remove(id) != null;
    }

}
