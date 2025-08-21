package br.inatel.pos.dm111.vfr.api.restaurant.service;

import br.inatel.pos.dm111.vfr.api.core.ApiException;
import br.inatel.pos.dm111.vfr.api.core.AppErrorCode;
import br.inatel.pos.dm111.vfr.api.restaurant.ProductRequest;
import br.inatel.pos.dm111.vfr.api.restaurant.ProductResponse;
import br.inatel.pos.dm111.vfr.api.restaurant.RestaurantRequest;
import br.inatel.pos.dm111.vfr.api.restaurant.RestaurantResponse;
import br.inatel.pos.dm111.vfr.persistance.restaurant.Product;
import br.inatel.pos.dm111.vfr.persistance.restaurant.Restaurant;
import br.inatel.pos.dm111.vfr.persistance.restaurant.RestaurantRepository;
import br.inatel.pos.dm111.vfr.persistance.user.User;
import br.inatel.pos.dm111.vfr.persistance.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Service
public class RestaurantService {

    private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);
    private final RestaurantRepository repository;
    private final UserRepository userRepository;

    public RestaurantService(RestaurantRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }


    public List<RestaurantResponse> searchAllRestaurants() throws ApiException {
        var restaurants = retrieveAllRestaurants();

        return restaurants.stream()
                .map(this::buildRestaurantResponse)
                .toList();
    }


    public RestaurantResponse getRestaurantById(String id) throws ApiException {
        return retrieveRestaurantById(id)
                .map(this::buildRestaurantResponse)
                .orElseThrow(() -> {
                    log.warn("User was not found. Id: {}", id);
                    return new ApiException(AppErrorCode.RESTAURANT_NOT_FOUND);
                });
    }

    public RestaurantResponse getRestaurantByUserId(String id) throws ApiException {
        return retrieveRestaurantByUserId(id)
                .map(this::buildRestaurantResponse)
                .orElseThrow(() -> {
                    log.warn("User was not found. Id: {}", id);
                    return new ApiException(AppErrorCode.RESTAURANT_NOT_FOUND);
                });
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) throws ApiException {

        validateRestaurant(request);

        String id = UUID.randomUUID().toString();
        var restaurant = buildRestaurant(request, id);
        repository.save(restaurant);

        log.info("Restaurant was successfully created. Id: {}", restaurant.id());
        return buildRestaurantResponse(restaurant);
    }

    public RestaurantResponse updateRestaurant(RestaurantRequest request, String id) throws ApiException {

        //check user by id exist
        var restaurantOpt = retrieveRestaurantById(id);

        if(restaurantOpt.isEmpty()) {
            log.warn("Restaurant was not found. Id: {}", id);
            throw new ApiException(AppErrorCode.USER_NOT_FOUND);
        } else {

            validateRestaurant(request);

            var restaurant = restaurantOpt.get();
            var updatedRestaurant = buildRestaurant(request, restaurant.id());

            repository.save(updatedRestaurant);
            log.info("Restaurant was successfully updated. Id: {}", restaurant.id());

            return buildRestaurantResponse(updatedRestaurant);
        }
    }

    public void deleteRestaurant(String id) throws ApiException {
        try {
            repository.delete(id);
            log.info("Trying to delete restaurant. id: {}", id);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to delete an user DB. id: {}", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    //funções auxiliares

    private RestaurantResponse buildRestaurantResponse(Restaurant restaurant) {
        var products = restaurant.products()
                .stream()
                .map(this::buildProductResponse)
                .toList();

        return new RestaurantResponse(restaurant.id(),
                restaurant.name(),
                restaurant.address(),
                restaurant.userId(),
                restaurant.categories(),
                products);
    }

    private ProductResponse buildProductResponse(Product product) {
        return new ProductResponse(product.id(), product.name(), product.description(), product.category(), product.price());
    }

    private Restaurant buildRestaurant(RestaurantRequest request, String id) {
        var products = request.products()
                .stream()
                .map(this::buildProduct)
                .toList();

        return new Restaurant(id, request.name(), request.address(), request.userId(), request.categories(), products);
    }

    private Product buildProduct(ProductRequest product) {
        String id = UUID.randomUUID().toString();
        return new Product(id, product.name(), product.description(), product.category(), product.price());
    }

    private void validateRestaurant(RestaurantRequest request) throws ApiException {
        var userOpt = retrieveUserById(request.userId());

        if(userOpt.isEmpty()) {
            log.warn("User was not found. Id: {}", request.userId());
            throw new ApiException(AppErrorCode.USER_NOT_FOUND);
        } else {
            var user = userOpt.get();
            if(!User.UserType.RESTAURANT.equals(user.type())) {
                log.info("User provided is not vali for this operation");
                throw new ApiException(AppErrorCode.INVALID_USER_TYPE);
            }
        }

        var restaurantOpt = retrieveRestaurantByName(request.name());

        if(restaurantOpt.isPresent()) {
            log.warn("Provided name already in use.");
            throw new ApiException(AppErrorCode.CONFLICTED_RESTAURANT_NAME);
        }
    }

    private Optional<User> retrieveUserById(String id) throws ApiException {
        try {
            return userRepository.getById(id);
        } catch (InterruptedException | ExecutionException e) {
            log.error("Failed to read an user from DB by id {}.", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private Optional<Restaurant> retrieveRestaurantById(String id) throws ApiException {
        try {
            return repository.getById(id);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to read an restaurant from DB by id {}.", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private Optional<Restaurant> retrieveRestaurantByName(String name) throws ApiException {
        try {
            return repository.getByName(name);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to read an restaurant from DB by name.", e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private Optional<Restaurant> retrieveRestaurantByUserId(String id) throws ApiException {
        try {
            return repository.getByUserId(id);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to read an restaurant from DB by id {}.", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private List<Restaurant> retrieveAllRestaurants() throws ApiException {
        try {
            return repository.getAll();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Failed to retrieve all restaurants from DB.");
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }
}
