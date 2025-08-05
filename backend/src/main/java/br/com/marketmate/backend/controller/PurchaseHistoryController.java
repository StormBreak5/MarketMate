package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.PurchaseHistory;
import br.com.marketmate.backend.service.PurchaseHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/purchase-history")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PurchaseHistoryController {
    
    private final PurchaseHistoryService purchaseHistoryService;
    
    /**
     * Registrar uma compra
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<PurchaseHistoryResponseDTO> recordPurchase(
            @PathVariable Long userId,
            @Valid @RequestBody PurchaseHistoryCreateDTO purchaseCreateDTO) {
        log.info("Request to record purchase for user ID: {}", userId);
        
        try {
            LocalDateTime purchaseDate = purchaseCreateDTO.getPurchaseDate() != null ? 
                purchaseCreateDTO.getPurchaseDate() : LocalDateTime.now();
            
            PurchaseHistory savedPurchase = purchaseHistoryService.recordPurchase(
                userId,
                purchaseCreateDTO.getProductId(),
                purchaseCreateDTO.getQuantity(),
                purchaseCreateDTO.getPrice(),
                purchaseCreateDTO.getStoreId(),
                purchaseCreateDTO.getShoppingListItemId(),
                purchaseCreateDTO.getNotes()
            );
            
            PurchaseHistoryResponseDTO response = convertToResponseDTO(savedPurchase);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("Error recording purchase: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Buscar histórico de compra por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<PurchaseHistoryResponseDTO> getPurchaseHistoryById(@PathVariable Long id) {
        log.info("Request to get purchase history by ID: {}", id);
        
        return purchaseHistoryService.findById(id)
            .map(purchase -> ResponseEntity.ok(convertToResponseDTO(purchase)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar histórico de compras do usuário
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PurchaseHistoryResponseDTO>> getPurchaseHistoryByUserId(@PathVariable Long userId) {
        log.info("Request to get purchase history for user ID: {}", userId);
        
        List<PurchaseHistory> purchases = purchaseHistoryService.findByUserId(userId);
        List<PurchaseHistoryResponseDTO> response = purchases.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar histórico de compras do usuário para um produto
     */
    @GetMapping("/user/{userId}/product/{productId}")
    public ResponseEntity<List<PurchaseHistoryResponseDTO>> getPurchaseHistoryByUserIdAndProductId(
            @PathVariable Long userId, 
            @PathVariable Long productId) {
        log.info("Request to get purchase history for user ID: {} and product ID: {}", userId, productId);
        
        List<PurchaseHistory> purchases = purchaseHistoryService.findByUserIdAndProductId(userId, productId);
        List<PurchaseHistoryResponseDTO> response = purchases.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar última compra de um produto pelo usuário
     */
    @GetMapping("/user/{userId}/product/{productId}/last")
    public ResponseEntity<PurchaseHistoryResponseDTO> getLastPurchaseByUserAndProduct(
            @PathVariable Long userId, 
            @PathVariable Long productId) {
        log.info("Request to get last purchase for user ID: {} and product ID: {}", userId, productId);
        
        return purchaseHistoryService.findLastPurchaseByUserAndProduct(userId, productId)
            .map(purchase -> ResponseEntity.ok(convertToResponseDTO(purchase)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar compras em um período
     */
    @GetMapping("/user/{userId}/period")
    public ResponseEntity<List<PurchaseHistoryResponseDTO>> getPurchaseHistoryByUserIdAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Request to get purchases for user ID: {} between {} and {}", userId, startDate, endDate);
        
        List<PurchaseHistory> purchases = purchaseHistoryService.findByUserIdAndDateRange(userId, startDate, endDate);
        List<PurchaseHistoryResponseDTO> response = purchases.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar compras por loja
     */
    @GetMapping("/user/{userId}/store/{storeId}")
    public ResponseEntity<List<PurchaseHistoryResponseDTO>> getPurchaseHistoryByUserIdAndStoreId(
            @PathVariable Long userId, 
            @PathVariable Long storeId) {
        log.info("Request to get purchases for user ID: {} and store ID: {}", userId, storeId);
        
        List<PurchaseHistory> purchases = purchaseHistoryService.findByUserIdAndStoreId(userId, storeId);
        List<PurchaseHistoryResponseDTO> response = purchases.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Contar quantas vezes o usuário comprou um produto
     */
    @GetMapping("/user/{userId}/product/{productId}/count")
    public ResponseEntity<Long> countPurchasesByUserAndProduct(
            @PathVariable Long userId, 
            @PathVariable Long productId) {
        log.info("Request to count purchases for user ID: {} and product ID: {}", userId, productId);
        
        Long count = purchaseHistoryService.countPurchasesByUserAndProduct(userId, productId);
        return ResponseEntity.ok(count);
    }
    
    /**
     * Calcular total gasto pelo usuário em um período
     */
    @GetMapping("/user/{userId}/total-spent")
    public ResponseEntity<BigDecimal> getTotalSpentByUserInPeriod(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Request to calculate total spent for user ID: {} between {} and {}", userId, startDate, endDate);
        
        BigDecimal totalSpent = purchaseHistoryService.getTotalSpentByUserInPeriod(userId, startDate, endDate);
        return ResponseEntity.ok(totalSpent);
    }
    
    /**
     * Atualizar histórico de compra
     */
    @PutMapping("/{id}")
    public ResponseEntity<PurchaseHistoryResponseDTO> updatePurchaseHistory(
            @PathVariable Long id, 
            @Valid @RequestBody PurchaseHistoryCreateDTO purchaseUpdateDTO) {
        log.info("Request to update purchase history with ID: {}", id);
        
        try {
            PurchaseHistory purchaseUpdate = new PurchaseHistory();
            purchaseUpdate.setQuantity(purchaseUpdateDTO.getQuantity());
            purchaseUpdate.setPrice(purchaseUpdateDTO.getPrice());
            purchaseUpdate.setNotes(purchaseUpdateDTO.getNotes());
            
            if (purchaseUpdateDTO.getPurchaseDate() != null) {
                purchaseUpdate.setPurchaseDate(purchaseUpdateDTO.getPurchaseDate());
            }
            
            PurchaseHistory updatedPurchase = purchaseHistoryService.updatePurchaseHistory(id, purchaseUpdate);
            PurchaseHistoryResponseDTO response = convertToResponseDTO(updatedPurchase);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating purchase history: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Deletar histórico de compra
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePurchaseHistory(@PathVariable Long id) {
        log.info("Request to delete purchase history with ID: {}", id);
        
        try {
            purchaseHistoryService.deletePurchaseHistory(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting purchase history: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Converter PurchaseHistory para PurchaseHistoryResponseDTO
     */
    private PurchaseHistoryResponseDTO convertToResponseDTO(PurchaseHistory purchase) {
        return PurchaseHistoryResponseDTO.builder()
            .id(purchase.getId())
            .quantity(purchase.getQuantity())
            .price(purchase.getPrice())
            .totalPrice(purchase.getTotalPrice())
            .purchaseDate(purchase.getPurchaseDate())
            .notes(purchase.getNotes())
            .createdAt(purchase.getCreatedAt())
            .user(UserResponseDTO.builder()
                .id(purchase.getUser().getId())
                .name(purchase.getUser().getName())
                .email(purchase.getUser().getEmail())
                .build())
            .product(ProductResponseDTO.builder()
                .id(purchase.getProduct().getId())
                .name(purchase.getProduct().getName())
                .description(purchase.getProduct().getDescription())
                .categoryId(purchase.getProduct().getCategory() != null ? purchase.getProduct().getCategory().getId() : null)
                .categoryName(purchase.getProduct().getCategory() != null ? purchase.getProduct().getCategory().getName() : null)
                .unit(purchase.getProduct().getUnit())
                .brand(purchase.getProduct().getBrand())
                .isActive(purchase.getProduct().getIsActive())
                .build())
            .store(purchase.getStore() != null ? StoreResponseDTO.builder()
                .id(purchase.getStore().getId())
                .name(purchase.getStore().getName())
                .address(purchase.getStore().getAddress())
                .city(purchase.getStore().getCity())
                .state(purchase.getStore().getState())
                .zipCode(purchase.getStore().getZipCode())
                .phone(purchase.getStore().getPhone())
                .isActive(purchase.getStore().getIsActive())
                .build() : null)
            .build();
    }
}