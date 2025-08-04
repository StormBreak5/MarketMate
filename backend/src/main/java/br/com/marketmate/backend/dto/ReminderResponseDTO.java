package br.com.marketmate.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReminderResponseDTO {
    
    private Long id;
    private String title;
    private String description;
    private LocalDateTime reminderDate;
    private Integer daysInterval;
    private Boolean isRecurring;
    private Boolean isActive;
    private Boolean isCompleted;
    private LocalDateTime completedAt;
    private LocalDateTime nextReminderDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserResponseDTO user;
    private ProductResponseDTO product;
}