package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.Reminder;
import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.repository.ReminderRepository;
import br.com.marketmate.backend.repository.UserRepository;
import br.com.marketmate.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReminderService {
    
    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    
    /**
     * Criar um novo lembrete
     */
    public Reminder createReminder(Long userId, Reminder reminder, Long productId) {
        log.info("Creating new reminder for user ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + userId));
        
        Product product = null;
        if (productId != null) {
            product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + productId));
        }
        
        reminder.setUser(user);
        reminder.setProduct(product);
        reminder.setIsActive(true);
        reminder.setIsCompleted(false);
        
        // Se for recorrente, calcular próximo lembrete
        if (reminder.getIsRecurring() && reminder.getDaysInterval() != null) {
            reminder.setNextReminderDate(reminder.getReminderDate().plusDays(reminder.getDaysInterval()));
        }
        
        Reminder savedReminder = reminderRepository.save(reminder);
        log.info("Reminder created successfully with ID: {}", savedReminder.getId());
        
        return savedReminder;
    }
    
    /**
     * Buscar lembrete por ID
     */
    @Transactional(readOnly = true)
    public Optional<Reminder> findById(Long id) {
        log.debug("Finding reminder by ID: {}", id);
        return reminderRepository.findById(id);
    }
    
    /**
     * Buscar lembretes do usuário
     */
    @Transactional(readOnly = true)
    public List<Reminder> findByUserId(Long userId) {
        log.debug("Finding reminders for user ID: {}", userId);
        return reminderRepository.findByUserId(userId);
    }
    
    /**
     * Buscar lembretes ativos do usuário
     */
    @Transactional(readOnly = true)
    public List<Reminder> findActiveRemindersByUserId(Long userId) {
        log.debug("Finding active reminders for user ID: {}", userId);
        return reminderRepository.findActiveRemindersByUserIdOrderByDate(userId);
    }
    
    /**
     * Buscar lembretes vencidos
     */
    @Transactional(readOnly = true)
    public List<Reminder> findDueReminders() {
        log.debug("Finding due reminders");
        return reminderRepository.findDueReminders(LocalDateTime.now());
    }
    
    /**
     * Buscar lembretes vencidos do usuário
     */
    @Transactional(readOnly = true)
    public List<Reminder> findDueRemindersByUserId(Long userId) {
        log.debug("Finding due reminders for user ID: {}", userId);
        return reminderRepository.findDueRemindersByUserId(userId, LocalDateTime.now());
    }
    
    /**
     * Buscar lembretes por produto
     */
    @Transactional(readOnly = true)
    public List<Reminder> findActiveRemindersByUserIdAndProductId(Long userId, Long productId) {
        log.debug("Finding active reminders for user ID: {} and product ID: {}", userId, productId);
        return reminderRepository.findActiveRemindersByUserIdAndProductId(userId, productId);
    }
    
    /**
     * Buscar lembretes em um período
     */
    @Transactional(readOnly = true)
    public List<Reminder> findRemindersByUserIdAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Finding reminders for user ID: {} between {} and {}", userId, startDate, endDate);
        return reminderRepository.findRemindersByUserIdAndDateRange(userId, startDate, endDate);
    }
    
    /**
     * Contar lembretes ativos do usuário
     */
    @Transactional(readOnly = true)
    public Long countActiveRemindersByUserId(Long userId) {
        return reminderRepository.countActiveRemindersByUserId(userId);
    }
    
    /**
     * Atualizar lembrete
     */
    public Reminder updateReminder(Long id, Reminder reminderUpdate) {
        log.info("Updating reminder with ID: {}", id);
        
        Reminder existingReminder = reminderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lembrete não encontrado com ID: " + id));
        
        existingReminder.setTitle(reminderUpdate.getTitle());
        existingReminder.setDescription(reminderUpdate.getDescription());
        existingReminder.setReminderDate(reminderUpdate.getReminderDate());
        existingReminder.setDaysInterval(reminderUpdate.getDaysInterval());
        existingReminder.setIsRecurring(reminderUpdate.getIsRecurring());
        
        // Recalcular próximo lembrete se for recorrente
        if (existingReminder.getIsRecurring() && existingReminder.getDaysInterval() != null) {
            existingReminder.setNextReminderDate(existingReminder.getReminderDate().plusDays(existingReminder.getDaysInterval()));
        } else {
            existingReminder.setNextReminderDate(null);
        }
        
        Reminder savedReminder = reminderRepository.save(existingReminder);
        log.info("Reminder updated successfully with ID: {}", savedReminder.getId());
        
        return savedReminder;
    }
    
    /**
     * Marcar lembrete como completo
     */
    public Reminder markReminderAsCompleted(Long id) {
        log.info("Marking reminder as completed - ID: {}", id);
        
        Reminder reminder = reminderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lembrete não encontrado com ID: " + id));
        
        reminder.setIsCompleted(true);
        reminder.setCompletedAt(LocalDateTime.now());
        
        // Se for recorrente, criar próximo lembrete
        if (reminder.getIsRecurring() && reminder.getDaysInterval() != null) {
            createRecurringReminder(reminder);
        } else {
            // Se não for recorrente, desativar
            reminder.setIsActive(false);
        }
        
        Reminder savedReminder = reminderRepository.save(reminder);
        log.info("Reminder marked as completed with ID: {}", savedReminder.getId());
        
        return savedReminder;
    }
    
    /**
     * Desativar lembrete
     */
    public void deactivateReminder(Long id) {
        log.info("Deactivating reminder with ID: {}", id);
        
        Reminder reminder = reminderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lembrete não encontrado com ID: " + id));
        
        reminder.setIsActive(false);
        reminderRepository.save(reminder);
        
        log.info("Reminder deactivated successfully with ID: {}", id);
    }
    
    /**
     * Reativar lembrete
     */
    public void reactivateReminder(Long id) {
        log.info("Reactivating reminder with ID: {}", id);
        
        Reminder reminder = reminderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lembrete não encontrado com ID: " + id));
        
        reminder.setIsActive(true);
        reminder.setIsCompleted(false);
        reminder.setCompletedAt(null);
        reminderRepository.save(reminder);
        
        log.info("Reminder reactivated successfully with ID: {}", id);
    }
    
    /**
     * Deletar lembrete
     */
    public void deleteReminder(Long id) {
        log.info("Deleting reminder with ID: {}", id);
        
        if (!reminderRepository.existsById(id)) {
            throw new IllegalArgumentException("Lembrete não encontrado com ID: " + id);
        }
        
        reminderRepository.deleteById(id);
        log.info("Reminder deleted successfully with ID: {}", id);
    }
    
    /**
     * Processar lembretes recorrentes
     */
    public void processRecurringReminders() {
        log.info("Processing recurring reminders");
        
        List<Reminder> recurringReminders = reminderRepository.findRecurringRemindersToUpdate(LocalDateTime.now());
        
        for (Reminder reminder : recurringReminders) {
            createRecurringReminder(reminder);
        }
        
        log.info("Processed {} recurring reminders", recurringReminders.size());
    }
    
    /**
     * Criar próximo lembrete recorrente
     */
    private void createRecurringReminder(Reminder originalReminder) {
        log.debug("Creating recurring reminder from ID: {}", originalReminder.getId());
        
        Reminder newReminder = new Reminder();
        newReminder.setUser(originalReminder.getUser());
        newReminder.setProduct(originalReminder.getProduct());
        newReminder.setTitle(originalReminder.getTitle());
        newReminder.setDescription(originalReminder.getDescription());
        newReminder.setDaysInterval(originalReminder.getDaysInterval());
        newReminder.setIsRecurring(true);
        newReminder.setIsActive(true);
        newReminder.setIsCompleted(false);
        
        // Calcular nova data
        LocalDateTime newReminderDate = originalReminder.getNextReminderDate() != null ? 
            originalReminder.getNextReminderDate() : 
            LocalDateTime.now().plusDays(originalReminder.getDaysInterval());
            
        newReminder.setReminderDate(newReminderDate);
        newReminder.setNextReminderDate(newReminderDate.plusDays(originalReminder.getDaysInterval()));
        
        reminderRepository.save(newReminder);
        log.debug("Recurring reminder created with new date: {}", newReminderDate);
    }
}