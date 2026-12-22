package se.gritacademy.server;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ServerController {
    @GetMapping("/api/ads")
    public List<String> listAds() {
        return List.of();
    }

}


