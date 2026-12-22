package se.gritacademy.server;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AdRepository {

    private final Map<Long, Ad> ads = new ConcurrentHashMap<>();

    public List<Ad> findAll() {
        return new ArrayList<>(ads.values());
    }
}
