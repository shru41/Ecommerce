package com.ecommerce.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryCheckResponse {
    private Boolean available;
    private List<InsufficientInventoryItem> insufficientItems;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InsufficientInventoryItem {
        private Long productId;
        private Integer requested;
        private Integer available;
    }
}
