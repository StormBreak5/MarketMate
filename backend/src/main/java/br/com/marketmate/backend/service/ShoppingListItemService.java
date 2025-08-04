package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.ShoppingListItem;
import br.com.marketmate.backend.model.ShoppingList;
import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.model.Store;
import br.com.marketmate.backend.repository.ShoppingListItemRepository;
import br.com.marketmate.backend.repository.ShoppingListRepository;
import br.com.marketmate.backend.repository.ProductRepository;
import br.com.marketmate.backend.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShoppingListItemService {
    
    private final ShoppingListItemRepository shoppingListItemRepository;
    private final ShoppingListRepository shoppingListRepository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    
    /**
     * Adicionar item à lista de compras
     */
    public ShoppingListItem addItemToShoppingList(Long shoppingListId, Long productId, BigDecimal quantity, Long storeId) {
        log.info("Adding item to shopping list ID: {} - Product ID: {}", shoppingListId, productId);
        
        ShoppingList shoppingList = shoppingListRepository.findById(shoppingListId)
            .orElseThrow(() -> new IllegalArgumentException("Lista de compras não encontrada com ID: " + shoppingListId));
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + productId));
        
        Store store = null;
        if (storeId != null) {
            store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada com ID: " + storeId));
        }
        
        ShoppingListItem item = new ShoppingListItem();
        item.setShoppingList(shoppingList);
        item.setProduct(product);
        item.setStore(store);
        item.setQuantity(quantity);
        item.setIsPurchased(false);
        item.setPriorityLevel(1); // Prioridade baixa por padrão
        
        ShoppingListItem savedItem = shoppingListItemRepository.save(item);
        log.info("Item added successfully with ID: {}", savedItem.getId());
        
        return savedItem;
    }
    
    /**
     * Buscar item por ID
     */
    @Transactional(readOnly = true)
    public Optional<ShoppingListItem> findById(Long id) {
        log.debug("Finding shopping list item by ID: {}", id);
        return shoppingListItemRepository.findById(id);
    }
    
    /**
     * Buscar itens da lista de compras
     */
    @Transactional(readOnly = true)
    public List<ShoppingListItem> findByShoppingListId(Long shoppingListId) {
        log.debug("Finding items for shopping list ID: {}", shoppingListId);
        return shoppingListItemRepository.findByShoppingListIdOrderByPriorityAndDate(shoppingListId);
    }
    
    /**
     * Buscar itens comprados/não comprados da lista
     */
    @Transactional(readOnly = true)
    public List<ShoppingListItem> findByShoppingListIdAndPurchased(Long shoppingListId, Boolean isPurchased) {
        log.debug("Finding items for shopping list ID: {} with purchased status: {}", shoppingListId, isPurchased);
        return shoppingListItemRepository.findByShoppingListIdAndIsPurchased(shoppingListId, isPurchased);
    }
    
    /**
     * Contar itens total da lista
     */
    @Transactional(readOnly = true)
    public Long countItemsByShoppingListId(Long shoppingListId) {
        return shoppingListItemRepository.countItemsByShoppingListId(shoppingListId);
    }
    
    /**
     * Contar itens comprados da lista
     */
    @Transactional(readOnly = true)
    public Long countPurchasedItemsByShoppingListId(Long shoppingListId) {
        return shoppingListItemRepository.countPurchasedItemsByShoppingListId(shoppingListId);
    }
    
    /**
     * Atualizar item da lista
     */
    public ShoppingListItem updateShoppingListItem(Long id, ShoppingListItem itemUpdate) {
        log.info("Updating shopping list item with ID: {}", id);
        
        ShoppingListItem existingItem = shoppingListItemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado com ID: " + id));
        
        existingItem.setQuantity(itemUpdate.getQuantity());
        existingItem.setEstimatedPrice(itemUpdate.getEstimatedPrice());
        existingItem.setNotes(itemUpdate.getNotes());
        existingItem.setPriorityLevel(itemUpdate.getPriorityLevel());
        
        // Atualizar loja se informada
        if (itemUpdate.getStore() != null && itemUpdate.getStore().getId() != null) {
            Store store = storeRepository.findById(itemUpdate.getStore().getId())
                .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada com ID: " + itemUpdate.getStore().getId()));
            existingItem.setStore(store);
        }
        
        ShoppingListItem savedItem = shoppingListItemRepository.save(existingItem);
        log.info("Shopping list item updated successfully with ID: {}", savedItem.getId());
        
        return savedItem;
    }
    
    /**
     * Marcar item como comprado
     */
    public ShoppingListItem markItemAsPurchased(Long id, BigDecimal actualPrice) {
        log.info("Marking item as purchased - ID: {}", id);
        
        ShoppingListItem item = shoppingListItemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado com ID: " + id));
        
        item.setIsPurchased(true);
        item.setPurchasedAt(LocalDateTime.now());
        
        if (actualPrice != null) {
            item.setActualPrice(actualPrice);
        }
        
        ShoppingListItem savedItem = shoppingListItemRepository.save(item);
        log.info("Item marked as purchased successfully with ID: {}", savedItem.getId());
        
        return savedItem;
    }
    
    /**
     * Desmarcar item como comprado
     */
    public ShoppingListItem unmarkItemAsPurchased(Long id) {
        log.info("Unmarking item as purchased - ID: {}", id);
        
        ShoppingListItem item = shoppingListItemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado com ID: " + id));
        
        item.setIsPurchased(false);
        item.setPurchasedAt(null);
        item.setActualPrice(null);
        
        ShoppingListItem savedItem = shoppingListItemRepository.save(item);
        log.info("Item unmarked as purchased successfully with ID: {}", savedItem.getId());
        
        return savedItem;
    }
    
    /**
     * Remover item da lista
     */
    public void removeItemFromShoppingList(Long id) {
        log.info("Removing item from shopping list - ID: {}", id);
        
        if (!shoppingListItemRepository.existsById(id)) {
            throw new IllegalArgumentException("Item não encontrado com ID: " + id);
        }
        
        shoppingListItemRepository.deleteById(id);
        log.info("Item removed successfully with ID: {}", id);
    }
    
    /**
     * Atualizar prioridade do item
     */
    public ShoppingListItem updateItemPriority(Long id, Integer priorityLevel) {
        log.info("Updating item priority - ID: {} to priority: {}", id, priorityLevel);
        
        if (priorityLevel < 1 || priorityLevel > 3) {
            throw new IllegalArgumentException("Nível de prioridade deve ser entre 1 (baixa) e 3 (alta)");
        }
        
        ShoppingListItem item = shoppingListItemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado com ID: " + id));
        
        item.setPriorityLevel(priorityLevel);
        
        return shoppingListItemRepository.save(item);
    }
}