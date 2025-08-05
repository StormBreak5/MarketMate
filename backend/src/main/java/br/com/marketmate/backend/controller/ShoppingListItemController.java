package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.ShoppingListItem;
import br.com.marketmate.backend.service.ShoppingListItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shopping-list-items")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ShoppingListItemController {
    
    private final ShoppingListItemService shoppingListItemService;
    
    /**
     * Adicionar item à lista de compras
     */
    @PostMapping("/shopping-list/{shoppingListId}")
    public ResponseEntity<ShoppingListItemResponseDTO> addItemToShoppingList(
            @PathVariable Long shoppingListId,
            @Valid @RequestBody ShoppingListItemCreateDTO itemCreateDTO) {
        log.info("Request to add item to shopping list ID: {}", shoppingListId);
        
        try {
            ShoppingListItem savedItem = shoppingListItemService.addItemToShoppingList(
                shoppingListId, 
                itemCreateDTO.getProductId(), 
                itemCreateDTO.getQuantity(),
                itemCreateDTO.getStoreId()
            );
            
            // Atualizar outros campos se necessário
            if (itemCreateDTO.getEstimatedPrice() != null) {
                savedItem.setEstimatedPrice(itemCreateDTO.getEstimatedPrice());
            }
            if (itemCreateDTO.getNotes() != null) {
                savedItem.setNotes(itemCreateDTO.getNotes());
            }
            if (itemCreateDTO.getPriorityLevel() != null) {
                savedItem.setPriorityLevel(itemCreateDTO.getPriorityLevel());
            }
            
            ShoppingListItemResponseDTO response = convertToResponseDTO(savedItem);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("Error adding item to shopping list: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Buscar item por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ShoppingListItemResponseDTO> getShoppingListItemById(@PathVariable Long id) {
        log.info("Request to get shopping list item by ID: {}", id);
        
        return shoppingListItemService.findById(id)
            .map(item -> ResponseEntity.ok(convertToResponseDTO(item)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar itens da lista de compras
     */
    @GetMapping("/shopping-list/{shoppingListId}")
    public ResponseEntity<List<ShoppingListItemResponseDTO>> getItemsByShoppingListId(@PathVariable Long shoppingListId) {
        log.info("Request to get items for shopping list ID: {}", shoppingListId);
        
        List<ShoppingListItem> items = shoppingListItemService.findByShoppingListId(shoppingListId);
        List<ShoppingListItemResponseDTO> response = items.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar itens comprados/não comprados da lista
     */
    @GetMapping("/shopping-list/{shoppingListId}/purchased/{isPurchased}")
    public ResponseEntity<List<ShoppingListItemResponseDTO>> getItemsByShoppingListIdAndPurchased(
            @PathVariable Long shoppingListId, 
            @PathVariable Boolean isPurchased) {
        log.info("Request to get items for shopping list ID: {} with purchased status: {}", shoppingListId, isPurchased);
        
        List<ShoppingListItem> items = shoppingListItemService.findByShoppingListIdAndPurchased(shoppingListId, isPurchased);
        List<ShoppingListItemResponseDTO> response = items.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Atualizar item da lista
     */
    @PutMapping("/{id}")
    public ResponseEntity<ShoppingListItemResponseDTO> updateShoppingListItem(
            @PathVariable Long id, 
            @Valid @RequestBody ShoppingListItemUpdateDTO itemUpdateDTO) {
        log.info("Request to update shopping list item with ID: {}", id);
        
        try {
            ShoppingListItem itemUpdate = new ShoppingListItem();
            itemUpdate.setQuantity(itemUpdateDTO.getQuantity());
            itemUpdate.setEstimatedPrice(itemUpdateDTO.getEstimatedPrice());
            itemUpdate.setNotes(itemUpdateDTO.getNotes());
            itemUpdate.setPriorityLevel(itemUpdateDTO.getPriorityLevel());
            
            // Se storeId for fornecido, criar objeto Store
            if (itemUpdateDTO.getStoreId() != null) {
                itemUpdate.setStore(new br.com.marketmate.backend.model.Store());
                itemUpdate.getStore().setId(itemUpdateDTO.getStoreId());
            }
            
            ShoppingListItem updatedItem = shoppingListItemService.updateShoppingListItem(id, itemUpdate);
            ShoppingListItemResponseDTO response = convertToResponseDTO(updatedItem);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating shopping list item: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Marcar item como comprado
     */
    @PatchMapping("/{id}/purchase")
    public ResponseEntity<ShoppingListItemResponseDTO> markItemAsPurchased(
            @PathVariable Long id,
            @RequestBody MarkItemPurchasedDTO markPurchasedDTO) {
        log.info("Request to mark item as purchased - ID: {}", id);
        
        try {
            ShoppingListItem purchasedItem = shoppingListItemService.markItemAsPurchased(id, markPurchasedDTO.getActualPrice());
            ShoppingListItemResponseDTO response = convertToResponseDTO(purchasedItem);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error marking item as purchased: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Desmarcar item como comprado
     */
    @PatchMapping("/{id}/unpurchase")
    public ResponseEntity<ShoppingListItemResponseDTO> unmarkItemAsPurchased(@PathVariable Long id) {
        log.info("Request to unmark item as purchased - ID: {}", id);
        
        try {
            ShoppingListItem unpurchasedItem = shoppingListItemService.unmarkItemAsPurchased(id);
            ShoppingListItemResponseDTO response = convertToResponseDTO(unpurchasedItem);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error unmarking item as purchased: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Atualizar prioridade do item
     */
    @PatchMapping("/{id}/priority/{priorityLevel}")
    public ResponseEntity<ShoppingListItemResponseDTO> updateItemPriority(
            @PathVariable Long id, 
            @PathVariable Integer priorityLevel) {
        log.info("Request to update item priority - ID: {} to priority: {}", id, priorityLevel);
        
        try {
            ShoppingListItem updatedItem = shoppingListItemService.updateItemPriority(id, priorityLevel);
            ShoppingListItemResponseDTO response = convertToResponseDTO(updatedItem);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating item priority: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Remover item da lista
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeItemFromShoppingList(@PathVariable Long id) {
        log.info("Request to remove item from shopping list - ID: {}", id);
        
        try {
            shoppingListItemService.removeItemFromShoppingList(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error removing item from shopping list: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Contar itens total da lista
     */
    @GetMapping("/shopping-list/{shoppingListId}/count")
    public ResponseEntity<Long> countItemsByShoppingListId(@PathVariable Long shoppingListId) {
        log.info("Request to count items for shopping list ID: {}", shoppingListId);
        
        Long count = shoppingListItemService.countItemsByShoppingListId(shoppingListId);
        return ResponseEntity.ok(count);
    }
    
    /**
     * Contar itens comprados da lista
     */
    @GetMapping("/shopping-list/{shoppingListId}/count/purchased")
    public ResponseEntity<Long> countPurchasedItemsByShoppingListId(@PathVariable Long shoppingListId) {
        log.info("Request to count purchased items for shopping list ID: {}", shoppingListId);
        
        Long count = shoppingListItemService.countPurchasedItemsByShoppingListId(shoppingListId);
        return ResponseEntity.ok(count);
    }
    
    /**
     * Converter ShoppingListItem para ShoppingListItemResponseDTO
     */
    private ShoppingListItemResponseDTO convertToResponseDTO(ShoppingListItem item) {
        return ShoppingListItemResponseDTO.builder()
            .id(item.getId())
            .quantity(item.getQuantity())
            .estimatedPrice(item.getEstimatedPrice())
            .actualPrice(item.getActualPrice())
            .notes(item.getNotes())
            .isPurchased(item.getIsPurchased())
            .purchasedAt(item.getPurchasedAt())
            .priorityLevel(item.getPriorityLevel())
            .createdAt(item.getCreatedAt())
            .updatedAt(item.getUpdatedAt())
            .product(ProductResponseDTO.builder()
                .id(item.getProduct().getId())
                .name(item.getProduct().getName())
                .description(item.getProduct().getDescription())
                .categoryId(item.getProduct().getCategory() != null ? item.getProduct().getCategory().getId() : null)
                .categoryName(item.getProduct().getCategory() != null ? item.getProduct().getCategory().getName() : null)
                .unit(item.getProduct().getUnit())
                .brand(item.getProduct().getBrand())
                .isActive(item.getProduct().getIsActive())
                .build())
            .store(item.getStore() != null ? StoreResponseDTO.builder()
                .id(item.getStore().getId())
                .name(item.getStore().getName())
                .address(item.getStore().getAddress())
                .city(item.getStore().getCity())
                .state(item.getStore().getState())
                .zipCode(item.getStore().getZipCode())
                .phone(item.getStore().getPhone())
                .isActive(item.getStore().getIsActive())
                .build() : null)
            .build();
    }
}