package br.com.marketmate.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingListItemResponseDTO {
    
    private Long id;
    private BigDecimal quantity;
    private BigDecimal estimatedPrice;
    private BigDecimal actualPrice;
    private String notes;
    private Boolean isPurchased;
    private LocalDateTime purchasedAt;
    private Integer priorityLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ProductResponseDTO product;
    private StoreResponseDTO store;
}