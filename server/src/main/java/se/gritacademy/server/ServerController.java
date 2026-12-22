package se.gritacademy.server;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;



import java.util.List;
import java.net.URI;

@RestController
public class ServerController {

    private final AdRepository repository;

    public ServerController(AdRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/ads")
    public List<Ad> listAds() {
        return repository.findAll();
    }

    @GetMapping("/api/ads/{id}")
    public ResponseEntity<Ad> getAd(@PathVariable("id") long id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @PostMapping("/api/ads")
    public ResponseEntity<Ad> createAd(@RequestBody AdRequest request) {
        if (!isValidAd(request)) {
            return ResponseEntity.badRequest().build();
        }

        Ad savedAd = repository.saveNew(request);
        URI location = URI.create("/api/ads/" + savedAd.id());

        return ResponseEntity.created(location).body(savedAd);
    }

    @PutMapping("/api/ads/{id}")
    public ResponseEntity<Ad> updateAd(
            @PathVariable("id") long id,
            @RequestBody AdRequest request
    ) {
        if (!isValidAd(request)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.of(repository.update(id, request));
    }

    @DeleteMapping("/api/ads/{id}")
    public ResponseEntity<Void> deleteAd(@PathVariable("id") long id) {
        if (repository.deleteById(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }


    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isValidAd(AdRequest request) {
        String subject = request.subject();
        if (isBlank(subject) || subject.length() > 100) {
            return false;
        }

        Integer price = request.price();
        if (price == null || price < 0) {
            return false;
        }

        Seller seller = request.seller();
        if (seller == null || isBlank(seller.name())) {
            return false;
        }

        return !isBlank(seller.email()) || !isBlank(seller.phone());
    }


}
