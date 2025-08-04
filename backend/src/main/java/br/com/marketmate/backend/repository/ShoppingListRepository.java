package br.com.marketmate.backend.repository;

import br.com.marketmate.backend.model.ShoppingList;
import br.com.marketmate.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {
    
    List<ShoppingList> findByUser(User user);
    
    List<ShoppingList> findByUserAndStatus(User user, ShoppingList.ShoppingListStatus status);
    
    List<ShoppingList> findByUserOrderByCreatedAtDesc(User user);
    
    @Query("SELECT sl FROM ShoppingList sl WHERE sl.user.id = :userId")
    List<ShoppingList> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT sl FROM ShoppingList sl WHERE sl.user.id = :userId AND sl.status = :status")
    List<ShoppingList> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") ShoppingList.ShoppingListStatus status);
    
    @Query("SELECT sl FROM ShoppingList sl WHERE sl.user.id = :userId ORDER BY sl.createdAt DESC")
    List<ShoppingList> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    @Query("SELECT sl FROM ShoppingList sl WHERE sl.user.id = :userId AND sl.completedAt BETWEEN :startDate AND :endDate")
    List<ShoppingList> findCompletedListsByUserAndDateRange(
        @Param("userId") Long userId, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT sl FROM ShoppingList sl WHERE sl.user.id = :userId AND LOWER(sl.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ShoppingList> findByUserIdAndNameContaining(@Param("userId") Long userId, @Param("name") String name);
}