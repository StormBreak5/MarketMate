package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.ShoppingList;
import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.repository.ShoppingListRepository;
import br.com.marketmate.backend.repository.UserRepository;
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
public class ShoppingListService {
    
    private final ShoppingListRepository shoppingListRepository;
    private final UserRepository userRepository;
    
    /**
     * Criar uma nova lista de compras
     */
    public ShoppingList createShoppingList(Long userId, ShoppingList shoppingList) {
        log.info("Creating new shopping list for user ID: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + userId));
        
        shoppingList.setUser(user);
        shoppingList.setStatus(ShoppingList.ShoppingListStatus.ACTIVE);
        shoppingList.setEstimatedTotal(BigDecimal.ZERO);
        shoppingList.setActualTotal(BigDecimal.ZERO);
        
        ShoppingList savedList = shoppingListRepository.save(shoppingList);
        log.info("Shopping list created successfully with ID: {}", savedList.getId());
        
        return savedList;
    }
    
    /**
     * Buscar lista de compras por ID
     */
    @Transactional(readOnly = true)
    public Optional<ShoppingList> findById(Long id) {
        log.debug("Finding shopping list by ID: {}", id);
        return shoppingListRepository.findById(id);
    }
    
    /**
     * Buscar listas de compras do usuário
     */
    @Transactional(readOnly = true)
    public List<ShoppingList> findByUserId(Long userId) {
        log.debug("Finding shopping lists for user ID: {}", userId);
        return shoppingListRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * Buscar listas de compras do usuário por status
     */
    @Transactional(readOnly = true)
    public List<ShoppingList> findByUserIdAndStatus(Long userId, ShoppingList.ShoppingListStatus status) {
        log.debug("Finding shopping lists for user ID: {} with status: {}", userId, status);
        return shoppingListRepository.findByUserIdAndStatus(userId, status);
    }
    
    /**
     * Buscar listas de compras do usuário por nome
     */
    @Transactional(readOnly = true)
    public List<ShoppingList> findByUserIdAndNameContaining(Long userId, String name) {
        log.debug("Finding shopping lists for user ID: {} with name containing: {}", userId, name);
        return shoppingListRepository.findByUserIdAndNameContaining(userId, name);
    }
    
    /**
     * Buscar listas completadas em um período
     */
    @Transactional(readOnly = true)
    public List<ShoppingList> findCompletedListsByUserAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Finding completed shopping lists for user ID: {} between {} and {}", userId, startDate, endDate);
        return shoppingListRepository.findCompletedListsByUserAndDateRange(userId, startDate, endDate);
    }
    
    /**
     * Atualizar lista de compras
     */
    public ShoppingList updateShoppingList(Long id, ShoppingList shoppingListUpdate) {
        log.info("Updating shopping list with ID: {}", id);
        
        ShoppingList existingList = shoppingListRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lista de compras não encontrada com ID: " + id));
        
        existingList.setName(shoppingListUpdate.getName());
        existingList.setDescription(shoppingListUpdate.getDescription());
        
        // Não permitir alterar o usuário da lista
        // existingList.setUser() - manter o usuário original
        
        ShoppingList savedList = shoppingListRepository.save(existingList);
        log.info("Shopping list updated successfully with ID: {}", savedList.getId());
        
        return savedList;
    }
    
    /**
     * Completar lista de compras
     */
    public ShoppingList completeShoppingList(Long id, BigDecimal actualTotal) {
        log.info("Completing shopping list with ID: {}", id);
        
        ShoppingList shoppingList = shoppingListRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lista de compras não encontrada com ID: " + id));
        
        shoppingList.setStatus(ShoppingList.ShoppingListStatus.COMPLETED);
        shoppingList.setCompletedAt(LocalDateTime.now());
        
        if (actualTotal != null) {
            shoppingList.setActualTotal(actualTotal);
        }
        
        ShoppingList savedList = shoppingListRepository.save(shoppingList);
        log.info("Shopping list completed successfully with ID: {}", savedList.getId());
        
        return savedList;
    }
    
    /**
     * Arquivar lista de compras
     */
    public ShoppingList archiveShoppingList(Long id) {
        log.info("Archiving shopping list with ID: {}", id);
        
        ShoppingList shoppingList = shoppingListRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lista de compras não encontrada com ID: " + id));
        
        shoppingList.setStatus(ShoppingList.ShoppingListStatus.ARCHIVED);
        
        ShoppingList savedList = shoppingListRepository.save(shoppingList);
        log.info("Shopping list archived successfully with ID: {}", savedList.getId());
        
        return savedList;
    }
    
    /**
     * Reativar lista de compras
     */
    public ShoppingList reactivateShoppingList(Long id) {
        log.info("Reactivating shopping list with ID: {}", id);
        
        ShoppingList shoppingList = shoppingListRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lista de compras não encontrada com ID: " + id));
        
        shoppingList.setStatus(ShoppingList.ShoppingListStatus.ACTIVE);
        shoppingList.setCompletedAt(null);
        
        ShoppingList savedList = shoppingListRepository.save(shoppingList);
        log.info("Shopping list reactivated successfully with ID: {}", savedList.getId());
        
        return savedList;
    }
    
    /**
     * Deletar lista de compras
     */
    public void deleteShoppingList(Long id) {
        log.info("Deleting shopping list with ID: {}", id);
        
        if (!shoppingListRepository.existsById(id)) {
            throw new IllegalArgumentException("Lista de compras não encontrada com ID: " + id);
        }
        
        shoppingListRepository.deleteById(id);
        log.info("Shopping list deleted successfully with ID: {}", id);
    }
    
    /**
     * Atualizar total estimado da lista
     */
    public ShoppingList updateEstimatedTotal(Long id, BigDecimal estimatedTotal) {
        log.info("Updating estimated total for shopping list ID: {} to {}", id, estimatedTotal);
        
        ShoppingList shoppingList = shoppingListRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Lista de compras não encontrada com ID: " + id));
        
        shoppingList.setEstimatedTotal(estimatedTotal);
        
        return shoppingListRepository.save(shoppingList);
    }
}