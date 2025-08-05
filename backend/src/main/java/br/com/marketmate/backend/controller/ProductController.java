package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProductController {
    
    private final ProductService productService;
    
    /**
     * Criar produto
     */
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductCreateDTO productCreateDTO) {
        log.info("Request to create product: {}", productCreateDTO.getName());
        
        try {
            ProductResponseDTO response = productService.createProduct(productCreateDTO);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            log.error("Error creating product: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Buscar produto por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        log.info("Request to get product by ID: {}", id);
        
        try {
            ProductResponseDTO product = productService.findById(id);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    

    
    /**
     * Buscar produtos por nome
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProductsByName(@RequestParam String name) {
        log.info("Request to search products by name: {}", name);
        
        List<ProductResponseDTO> products = productService.findByNameContaining(name);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Buscar produtos por categoria
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(@PathVariable Long categoryId) {
        log.info("Request to get products by categoryId: {}", categoryId);
        
        List<ProductResponseDTO> products = productService.findByCategoryId(categoryId);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Buscar produtos por marca
     */
    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByBrand(@PathVariable String brand) {
        log.info("Request to get products by brand: {}", brand);
        
        List<ProductResponseDTO> products = productService.findByBrand(brand);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Listar todos os produtos ativos
     */
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllActiveProducts() {
        log.info("Request to get all active products");
        
        List<ProductResponseDTO> products = productService.findAllActiveProducts();
        return ResponseEntity.ok(products);
    }
    

    
    /**
     * Listar todas as marcas
     */
    @GetMapping("/brands")
    public ResponseEntity<List<String>> getAllBrands() {
        log.info("Request to get all brands");
        
        List<String> brands = productService.findAllBrands();
        return ResponseEntity.ok(brands);
    }
    
    /**
     * Atualizar produto
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id, 
            @Valid @RequestBody ProductUpdateDTO productUpdateDTO) {
        log.info("Request to update product with ID: {}", id);
        
        try {
            ProductResponseDTO response = productService.updateProduct(id, productUpdateDTO);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Error updating product: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Desativar produto
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id) {
        log.info("Request to deactivate product with ID: {}", id);
        
        try {
            productService.deactivateProduct(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Error deactivating product: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Reativar produto
     */
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<ProductResponseDTO> reactivateProduct(@PathVariable Long id) {
        log.info("Request to reactivate product with ID: {}", id);
        
        try {
            productService.reactivateProduct(id);
            ProductResponseDTO product = productService.findById(id);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            log.error("Error reactivating product: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}