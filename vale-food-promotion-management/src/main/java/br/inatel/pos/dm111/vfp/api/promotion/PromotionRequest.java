package br.inatel.pos.dm111.vfp.api.promotion;

public record PromotionRequest(String code, float discountPercentage, String category, String restaurantId) {
}
