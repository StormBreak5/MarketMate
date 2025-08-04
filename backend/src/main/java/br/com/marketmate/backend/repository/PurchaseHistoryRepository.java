package br.com.marketmate.backend.repository;

import br.com.marketmate.backend.model.PurchaseHistory;
import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseHistoryRepository extends JpaRepository<PurchaseHistory, Long> {
    
    List<PurchaseHistory> findByUser(User user);
    
    List<PurchaseHistory> findByUserOrderByPurchaseDateDesc(User user);
    
    List<PurchaseHistory> findByProduct(Product product);
    
    List<PurchaseHistory> findByUserAndProduct(User user, Product product);
    
    List<PurchaseHistory> findByUserAndProductOrderByPurchaseDateDesc(User user, Product product);
    
    List<PurchaseHistory> findByStore(Store store);
    
    @Query("SELECT ph FROM PurchaseHistory ph WHERE ph.user.id = :userId")
    List<PurchaseHistory> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT ph FROM PurchaseHistory ph WHERE ph.user.id = :userId ORDER BY ph.purchaseDate DESC")
    List<PurchaseHistory> findByUserIdOrderByPurchaseDateDesc(@Param("userId") Long userId);
    
    @Query("SELECT ph FROM PurchaseHistory ph WHERE ph.user.id = :userId AND ph.product.id = :productId ORDER BY ph.purchaseDate DESC")
    List<PurchaseHistory> findByUserIdAndProductIdOrderByPurchaseDateDesc(@Param("userId") Long userId, @Param("productId") Long productId);
    
    @Query("SELECT ph FROM PurchaseHistory ph WHERE ph.user.id = :userId AND ph.product.id = :productId ORDER BY ph.purchaseDate DESC LIMIT 1")
    Optional<PurchaseHistory> findLastPurchaseByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    
    @Query("SELECT ph FROM PurchaseHistory ph WHERE ph.user.id = :userId AND ph.purchaseDate BETWEEN :startDate AND :endDate ORDER BY ph.purchaseDate DESC")
    List<PurchaseHistory> findByUserIdAndDateRange(
        @Param("userId") Long userId, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT ph FROM PurchaseHistory ph WHERE ph.user.id = :userId AND ph.store.id = :storeId ORDER BY ph.purchaseDate DESC")
    List<PurchaseHistory> findByUserIdAndStoreId(@Param("userId") Long userId, @Param("storeId") Long storeId);
    
    @Query("SELECT COUNT(ph) FROM PurchaseHistory ph WHERE ph.user.id = :userId AND ph.product.id = :productId")
    Long countPurchasesByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    
    @Query("SELECT SUM(ph.totalPrice) FROM PurchaseHistory ph WHERE ph.user.id = :userId AND ph.purchaseDate BETWEEN :startDate AND :endDate")
    java.math.BigDecimal getTotalSpentByUserInPeriod(
        @Param("userId") Long userId, 
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
}