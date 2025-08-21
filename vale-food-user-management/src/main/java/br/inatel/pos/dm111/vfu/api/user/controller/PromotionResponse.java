package br.inatel.pos.dm111.vfu.api.user.controller;

public record PromotionResponse(String id, String code, float discountPercentage, String category, String restaurantId) {
}
