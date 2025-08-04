package br.com.marketmate.backend.repository;

import br.com.marketmate.backend.model.ShoppingListItem;
import br.com.marketmate.backend.model.ShoppingList;
import br.com.marketmate.backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {
    
    List<ShoppingListItem> findByShoppingList(ShoppingList shoppingList);
    
    List<ShoppingListItem> findByShoppingListOrderByCreatedAtAsc(ShoppingList shoppingList);
    
    List<ShoppingListItem> findByShoppingListAndIsPurchased(ShoppingList shoppingList, Boolean isPurchased);
    
    List<ShoppingListItem> findByProduct(Product product);
    
    @Query("SELECT sli FROM ShoppingListItem sli WHERE sli.shoppingList.id = :shoppingListId")
    List<ShoppingListItem> findByShoppingListId(@Param("shoppingListId") Long shoppingListId);
    
    @Query("SELECT sli FROM ShoppingListItem sli WHERE sli.shoppingList.id = :shoppingListId AND sli.isPurchased = :isPurchased")
    List<ShoppingListItem> findByShoppingListIdAndIsPurchased(@Param("shoppingListId") Long shoppingListId, @Param("isPurchased") Boolean isPurchased);
    
    @Query("SELECT sli FROM ShoppingListItem sli WHERE sli.shoppingList.id = :shoppingListId ORDER BY sli.priorityLevel DESC, sli.createdAt ASC")
    List<ShoppingListItem> findByShoppingListIdOrderByPriorityAndDate(@Param("shoppingListId") Long shoppingListId);
    
    @Query("SELECT COUNT(sli) FROM ShoppingListItem sli WHERE sli.shoppingList.id = :shoppingListId")
    Long countItemsByShoppingListId(@Param("shoppingListId") Long shoppingListId);
    
    @Query("SELECT COUNT(sli) FROM ShoppingListItem sli WHERE sli.shoppingList.id = :shoppingListId AND sli.isPurchased = true")
    Long countPurchasedItemsByShoppingListId(@Param("shoppingListId") Long shoppingListId);
    
    @Query("SELECT sli FROM ShoppingListItem sli WHERE sli.shoppingList.user.id = :userId AND sli.product.id = :productId ORDER BY sli.createdAt DESC")
    List<ShoppingListItem> findByUserIdAndProductId(@Param("userId") Long userId, @Param("productId") Long productId);
}