package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.ShoppingList;
import br.com.marketmate.backend.service.ShoppingListService;
import br.com.marketmate.backend.service.ShoppingListItemService;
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
@RequestMapping("/api/shopping-lists")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ShoppingListController {
    
    private final ShoppingListService shoppingListService;
    private final ShoppingListItemService shoppingListItemService;
    
    /**
     * Criar lista de compras
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<ShoppingListResponseDTO> createShoppingList(
            @PathVariable Long userId,
            @Valid @RequestBody ShoppingListCreateDTO shoppingListCreateDTO) {
        log.info("Request to create shopping list for user ID: {}", userId);
        
        ShoppingList shoppingList = new ShoppingList();
        shoppingList.setName(shoppingListCreateDTO.getName());
        shoppingList.setDescription(shoppingListCreateDTO.getDescription());
        
        try {
            ShoppingList savedList = shoppingListService.createShoppingList(userId, shoppingList);
            ShoppingListResponseDTO response = convertToResponseDTO(savedList);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("Error creating shopping list: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Buscar lista de compras por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ShoppingListResponseDTO> getShoppingListById(@PathVariable Long id) {
        log.info("Request to get shopping list by ID: {}", id);
        
        return shoppingListService.findById(id)
            .map(list -> ResponseEntity.ok(convertToResponseDTO(list)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar listas de compras do usuário
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ShoppingListResponseDTO>> getShoppingListsByUserId(@PathVariable Long userId) {
        log.info("Request to get shopping lists for user ID: {}", userId);
        
        List<ShoppingList> lists = shoppingListService.findByUserId(userId);
        List<ShoppingListResponseDTO> response = lists.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar listas de compras do usuário por status
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<ShoppingListResponseDTO>> getShoppingListsByUserIdAndStatus(
            @PathVariable Long userId, 
            @PathVariable ShoppingList.ShoppingListStatus status) {
        log.info("Request to get shopping lists for user ID: {} with status: {}", userId, status);
        
        List<ShoppingList> lists = shoppingListService.findByUserIdAndStatus(userId, status);
        List<ShoppingListResponseDTO> response = lists.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar listas de compras do usuário por nome
     */
    @GetMapping("/user/{userId}/search")
    public ResponseEntity<List<ShoppingListResponseDTO>> searchShoppingListsByUserAndName(
            @PathVariable Long userId, 
            @RequestParam String name) {
        log.info("Request to search shopping lists for user ID: {} with name: {}", userId, name);
        
        List<ShoppingList> lists = shoppingListService.findByUserIdAndNameContaining(userId, name);
        List<ShoppingListResponseDTO> response = lists.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar listas completadas em um período
     */
    @GetMapping("/user/{userId}/completed")
    public ResponseEntity<List<ShoppingListResponseDTO>> getCompletedListsByUserAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Request to get completed lists for user ID: {} between {} and {}", userId, startDate, endDate);
        
        List<ShoppingList> lists = shoppingListService.findCompletedListsByUserAndDateRange(userId, startDate, endDate);
        List<ShoppingListResponseDTO> response = lists.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Atualizar lista de compras
     */
    @PutMapping("/{id}")
    public ResponseEntity<ShoppingListResponseDTO> updateShoppingList(
            @PathVariable Long id, 
            @Valid @RequestBody ShoppingListUpdateDTO shoppingListUpdateDTO) {
        log.info("Request to update shopping list with ID: {}", id);
        
        try {
            ShoppingList listUpdate = new ShoppingList();
            listUpdate.setName(shoppingListUpdateDTO.getName());
            listUpdate.setDescription(shoppingListUpdateDTO.getDescription());
            
            ShoppingList updatedList = shoppingListService.updateShoppingList(id, listUpdate);
            ShoppingListResponseDTO response = convertToResponseDTO(updatedList);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating shopping list: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Completar lista de compras
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ShoppingListResponseDTO> completeShoppingList(
            @PathVariable Long id,
            @RequestBody CompleteShoppingListDTO completeDTO) {
        log.info("Request to complete shopping list with ID: {}", id);
        
        try {
            ShoppingList completedList = shoppingListService.completeShoppingList(id, completeDTO.getActualTotal());
            ShoppingListResponseDTO response = convertToResponseDTO(completedList);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error completing shopping list: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Arquivar lista de compras
     */
    @PatchMapping("/{id}/archive")
    public ResponseEntity<ShoppingListResponseDTO> archiveShoppingList(@PathVariable Long id) {
        log.info("Request to archive shopping list with ID: {}", id);
        
        try {
            ShoppingList archivedList = shoppingListService.archiveShoppingList(id);
            ShoppingListResponseDTO response = convertToResponseDTO(archivedList);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error archiving shopping list: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Reativar lista de compras
     */
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<ShoppingListResponseDTO> reactivateShoppingList(@PathVariable Long id) {
        log.info("Request to reactivate shopping list with ID: {}", id);
        
        try {
            ShoppingList reactivatedList = shoppingListService.reactivateShoppingList(id);
            ShoppingListResponseDTO response = convertToResponseDTO(reactivatedList);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error reactivating shopping list: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Deletar lista de compras
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShoppingList(@PathVariable Long id) {
        log.info("Request to delete shopping list with ID: {}", id);
        
        try {
            shoppingListService.deleteShoppingList(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting shopping list: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Converter ShoppingList para ShoppingListResponseDTO
     */
    private ShoppingListResponseDTO convertToResponseDTO(ShoppingList shoppingList) {
        // Buscar contadores de itens
        Long totalItems = shoppingListItemService.countItemsByShoppingListId(shoppingList.getId());
        Long purchasedItems = shoppingListItemService.countPurchasedItemsByShoppingListId(shoppingList.getId());
        
        return ShoppingListResponseDTO.builder()
            .id(shoppingList.getId())
            .name(shoppingList.getName())
            .description(shoppingList.getDescription())
            .status(shoppingList.getStatus())
            .estimatedTotal(shoppingList.getEstimatedTotal())
            .actualTotal(shoppingList.getActualTotal())
            .completedAt(shoppingList.getCompletedAt())
            .createdAt(shoppingList.getCreatedAt())
            .updatedAt(shoppingList.getUpdatedAt())
            .totalItems(totalItems)
            .purchasedItems(purchasedItems)
            .user(UserResponseDTO.builder()
                .id(shoppingList.getUser().getId())
                .name(shoppingList.getUser().getName())
                .email(shoppingList.getUser().getEmail())
                .build())
            .build();
    }
}