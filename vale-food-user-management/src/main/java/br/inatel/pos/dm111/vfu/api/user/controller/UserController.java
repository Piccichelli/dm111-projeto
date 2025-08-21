package br.inatel.pos.dm111.vfu.api.user.controller;

import br.inatel.pos.dm111.vfu.api.core.ApiException;
import br.inatel.pos.dm111.vfu.api.core.AppError;
import br.inatel.pos.dm111.vfu.api.user.UserRequest;
import br.inatel.pos.dm111.vfu.api.user.UserResponse;
import br.inatel.pos.dm111.vfu.api.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ValidationUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/valefood/users")
public class UserController {

    private final Logger log = LoggerFactory.getLogger(UserController.class);

    private UserRequestValidator validator;
    private UserService service;

    public UserController(UserRequestValidator validator, UserService service) {
        this.validator = validator;
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() throws ApiException {
        log.debug("List all users");

        var users = service.getAllUsers();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(users);
    }

    @GetMapping(value = "/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("userId") String id) throws ApiException {
        log.debug("Received request to list an user by id: {}", id);
        var user = service.getUserById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(user);
    }

    @GetMapping("/promotion/{userId}")
    public ResponseEntity<List<PromotionResponse>> getPromtionsForMe(@PathVariable("userId") String id) throws ApiException {
        log.debug("Received request to list preferred promotions by user: id {}", id);
        var promotions = service.getPromotionsForSpecificUser(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(promotions);
    }

    @PostMapping()
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request, BindingResult bindingResult) throws ApiException {
        log.debug("Received request to create an user...");

        validateUserRequest(bindingResult, request);

        var response = service.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping(value = "/{userId}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable("userId") String id, @RequestBody UserRequest request, BindingResult bindingResult) throws ApiException {
        log.debug("Received request to update an user...");

        validateUserRequest(bindingResult, request);

        var response = service.updateUsers(request, id);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping(value = "/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable("userId") String id) throws ApiException {
        log.debug("Received request to delete an user. id: {}", id);

        service.deleteUser(id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }


    //funções auxiliares
    private void validateUserRequest(BindingResult bindingResult, UserRequest request) throws ApiException {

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
