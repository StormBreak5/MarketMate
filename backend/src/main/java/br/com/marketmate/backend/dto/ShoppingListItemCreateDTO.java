package br.com.marketmate.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingListItemCreateDTO {
    
    @NotNull(message = "ID do produto é obrigatório")
    private Long productId;
    
    @NotNull(message = "Quantidade é obrigatória")
    @Positive(message = "Quantidade deve ser maior que zero")
    private BigDecimal quantity;
    
    @Positive(message = "Preço estimado deve ser maior que zero")
    private BigDecimal estimatedPrice;
    
    @Size(max = 1000, message = "Observações devem ter no máximo 1000 caracteres")
    private String notes;
    
    @Min(value = 1, message = "Prioridade mínima é 1")
    @Max(value = 3, message = "Prioridade máxima é 3")
    private Integer priorityLevel = 1;
    
    private Long storeId;
}