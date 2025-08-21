package br.inatel.pos.dm111.vfr.persistance.restaurant;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Profile("teste")
@Component
public class MemoryRestaurantRepositoryImpl implements RestaurantRepository {

    private Map<String, Restaurant> db = new HashMap<>();

    @Override
    public List<Restaurant> getAll() {
        return db.values().stream().toList();
    }

    @Override
    public Optional<Restaurant> getById(String id) {
        return Optional.of(db.get(id));
    }

    @Override
    public Optional<Restaurant> getByName(String name) {
        return db.values().stream()
                .filter(restaurant -> restaurant.name().equals(name))
                .findAny();


    }

    @Override
    public Optional<Restaurant> getByUserId(String id) throws ExecutionException, InterruptedException {
        return db.values().stream()
                .filter(restaurant -> restaurant.userId().equals(id))
                .findAny();
    }

    @Override
    public Restaurant save(Restaurant user) {
        return db.put(user.id(), user);
    }

    @Override
    public void delete(String id) {
        db.values().removeIf(restaurant -> restaurant.id().equals(id));
    }
}
