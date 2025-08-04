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
public class PurchaseHistoryResponseDTO {
    
    private Long id;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal totalPrice;
    private LocalDateTime purchaseDate;
    private String notes;
    private LocalDateTime createdAt;
    private UserResponseDTO user;
    private ProductResponseDTO product;
    private StoreResponseDTO store;
}