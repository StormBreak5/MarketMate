package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.Store;
import br.com.marketmate.backend.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StoreService {
    
    private final StoreRepository storeRepository;
    
    /**
     * Criar uma nova loja
     */
    public Store createStore(Store store) {
        log.info("Creating new store: {}", store.getName());
        
        store.setIsActive(true);
        Store savedStore = storeRepository.save(store);
        
        log.info("Store created successfully with ID: {}", savedStore.getId());
        return savedStore;
    }
    
    /**
     * Buscar loja por ID
     */
    @Transactional(readOnly = true)
    public Optional<Store> findById(Long id) {
        log.debug("Finding store by ID: {}", id);
        return storeRepository.findById(id);
    }
    
    /**
     * Buscar lojas por nome (contém)
     */
    @Transactional(readOnly = true)
    public List<Store> findByNameContaining(String name) {
        log.debug("Finding stores by name containing: {}", name);
        return storeRepository.findActiveStoresByNameContaining(name);
    }
    
    /**
     * Buscar lojas por cidade
     */
    @Transactional(readOnly = true)
    public List<Store> findByCity(String city) {
        log.debug("Finding stores by city: {}", city);
        return storeRepository.findActiveStoresByCity(city);
    }
    
    /**
     * Buscar lojas por estado
     */
    @Transactional(readOnly = true)
    public List<Store> findByState(String state) {
        log.debug("Finding stores by state: {}", state);
        return storeRepository.findByState(state);
    }
    
    /**
     * Listar todas as lojas ativas
     */
    @Transactional(readOnly = true)
    public List<Store> findAllActiveStores() {
        log.debug("Finding all active stores");
        return storeRepository.findAllActiveStores();
    }
    
    /**
     * Atualizar loja
     */
    public Store updateStore(Long id, Store storeUpdate) {
        log.info("Updating store with ID: {}", id);
        
        Store existingStore = storeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada com ID: " + id));
        
        existingStore.setName(storeUpdate.getName());
        existingStore.setAddress(storeUpdate.getAddress());
        existingStore.setCity(storeUpdate.getCity());
        existingStore.setState(storeUpdate.getState());
        existingStore.setZipCode(storeUpdate.getZipCode());
        existingStore.setPhone(storeUpdate.getPhone());
        
        Store savedStore = storeRepository.save(existingStore);
        log.info("Store updated successfully with ID: {}", savedStore.getId());
        
        return savedStore;
    }
    
    /**
     * Desativar loja (soft delete)
     */
    public void deactivateStore(Long id) {
        log.info("Deactivating store with ID: {}", id);
        
        Store store = storeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada com ID: " + id));
        
        store.setIsActive(false);
        storeRepository.save(store);
        
        log.info("Store deactivated successfully with ID: {}", id);
    }
    
    /**
     * Reativar loja
     */
    public void reactivateStore(Long id) {
        log.info("Reactivating store with ID: {}", id);
        
        Store store = storeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Loja não encontrada com ID: " + id));
        
        store.setIsActive(true);
        storeRepository.save(store);
        
        log.info("Store reactivated successfully with ID: {}", id);
    }
    
    /**
     * Deletar loja permanentemente
     */
    public void deleteStore(Long id) {
        log.info("Deleting store with ID: {}", id);
        
        if (!storeRepository.existsById(id)) {
            throw new IllegalArgumentException("Loja não encontrada com ID: " + id);
        }
        
        storeRepository.deleteById(id);
        log.info("Store deleted successfully with ID: {}", id);
    }
}