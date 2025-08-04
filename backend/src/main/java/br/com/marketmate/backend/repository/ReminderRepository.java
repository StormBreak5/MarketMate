package br.com.marketmate.backend.repository;

import br.com.marketmate.backend.model.Reminder;
import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    
    List<Reminder> findByUser(User user);
    
    List<Reminder> findByUserAndIsActive(User user, Boolean isActive);
    
    List<Reminder> findByUserAndIsCompleted(User user, Boolean isCompleted);
    
    List<Reminder> findByProduct(Product product);
    
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId")
    List<Reminder> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isActive = true AND r.isCompleted = false")
    List<Reminder> findActiveRemindersByUserId(@Param("userId") Long userId);
    
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.isActive = true AND r.isCompleted = false ORDER BY r.reminderDate ASC")
    List<Reminder> findActiveRemindersByUserIdOrderByDate(@Param("userId") Long userId);
    
    @Query("SELECT r FROM Reminder r WHERE r.reminderDate <= :currentDate AND r.isActive = true AND r.isCompleted = false")
    List<Reminder> findDueReminders(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.reminderDate <= :currentDate AND r.isActive = true AND r.isCompleted = false")
    List<Reminder> findDueRemindersByUserId(@Param("userId") Long userId, @Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.product.id = :productId AND r.isActive = true")
    List<Reminder> findActiveRemindersByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
    
    @Query("SELECT r FROM Reminder r WHERE r.isRecurring = true AND r.nextReminderDate <= :currentDate AND r.isActive = true")
    List<Reminder> findRecurringRemindersToUpdate(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND r.reminderDate BETWEEN :startDate AND :endDate")
    List<Reminder> findRemindersByUserIdAndDateRange(
        @Param("userId") Long userId, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT COUNT(r) FROM Reminder r WHERE r.user.id = :userId AND r.isActive = true AND r.isCompleted = false")
    Long countActiveRemindersByUserId(@Param("userId") Long userId);
}