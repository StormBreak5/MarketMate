package br.com.marketmate.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReminderCreateDTO {
    
    @NotBlank(message = "Título é obrigatório")
    @Size(max = 100, message = "Título deve ter no máximo 100 caracteres")
    private String title;
    
    @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
    private String description;
    
    @NotNull(message = "Data do lembrete é obrigatória")
    private LocalDateTime reminderDate;
    
    @Positive(message = "Intervalo de dias deve ser maior que zero")
    private Integer daysInterval;
    
    private Boolean isRecurring = false;
    
    private Long productId;
}