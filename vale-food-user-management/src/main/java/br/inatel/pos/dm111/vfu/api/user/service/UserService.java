package br.inatel.pos.dm111.vfu.api.user.service;

import br.inatel.pos.dm111.vfu.api.core.ApiException;
import br.inatel.pos.dm111.vfu.api.core.AppErrorCode;
import br.inatel.pos.dm111.vfu.api.PasswordEncryptor;
import br.inatel.pos.dm111.vfu.api.user.UserRequest;
import br.inatel.pos.dm111.vfu.api.user.UserResponse;
import br.inatel.pos.dm111.vfu.api.user.controller.PromotionResponse;
import br.inatel.pos.dm111.vfu.persistance.promotion.Promotion;
import br.inatel.pos.dm111.vfu.persistance.promotion.PromotionRepository;
import br.inatel.pos.dm111.vfu.persistance.user.User;
import br.inatel.pos.dm111.vfu.persistance.user.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository repository;
    private final PromotionRepository promotionRepository;
    private final PasswordEncryptor encryptor;

    public UserService(UserRepository repository, PromotionRepository promotionRepository, PasswordEncryptor encryptor) {
        this.repository = repository;
        this.promotionRepository = promotionRepository;
        this.encryptor = encryptor;
    }

    public UserResponse createUser(UserRequest request) throws ApiException {

        validateUser(request);

        var user = buildUser(request);
        repository.save(user);
        log.info("User was successfully created. Id: {}", user.id());

        return buildUserResponse(user);
    }

    public List<UserResponse> getAllUsers() throws ApiException {

        return retrieveAllUsers().stream().map(this::buildUserResponse).toList();
    }

    public UserResponse getUserById(String id) throws ApiException {

        return retrieveUserById(id)
                .map(this::buildUserResponse)
                .orElseThrow(() -> {
                    log.warn("User was not found. Id: {}", id);
                    return new ApiException(AppErrorCode.USER_NOT_FOUND);
                });

    }

    public void deleteUser(String id) throws ApiException {
        try {
            repository.delete(id);
            log.info("Trying to delete user. id: {}", id);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to delete an user DB. id: {}", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    public UserResponse updateUsers(UserRequest request, String id) throws ApiException {
        //check user by id exist
        var userOpt = retrieveUserById(id);

        if (userOpt.isEmpty()) {
            log.warn("User was not found. Id: {}", id);
            throw new ApiException(AppErrorCode.USER_NOT_FOUND);
        } else {
            var user = userOpt.get();
            if (request.email() != null && !user.email().equals(request.email())) {
                // validate user uniqueness by email
                validateUser(request);
            }
        }

        var user = buildUser(request, id);
        repository.save(user);
        return buildUserResponse(user);
    }

    public List<PromotionResponse> getPromotionsForSpecificUser(String id) throws ApiException {
        var userOpt = retrieveUserById(id);

        if (userOpt.isEmpty()) {
            log.warn("User was not found. Id: {}", id);
            throw new ApiException(AppErrorCode.USER_NOT_FOUND);
        } else {
            var user = userOpt.get();

            return user.preferredCategories().stream()
                    .flatMap(category -> {
                        try {
                            return promotionRepository.getByCategory(category).stream();
                        } catch (ExecutionException | InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .map(this::buildPromotionResponse)
                    .toList();
        }
    }

    //Funções auxiliares
    private User buildUser(UserRequest request) {
        var encryptedPwd = encryptor.encrypt(request.password());
        var userId = UUID.randomUUID().toString();

        return new User(userId, request.name(), request.email(), encryptedPwd, User.UserType.valueOf(request.type()), request.preferredCategories());
    }

    private User buildUser(UserRequest request, String id) {
        var encryptedPwd = encryptor.encrypt(request.password());
        return new User(id, request.name(), request.email(), encryptedPwd, User.UserType.valueOf(request.type()), request.preferredCategories());
    }

    private UserResponse buildUserResponse(User user) {
        return new UserResponse(user.id(), user.name(), user.email(), user.type().name(), user.preferredCategories());
    }

    private PromotionResponse buildPromotionResponse(Promotion promotion) {
        return new PromotionResponse(promotion.id(), promotion.code(), promotion.discountPercentage(), promotion.category(), promotion.restaurantId());
    }

    private void validateUser(UserRequest request) throws ApiException {
        var userOpt = retrieveUserByEmail(request.email());
        if (userOpt.isPresent()) {
            log.warn("Provided email already in use.");
            throw new ApiException(AppErrorCode.CONFLICTED_USER_EMAIL);
        }
    }

    private Optional<User> retrieveUserById(String id) throws ApiException {
        try {
            return repository.getById(id);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to read an user from DB by id {}.", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private Optional<User> retrieveUserByEmail(String email) throws ApiException {
        try {
            return repository.getByEmail(email);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to read an user from DB by email.", e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private List<User> retrieveAllUsers() throws ApiException {
        try {
            return repository.getAll();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Failed to retrieve all users from DB.");
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

}
