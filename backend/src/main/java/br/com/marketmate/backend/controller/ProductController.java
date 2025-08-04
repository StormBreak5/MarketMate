package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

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
        
        Product product = new Product();
        product.setName(productCreateDTO.getName());
        product.setDescription(productCreateDTO.getDescription());
        product.setCategory(productCreateDTO.getCategory());
        product.setUnit(productCreateDTO.getUnit());
        product.setBrand(productCreateDTO.getBrand());
        product.setBarcode(productCreateDTO.getBarcode());
        
        try {
            Product savedProduct = productService.createProduct(product);
            ProductResponseDTO response = convertToResponseDTO(savedProduct);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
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
        
        return productService.findById(id)
            .map(product -> ResponseEntity.ok(convertToResponseDTO(product)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar produto por código de barras
     */
    @GetMapping("/barcode/{barcode}")
    public ResponseEntity<ProductResponseDTO> getProductByBarcode(@PathVariable String barcode) {
        log.info("Request to get product by barcode: {}", barcode);
        
        return productService.findByBarcode(barcode)
            .map(product -> ResponseEntity.ok(convertToResponseDTO(product)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar produtos por nome
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProductsByName(@RequestParam String name) {
        log.info("Request to search products by name: {}", name);
        
        List<Product> products = productService.findByNameContaining(name);
        List<ProductResponseDTO> response = products.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar produtos por categoria
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(@PathVariable String category) {
        log.info("Request to get products by category: {}", category);
        
        List<Product> products = productService.findByCategory(category);
        List<ProductResponseDTO> response = products.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Buscar produtos por marca
     */
    @GetMapping("/brand/{brand}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByBrand(@PathVariable String brand) {
        log.info("Request to get products by brand: {}", brand);
        
        List<Product> products = productService.findByBrand(brand);
        List<ProductResponseDTO> response = products.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Listar todos os produtos ativos
     */
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllActiveProducts() {
        log.info("Request to get all active products");
        
        List<Product> products = productService.findAllActiveProducts();
        List<ProductResponseDTO> response = products.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Listar todas as categorias
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        log.info("Request to get all categories");
        
        List<String> categories = productService.findAllCategories();
        return ResponseEntity.ok(categories);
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
            Product productUpdate = new Product();
            productUpdate.setName(productUpdateDTO.getName());
            productUpdate.setDescription(productUpdateDTO.getDescription());
            productUpdate.setCategory(productUpdateDTO.getCategory());
            productUpdate.setUnit(productUpdateDTO.getUnit());
            productUpdate.setBrand(productUpdateDTO.getBrand());
            productUpdate.setBarcode(productUpdateDTO.getBarcode());
            
            Product updatedProduct = productService.updateProduct(id, productUpdate);
            ProductResponseDTO response = convertToResponseDTO(updatedProduct);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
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
        } catch (IllegalArgumentException e) {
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
            return productService.findById(id)
                .map(product -> ResponseEntity.ok(convertToResponseDTO(product)))
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.error("Error reactivating product: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Converter Product para ProductResponseDTO
     */
    private ProductResponseDTO convertToResponseDTO(Product product) {
        return ProductResponseDTO.builder()
            .id(product.getId())
            .name(product.getName())
            .description(product.getDescription())
            .category(product.getCategory())
            .unit(product.getUnit())
            .brand(product.getBrand())
            .barcode(product.getBarcode())
            .isActive(product.getIsActive())
            .createdAt(product.getCreatedAt())
            .updatedAt(product.getUpdatedAt())
            .build();
    }
}