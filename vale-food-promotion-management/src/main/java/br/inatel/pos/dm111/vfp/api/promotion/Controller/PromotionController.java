package br.inatel.pos.dm111.vfp.api.promotion.Controller;

import br.inatel.pos.dm111.vfp.api.core.ApiException;
import br.inatel.pos.dm111.vfp.api.core.AppError;
import br.inatel.pos.dm111.vfp.api.promotion.PromotionRequest;
import br.inatel.pos.dm111.vfp.api.promotion.PromotionResponse;
import br.inatel.pos.dm111.vfp.api.promotion.Service.PromotionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ValidationUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/valefood/promotions")
public class PromotionController {

    private final Logger log = LoggerFactory.getLogger(PromotionController.class);

    private final PromotionRequestValidator validator;
    private final PromotionService service;

    public PromotionController(PromotionRequestValidator validator, PromotionService service) {
        this.validator = validator;
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PromotionResponse>> getAllUsers() throws ApiException {
        log.debug("List all users");

        var promotions = service.getAllPromotions();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(promotions);
    }

    @GetMapping(value = "/{promotionId}")
    public ResponseEntity<PromotionResponse> getPromotionById(@PathVariable("promotionId") String id) throws ApiException {
        log.debug("Received request to list a promotion by id: {}", id);
        var promotion = service.getPromotionById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(promotion);
    }

    @GetMapping(value = "/category/{category}")
    public ResponseEntity<List<PromotionResponse>> getPromotionByCategory(@PathVariable("category") String category) throws ApiException {
        log.debug("Received request to list promotions by category: {}", category);
        var promotion = service.getPromotionsByCategory(category);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(promotion);
    }

    @PostMapping()
    public ResponseEntity<PromotionResponse> createPromotion(@RequestBody PromotionRequest request, BindingResult bindingResult) throws ApiException {
        log.debug("Received request to create a promotion...");

        validatePromotionRequest(bindingResult, request);

        var response = service.createPromotion(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping(value = "/{promotionId}")
    public ResponseEntity<PromotionResponse> updatePromotion(@PathVariable("promotionId") String id, @RequestBody PromotionRequest request, BindingResult bindingResult) throws ApiException {
        log.debug("Received request to update a promotion...");

        validatePromotionRequest(bindingResult, request);

        var response = service.updatePromotion(request, id);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping(value = "/{promotionId}")
    public ResponseEntity<?> deletePromotion(@PathVariable("promotionId") String id) throws ApiException {
        log.debug("Received request to delete a promotion. id: {}", id);

        service.deletePromotion(id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    //funções auxiliares
    private void validatePromotionRequest(BindingResult bindingResult, PromotionRequest request) throws ApiException {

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
