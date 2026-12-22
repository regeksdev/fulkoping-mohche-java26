package se.gritacademy.server;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
