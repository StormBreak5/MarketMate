package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.PurchaseHistory;
import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.model.Store;
import br.com.marketmate.backend.model.ShoppingListItem;
import br.com.marketmate.backend.repository.PurchaseHistoryRepository;
import br.com.marketmate.backend.repository.UserRepository;
import br.com.marketmate.backend.repository.ProductRepository;
import br.com.marketmate.backend.repository.StoreRepository;
import br.com.marketmate.backend.repository.ShoppingListItemRepository;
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
public class PurchaseHistoryService {
    
    private final PurchaseHistoryRepository purchaseHistoryRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final ShoppingListItemRepository shoppingListItemRepository;
    
    /**
     * Registrar uma compra
     */
    public PurchaseHistory recordPurchase(Long userId, Long productId, BigDecimal quantity, 
                                        BigDecimal price, Long storeId, Long shoppingListItemId, String notes) {
        log.info("Recording purchase for user ID: {}, product ID: {}", userId, productId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + userId));
        
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + productId));
        
        Store store = null;
        if (storeId != null) {
            store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada com ID: " + storeId));
        }
        
        ShoppingListItem shoppingListItem = null;
        if (shoppingListItemId != null) {
            shoppingListItem = shoppingListItemRepository.findById(shoppingListItemId)
                .orElseThrow(() -> new IllegalArgumentException("Item da lista não encontrado com ID: " + shoppingListItemId));
        }
        
        BigDecimal totalPrice = quantity.multiply(price);
        
        PurchaseHistory purchase = new PurchaseHistory();
        purchase.setUser(user);
        purchase.setProduct(product);
        purchase.setStore(store);
        purchase.setShoppingListItem(shoppingListItem);
        purchase.setQuantity(quantity);
        purchase.setPrice(price);
        purchase.setTotalPrice(totalPrice);
        purchase.setPurchaseDate(LocalDateTime.now());
        purchase.setNotes(notes);
        
        PurchaseHistory savedPurchase = purchaseHistoryRepository.save(purchase);
        log.info("Purchase recorded successfully with ID: {}", savedPurchase.getId());
        
        return savedPurchase;
    }
    
    /**
     * Buscar histórico de compras por ID
     */
    @Transactional(readOnly = true)
    public Optional<PurchaseHistory> findById(Long id) {
        log.debug("Finding purchase history by ID: {}", id);
        return purchaseHistoryRepository.findById(id);
    }
    
    /**
     * Buscar histórico de compras do usuário
     */
    @Transactional(readOnly = true)
    public List<PurchaseHistory> findByUserId(Long userId) {
        log.debug("Finding purchase history for user ID: {}", userId);
        return purchaseHistoryRepository.findByUserIdOrderByPurchaseDateDesc(userId);
    }
    
    /**
     * Buscar histórico de compras do usuário para um produto específico
     */
    @Transactional(readOnly = true)
    public List<PurchaseHistory> findByUserIdAndProductId(Long userId, Long productId) {
        log.debug("Finding purchase history for user ID: {} and product ID: {}", userId, productId);
        return purchaseHistoryRepository.findByUserIdAndProductIdOrderByPurchaseDateDesc(userId, productId);
    }
    
    /**
     * Buscar última compra de um produto pelo usuário
     */
    @Transactional(readOnly = true)
    public Optional<PurchaseHistory> findLastPurchaseByUserAndProduct(Long userId, Long productId) {
        log.debug("Finding last purchase for user ID: {} and product ID: {}", userId, productId);
        return purchaseHistoryRepository.findLastPurchaseByUserAndProduct(userId, productId);
    }
    
    /**
     * Buscar compras em um período
     */
    @Transactional(readOnly = true)
    public List<PurchaseHistory> findByUserIdAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Finding purchases for user ID: {} between {} and {}", userId, startDate, endDate);
        return purchaseHistoryRepository.findByUserIdAndDateRange(userId, startDate, endDate);
    }
    
    /**
     * Buscar compras por loja
     */
    @Transactional(readOnly = true)
    public List<PurchaseHistory> findByUserIdAndStoreId(Long userId, Long storeId) {
        log.debug("Finding purchases for user ID: {} and store ID: {}", userId, storeId);
        return purchaseHistoryRepository.findByUserIdAndStoreId(userId, storeId);
    }
    
    /**
     * Contar quantas vezes o usuário comprou um produto
     */
    @Transactional(readOnly = true)
    public Long countPurchasesByUserAndProduct(Long userId, Long productId) {
        log.debug("Counting purchases for user ID: {} and product ID: {}", userId, productId);
        return purchaseHistoryRepository.countPurchasesByUserAndProduct(userId, productId);
    }
    
    /**
     * Calcular total gasto pelo usuário em um período
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalSpentByUserInPeriod(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Calculating total spent for user ID: {} between {} and {}", userId, startDate, endDate);
        BigDecimal total = purchaseHistoryRepository.getTotalSpentByUserInPeriod(userId, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    /**
     * Atualizar histórico de compra
     */
    public PurchaseHistory updatePurchaseHistory(Long id, PurchaseHistory purchaseUpdate) {
        log.info("Updating purchase history with ID: {}", id);
        
        PurchaseHistory existingPurchase = purchaseHistoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Histórico de compra não encontrado com ID: " + id));
        
        existingPurchase.setQuantity(purchaseUpdate.getQuantity());
        existingPurchase.setPrice(purchaseUpdate.getPrice());
        existingPurchase.setTotalPrice(purchaseUpdate.getQuantity().multiply(purchaseUpdate.getPrice()));
        existingPurchase.setNotes(purchaseUpdate.getNotes());
        
        // Permitir atualizar a data de compra se necessário
        if (purchaseUpdate.getPurchaseDate() != null) {
            existingPurchase.setPurchaseDate(purchaseUpdate.getPurchaseDate());
        }
        
        PurchaseHistory savedPurchase = purchaseHistoryRepository.save(existingPurchase);
        log.info("Purchase history updated successfully with ID: {}", savedPurchase.getId());
        
        return savedPurchase;
    }
    
    /**
     * Deletar histórico de compra
     */
    public void deletePurchaseHistory(Long id) {
        log.info("Deleting purchase history with ID: {}", id);
        
        if (!purchaseHistoryRepository.existsById(id)) {
            throw new IllegalArgumentException("Histórico de compra não encontrado com ID: " + id);
        }
        
        purchaseHistoryRepository.deleteById(id);
        log.info("Purchase history deleted successfully with ID: {}", id);
    }
}