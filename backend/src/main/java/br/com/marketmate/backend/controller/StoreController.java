package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.Store;
import br.com.marketmate.backend.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class StoreController {
    
    private final StoreService storeService;
    
    /**
     * Criar loja
     */
    @PostMapping
    public ResponseEntity<StoreResponseDTO> createStore(@Valid @RequestBody StoreCreateDTO storeCreateDTO) {
        log.info("Request to create store: {}", storeCreateDTO.getName());
        
        Store store = new Store();
        store.setName(storeCreateDTO.getName());
        store.setAddress(storeCreateDTO.getAddress());
        store.setCity(storeCreateDTO.getCity());
        store.setState(storeCreateDTO.getState());
        store.setZipCode(storeCreateDTO.getZipCode());
        store.setPhone(storeCreateDTO.getPhone());
        
        Store savedStore = storeService.createStore(store);
        StoreResponseDTO response = convertToResponseDTO(savedStore);
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    /**
     * Buscar loja por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<StoreResponseDTO> getStoreById(@PathVariable Long id) {
        log.info("Request to get store by ID: {}", id);
        
        return storeService.findById(id)
            .map(store -> ResponseEntity.ok(convertToResponseDTO(store)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar lojas por nome
     */
    @GetMapping("/search")
    public ResponseEntity<List<StoreResponseDTO>> searchStoresByName(@RequestParam String name) {
        log.info("Request to search stores by name: {}", name);
        
        List<Store> stores = storeService.findByNameContaining(name);
        List<StoreResponseDTO> response = stores.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lojas por cidade
     */
    @GetMapping("/city/{city}")
    public ResponseEntity<List<StoreResponseDTO>> getStoresByCity(@PathVariable String city) {
        log.info("Request to get stores by city: {}", city);
        
        List<Store> stores = storeService.findByCity(city);
        List<StoreResponseDTO> response = stores.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar lojas por estado
     */
    @GetMapping("/state/{state}")
    public ResponseEntity<List<StoreResponseDTO>> getStoresByState(@PathVariable String state) {
        log.info("Request to get stores by state: {}", state);
        
        List<Store> stores = storeService.findByState(state);
        List<StoreResponseDTO> response = stores.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Listar todas as lojas ativas
     */
    @GetMapping
    public ResponseEntity<List<StoreResponseDTO>> getAllActiveStores() {
        log.info("Request to get all active stores");
        
        List<Store> stores = storeService.findAllActiveStores();
        List<StoreResponseDTO> response = stores.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Atualizar loja
     */
    @PutMapping("/{id}")
    public ResponseEntity<StoreResponseDTO> updateStore(
            @PathVariable Long id, 
            @Valid @RequestBody StoreUpdateDTO storeUpdateDTO) {
        log.info("Request to update store with ID: {}", id);
        
        try {
            Store storeUpdate = new Store();
            storeUpdate.setName(storeUpdateDTO.getName());
            storeUpdate.setAddress(storeUpdateDTO.getAddress());
            storeUpdate.setCity(storeUpdateDTO.getCity());
            storeUpdate.setState(storeUpdateDTO.getState());
            storeUpdate.setZipCode(storeUpdateDTO.getZipCode());
            storeUpdate.setPhone(storeUpdateDTO.getPhone());
            
            Store updatedStore = storeService.updateStore(id, storeUpdate);
            StoreResponseDTO response = convertToResponseDTO(updatedStore);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating store: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Desativar loja
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateStore(@PathVariable Long id) {
        log.info("Request to deactivate store with ID: {}", id);
        
        try {
            storeService.deactivateStore(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deactivating store: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Reativar loja
     */
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<StoreResponseDTO> reactivateStore(@PathVariable Long id) {
        log.info("Request to reactivate store with ID: {}", id);
        
        try {
            storeService.reactivateStore(id);
            return storeService.findById(id)
                .map(store -> ResponseEntity.ok(convertToResponseDTO(store)))
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.error("Error reactivating store: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Deletar loja permanentemente
     */
    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> deleteStorePermanently(@PathVariable Long id) {
        log.info("Request to permanently delete store with ID: {}", id);
        
        try {
            storeService.deleteStore(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting store permanently: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Converter Store para StoreResponseDTO
     */
    private StoreResponseDTO convertToResponseDTO(Store store) {
        return StoreResponseDTO.builder()
            .id(store.getId())
            .name(store.getName())
            .address(store.getAddress())
            .city(store.getCity())
            .state(store.getState())
            .zipCode(store.getZipCode())
            .phone(store.getPhone())
            .isActive(store.getIsActive())
            .createdAt(store.getCreatedAt())
            .updatedAt(store.getUpdatedAt())
            .build();
    }
}