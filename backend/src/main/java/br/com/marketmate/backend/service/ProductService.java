package br.com.marketmate.backend.service;

import br.com.marketmate.backend.dto.ProductCreateDTO;
import br.com.marketmate.backend.dto.ProductResponseDTO;
import br.com.marketmate.backend.dto.ProductUpdateDTO;
import br.com.marketmate.backend.model.Category;
import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.repository.CategoryRepository;
import br.com.marketmate.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    
    /**
     * Criar um novo produto
     */
    public ProductResponseDTO createProduct(ProductCreateDTO createDTO) {
        log.info("Creating new product: {}", createDTO.getName());
        
        Product product = new Product();
        product.setName(createDTO.getName());
        product.setDescription(createDTO.getDescription());
        product.setUnit(createDTO.getUnit());
        product.setBrand(createDTO.getBrand());
        product.setIsActive(true);
        
        // Associar categoria se fornecida
        if (createDTO.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndActive(createDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada ou inativa"));
            product.setCategory(category);
        }
        
        Product savedProduct = productRepository.save(product);
        
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return convertToResponseDTO(savedProduct);
    }
    
    /**
     * Buscar produto por ID
     */
    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        log.debug("Finding product by ID: {}", id);
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        return convertToResponseDTO(product);
    }
    
    /**
     * Listar todos os produtos ativos
     */
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findAllActiveProducts() {
        log.debug("Finding all active products");
        return productRepository.findAllActiveProducts()
            .stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Buscar produtos por nome (contém)
     */
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findByNameContaining(String name) {
        log.debug("Finding products by name containing: {}", name);
        return productRepository.findActiveProductsByNameContaining(name)
            .stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Buscar produtos por categoria
     */
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findByCategoryId(Long categoryId) {
        log.debug("Finding products by categoryId: {}", categoryId);
        return productRepository.findActiveProductsByCategoryId(categoryId)
            .stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Buscar produtos por marca
     */
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findByBrand(String brand) {
        log.debug("Finding products by brand: {}", brand);
        return productRepository.findByBrand(brand)
            .stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Listar todas as marcas
     */
    @Transactional(readOnly = true)
    public List<String> findAllBrands() {
        log.debug("Finding all brands");
        return productRepository.findAllBrands();
    }
    
    /**
     * Atualizar produto
     */
    public ProductResponseDTO updateProduct(Long id, ProductUpdateDTO updateDTO) {
        log.info("Updating product with ID: {}", id);
        
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));
        
        if (updateDTO.getName() != null) {
            existingProduct.setName(updateDTO.getName());
        }
        if (updateDTO.getDescription() != null) {
            existingProduct.setDescription(updateDTO.getDescription());
        }
        if (updateDTO.getUnit() != null) {
            existingProduct.setUnit(updateDTO.getUnit());
        }
        if (updateDTO.getBrand() != null) {
            existingProduct.setBrand(updateDTO.getBrand());
        }
        
        // Atualizar categoria se fornecida
        if (updateDTO.getCategoryId() != null) {
            Category category = categoryRepository.findByIdAndActive(updateDTO.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada ou inativa"));
            existingProduct.setCategory(category);
        }
        
        Product savedProduct = productRepository.save(existingProduct);
        log.info("Product updated successfully with ID: {}", savedProduct.getId());
        
        return convertToResponseDTO(savedProduct);
    }
    
    /**
     * Desativar produto (soft delete)
     */
    public void deactivateProduct(Long id) {
        log.info("Deactivating product with ID: {}", id);
        
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + id));
        
        product.setIsActive(false);
        productRepository.save(product);
        
        log.info("Product deactivated successfully with ID: {}", id);
    }
    
    /**
     * Reativar produto
     */
    public void reactivateProduct(Long id) {
        log.info("Reactivating product with ID: {}", id);
        
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));
        
        product.setIsActive(true);
        productRepository.save(product);
        
        log.info("Product reactivated successfully with ID: {}", id);
    }
    
    /**
     * Converter entidade Product para ProductResponseDTO
     */
    private ProductResponseDTO convertToResponseDTO(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .unit(product.getUnit())
                .brand(product.getBrand())
                .isActive(product.getIsActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}