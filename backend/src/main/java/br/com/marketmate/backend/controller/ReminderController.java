package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.Reminder;
import br.com.marketmate.backend.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReminderController {
    
    private final ReminderService reminderService;
    
    /**
     * Criar lembrete
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<ReminderResponseDTO> createReminder(
            @PathVariable Long userId,
            @Valid @RequestBody ReminderCreateDTO reminderCreateDTO) {
        log.info("Request to create reminder for user ID: {}", userId);
        
        Reminder reminder = new Reminder();
        reminder.setTitle(reminderCreateDTO.getTitle());
        reminder.setDescription(reminderCreateDTO.getDescription());
        reminder.setReminderDate(reminderCreateDTO.getReminderDate());
        reminder.setDaysInterval(reminderCreateDTO.getDaysInterval());
        reminder.setIsRecurring(reminderCreateDTO.getIsRecurring());
        
        try {
            Reminder savedReminder = reminderService.createReminder(userId, reminder, reminderCreateDTO.getProductId());
            ReminderResponseDTO response = convertToResponseDTO(savedReminder);
            
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("Error creating reminder: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Buscar lembrete por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReminderResponseDTO> getReminderById(@PathVariable Long id) {
        log.info("Request to get reminder by ID: {}", id);
        
        return reminderService.findById(id)
            .map(reminder -> ResponseEntity.ok(convertToResponseDTO(reminder)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar lembretes do usuário
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReminderResponseDTO>> getRemindersByUserId(@PathVariable Long userId) {
        log.info("Request to get reminders for user ID: {}", userId);
        
        List<Reminder> reminders = reminderService.findByUserId(userId);
        List<ReminderResponseDTO> response = reminders.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lembretes ativos do usuário
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<ReminderResponseDTO>> getActiveRemindersByUserId(@PathVariable Long userId) {
        log.info("Request to get active reminders for user ID: {}", userId);
        
        List<Reminder> reminders = reminderService.findActiveRemindersByUserId(userId);
        List<ReminderResponseDTO> response = reminders.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lembretes vencidos
     */
    @GetMapping("/due")
    public ResponseEntity<List<ReminderResponseDTO>> getDueReminders() {
        log.info("Request to get due reminders");
        
        List<Reminder> reminders = reminderService.findDueReminders();
        List<ReminderResponseDTO> response = reminders.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lembretes vencidos do usuário
     */
    @GetMapping("/user/{userId}/due")
    public ResponseEntity<List<ReminderResponseDTO>> getDueRemindersByUserId(@PathVariable Long userId) {
        log.info("Request to get due reminders for user ID: {}", userId);
        
        List<Reminder> reminders = reminderService.findDueRemindersByUserId(userId);
        List<ReminderResponseDTO> response = reminders.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lembretes por produto
     */
    @GetMapping("/user/{userId}/product/{productId}")
    public ResponseEntity<List<ReminderResponseDTO>> getActiveRemindersByUserIdAndProductId(
            @PathVariable Long userId, 
            @PathVariable Long productId) {
        log.info("Request to get active reminders for user ID: {} and product ID: {}", userId, productId);
        
        List<Reminder> reminders = reminderService.findActiveRemindersByUserIdAndProductId(userId, productId);
        List<ReminderResponseDTO> response = reminders.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lembretes em um período
     */
    @GetMapping("/user/{userId}/period")
    public ResponseEntity<List<ReminderResponseDTO>> getRemindersByUserIdAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Request to get reminders for user ID: {} between {} and {}", userId, startDate, endDate);
        
        List<Reminder> reminders = reminderService.findRemindersByUserIdAndDateRange(userId, startDate, endDate);
        List<ReminderResponseDTO> response = reminders.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Contar lembretes ativos do usuário
     */
    @GetMapping("/user/{userId}/active/count")
    public ResponseEntity<Long> countActiveRemindersByUserId(@PathVariable Long userId) {
        log.info("Request to count active reminders for user ID: {}", userId);
        
        Long count = reminderService.countActiveRemindersByUserId(userId);
        return ResponseEntity.ok(count);
    }
    
    /**
     * Atualizar lembrete
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReminderResponseDTO> updateReminder(
            @PathVariable Long id, 
            @Valid @RequestBody ReminderUpdateDTO reminderUpdateDTO) {
        log.info("Request to update reminder with ID: {}", id);
        
        try {
            Reminder reminderUpdate = new Reminder();
            reminderUpdate.setTitle(reminderUpdateDTO.getTitle());
            reminderUpdate.setDescription(reminderUpdateDTO.getDescription());
            reminderUpdate.setReminderDate(reminderUpdateDTO.getReminderDate());
            reminderUpdate.setDaysInterval(reminderUpdateDTO.getDaysInterval());
            reminderUpdate.setIsRecurring(reminderUpdateDTO.getIsRecurring());
            
            Reminder updatedReminder = reminderService.updateReminder(id, reminderUpdate);
            ReminderResponseDTO response = convertToResponseDTO(updatedReminder);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating reminder: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Marcar lembrete como completo
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ReminderResponseDTO> markReminderAsCompleted(@PathVariable Long id) {
        log.info("Request to mark reminder as completed - ID: {}", id);
        
        try {
            Reminder completedReminder = reminderService.markReminderAsCompleted(id);
            ReminderResponseDTO response = convertToResponseDTO(completedReminder);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error marking reminder as completed: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Desativar lembrete
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateReminder(@PathVariable Long id) {
        log.info("Request to deactivate reminder with ID: {}", id);
        
        try {
            reminderService.deactivateReminder(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deactivating reminder: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Reativar lembrete
     */
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<ReminderResponseDTO> reactivateReminder(@PathVariable Long id) {
        log.info("Request to reactivate reminder with ID: {}", id);
        
        try {
            reminderService.reactivateReminder(id);
            return reminderService.findById(id)
                .map(reminder -> ResponseEntity.ok(convertToResponseDTO(reminder)))
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.error("Error reactivating reminder: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Deletar lembrete
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id) {
        log.info("Request to delete reminder with ID: {}", id);
        
        try {
            reminderService.deleteReminder(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting reminder: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Processar lembretes recorrentes (endpoint administrativo)
     */
    @PostMapping("/process-recurring")
    public ResponseEntity<Void> processRecurringReminders() {
        log.info("Request to process recurring reminders");
        
        reminderService.processRecurringReminders();
        return ResponseEntity.ok().build();
    }
    
    /**
     * Converter Reminder para ReminderResponseDTO
     */
    private ReminderResponseDTO convertToResponseDTO(Reminder reminder) {
        return ReminderResponseDTO.builder()
            .id(reminder.getId())
            .title(reminder.getTitle())
            .description(reminder.getDescription())
            .reminderDate(reminder.getReminderDate())
            .daysInterval(reminder.getDaysInterval())
            .isRecurring(reminder.getIsRecurring())
            .isActive(reminder.getIsActive())
            .isCompleted(reminder.getIsCompleted())
            .completedAt(reminder.getCompletedAt())
            .nextReminderDate(reminder.getNextReminderDate())
            .createdAt(reminder.getCreatedAt())
            .updatedAt(reminder.getUpdatedAt())
            .user(UserResponseDTO.builder()
                .id(reminder.getUser().getId())
                .name(reminder.getUser().getName())
                .email(reminder.getUser().getEmail())
                .build())
            .product(reminder.getProduct() != null ? ProductResponseDTO.builder()
                .id(reminder.getProduct().getId())
                .name(reminder.getProduct().getName())
                .description(reminder.getProduct().getDescription())
                .categoryId(reminder.getProduct().getCategory() != null ? reminder.getProduct().getCategory().getId() : null)
                .categoryName(reminder.getProduct().getCategory() != null ? reminder.getProduct().getCategory().getName() : null)
                .unit(reminder.getProduct().getUnit())
                .brand(reminder.getProduct().getBrand())
                .isActive(reminder.getProduct().getIsActive())
                .build() : null)
            .build();
    }
}