package br.inatel.pos.dm111.vfr.api.restaurant.controller;

import br.inatel.pos.dm111.vfr.api.core.ApiException;
import br.inatel.pos.dm111.vfr.api.core.AppError;
import br.inatel.pos.dm111.vfr.api.restaurant.RestaurantRequest;
import br.inatel.pos.dm111.vfr.api.restaurant.RestaurantResponse;
import br.inatel.pos.dm111.vfr.api.restaurant.service.RestaurantService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ValidationUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("valefood/restaurants")
public class RestaurantController {
    private final Logger log = LoggerFactory.getLogger(RestaurantController.class);

    private final RestaurantRequestValidator validator;
    private final RestaurantService service;

    public RestaurantController(RestaurantRequestValidator validator, RestaurantService service) {
        this.validator = validator;
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() throws ApiException {
        log.debug("Received request to list all restaurants.");

        var response = service.searchAllRestaurants();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping(value = "/{restaurantId}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable("restaurantId") String id) throws ApiException {
        log.debug("Received request to list a restaurant by id: {}", id);
        var restaurant = service.getRestaurantById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(restaurant);
    }

    @PostMapping()
    public ResponseEntity<RestaurantResponse> createRestaurant(@RequestBody RestaurantRequest request, BindingResult bindingResult) throws ApiException {
        log.debug("Received request to create a restaurant...");

        validateRestaurantRequest(bindingResult, request);

        var response = service.createRestaurant(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping(value = "/{restaurantId}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(@PathVariable("userId") String id, @RequestBody RestaurantRequest request, BindingResult bindingResult) throws ApiException {
        log.debug("Received request to update a restaurant...");

        validateRestaurantRequest(bindingResult, request);

        var response = service.updateRestaurant(request, id);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping(value = "/{restaurantId}")
    public ResponseEntity<?> deleteRestaurant(@PathVariable("restaurantId") String id) throws ApiException {
        log.debug("Received request to delete a restaurant. id: {}", id);

        service.deleteRestaurant(id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    //funções auxiliares
    private void validateRestaurantRequest(BindingResult bindingResult, RestaurantRequest request) throws ApiException {

        ValidationUtils.invokeValidator(validator, request, bindingResult);

        if(bindingResult.hasErrors()) {
            var errors = bindingResult.getFieldErrors()
                    .stream()
                    .map(fe -> new AppError(fe.getCode(), fe.getDefaultMessage()))
                    .toList();

            throw new ApiException(HttpStatus.BAD_REQUEST, errors);

        }
    }
}
