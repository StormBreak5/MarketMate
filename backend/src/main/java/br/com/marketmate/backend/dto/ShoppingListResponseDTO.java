package br.com.marketmate.backend.dto;

import br.com.marketmate.backend.model.ShoppingList;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingListResponseDTO {
    
    private Long id;
    private String name;
    private String description;
    private ShoppingList.ShoppingListStatus status;
    private BigDecimal estimatedTotal;
    private BigDecimal actualTotal;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserResponseDTO user;
    private List<ShoppingListItemResponseDTO> items;
    private Long totalItems;
    private Long purchasedItems;
}