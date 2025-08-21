package br.inatel.pos.dm111.vfp.api.promotion.Service;

import br.inatel.pos.dm111.vfp.api.core.ApiException;
import br.inatel.pos.dm111.vfp.api.core.AppErrorCode;
import br.inatel.pos.dm111.vfp.api.promotion.PromotionRequest;
import br.inatel.pos.dm111.vfp.api.promotion.PromotionResponse;
import br.inatel.pos.dm111.vfp.persistance.promotion.Promotion;
import br.inatel.pos.dm111.vfp.persistance.promotion.PromotionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Service
public class PromotionService {

    private static final Logger log = LoggerFactory.getLogger(PromotionService.class);
    private final PromotionRepository repository;

    public PromotionService(PromotionRepository repository) {
        this.repository = repository;
    }

    public PromotionResponse createPromotion(PromotionRequest request) {
        String id = UUID.randomUUID().toString();
        var promotion = buildPromotion(request, id);
        repository.save(promotion);

        log.info("Promotion was successfully created. Id: {}", promotion.id());
        return buildPromotionResponse(promotion);
    }

    public List<PromotionResponse> getAllPromotions() throws ApiException {
        return retrieveAllPromotions().stream().map(this::buildPromotionResponse).toList();
    }

    public PromotionResponse getPromotionById(String id) throws ApiException {
        return retrievePromotionById(id)
                .map(this::buildPromotionResponse)
                .orElseThrow(() -> {
                    log.warn("Promotion was not found. Id: {}", id);
                    return new ApiException(AppErrorCode.PROMOTION_NOT_FOUND);
                });
    }

    public List<PromotionResponse> getPromotionsByCategory(String category) throws ApiException {
        return retrievePromotionsByCategory(category).stream().map(this::buildPromotionResponse).toList();
    }

    public PromotionResponse updatePromotion(PromotionRequest request, String id) throws ApiException {
        var promotionOpt = retrievePromotionById(id);

        if(promotionOpt.isEmpty()) {
            log.warn("Promotion was not found. Id: {}", id);
            throw new ApiException(AppErrorCode.PROMOTION_NOT_FOUND);
        } else {

            var promotion = promotionOpt.get();
            var updatedPromotion = buildPromotion(request, promotion.id());

            repository.save(updatedPromotion);
            log.info("Promotion was successfully updated. Id: {}", promotion.id());

            return buildPromotionResponse(updatedPromotion);
        }
    }

    public void deletePromotion(String id) throws ApiException {
        try {
            repository.delete(id);
            log.info("Trying to delete promotion. id: {}", id);
        } catch (ExecutionException | InterruptedException e) {
            log.error("Failed to delete a promotion. id: {}", id, e);
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    //funções auxiliares
    private PromotionResponse buildPromotionResponse(Promotion promotion) {
        return new PromotionResponse(promotion.id(), promotion.code(), promotion.discountPercentage(), promotion.category(), promotion.restaurantId());
    }

    private Promotion buildPromotion(PromotionRequest request, String id) {
        return new Promotion(id, request.code(), request.discountPercentage(), request.category(), request.restaurantId());
    }

    private Optional<Promotion> retrievePromotionById(String id) throws ApiException {
        try {
            return repository.getById(id);
        } catch (InterruptedException | ExecutionException e) {
            log.error("Failed to retrieve all promotions from DB.");
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private List<Promotion> retrievePromotionsByCategory(String category) throws ApiException {
        try {
            return repository.getByCategory(category);
        } catch (InterruptedException | ExecutionException e) {
            log.error("Failed to retrieve all promotions from DB.");
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }

    private List<Promotion> retrieveAllPromotions() throws ApiException {
        try {
            return repository.getAll();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Failed to retrieve all promotions from DB.");
            throw new ApiException(AppErrorCode.INTERNAL_DATABASE_COMMUNICATION_ERROR);
        }
    }
}
