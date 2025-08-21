package br.inatel.pos.dm111.vfp.api.promotion;

public record PromotionResponse(String id, String code, float discountPercentage, String category, String restaurantId) {
}
