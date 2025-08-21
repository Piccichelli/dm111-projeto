package br.inatel.pos.dm111.vfp.api.promotion.Controller;

import br.inatel.pos.dm111.vfp.api.promotion.PromotionRequest;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.ValidationUtils;
import org.springframework.validation.Validator;

@Component
public class PromotionRequestValidator implements Validator {
    @Override
    public boolean supports(Class<?> clazz) {
        return PromotionRequest.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        ValidationUtils.rejectIfEmpty(errors, "discountPercentage", "discountPercentage.empty", "Discount percentage is required!");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "code", "code.empty", "Code is required!");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "category", "category.empty", "Category is required!");
        ValidationUtils.rejectIfEmptyOrWhitespace(errors, "restaurantId", "restaurantId.empty", "Restaurant Id is required!");
    }
}
