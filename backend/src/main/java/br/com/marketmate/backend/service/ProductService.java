package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.Product;
import br.com.marketmate.backend.repository.ProductRepository;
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
public class ProductService {
    
    private final ProductRepository productRepository;
    
    /**
     * Criar um novo produto
     */
    public Product createProduct(Product product) {
        log.info("Creating new product: {}", product.getName());
        
        // Verificar se já existe produto com o mesmo código de barras
        if (product.getBarcode() != null && !product.getBarcode().isEmpty()) {
            Optional<Product> existingProduct = productRepository.findByBarcode(product.getBarcode());
            if (existingProduct.isPresent()) {
                throw new IllegalArgumentException("Já existe um produto com este código de barras: " + product.getBarcode());
            }
        }
        
        product.setIsActive(true);
        Product savedProduct = productRepository.save(product);
        
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return savedProduct;
    }
    
    /**
     * Buscar produto por ID
     */
    @Transactional(readOnly = true)
    public Optional<Product> findById(Long id) {
        log.debug("Finding product by ID: {}", id);
        return productRepository.findById(id);
    }
    
    /**
     * Buscar produto por código de barras
     */
    @Transactional(readOnly = true)
    public Optional<Product> findByBarcode(String barcode) {
        log.debug("Finding product by barcode: {}", barcode);
        return productRepository.findByBarcode(barcode);
    }
    
    /**
     * Buscar produtos por nome (contém)
     */
    @Transactional(readOnly = true)
    public List<Product> findByNameContaining(String name) {
        log.debug("Finding products by name containing: {}", name);
        return productRepository.findActiveProductsByNameContaining(name);
    }
    
    /**
     * Buscar produtos por categoria
     */
    @Transactional(readOnly = true)
    public List<Product> findByCategory(String category) {
        log.debug("Finding products by category: {}", category);
        return productRepository.findActiveProductsByCategory(category);
    }
    
    /**
     * Buscar produtos por marca
     */
    @Transactional(readOnly = true)
    public List<Product> findByBrand(String brand) {
        log.debug("Finding products by brand: {}", brand);
        return productRepository.findByBrand(brand);
    }
    
    /**
     * Listar todos os produtos ativos
     */
    @Transactional(readOnly = true)
    public List<Product> findAllActiveProducts() {
        log.debug("Finding all active products");
        return productRepository.findAllActiveProducts();
    }
    
    /**
     * Listar todas as categorias
     */
    @Transactional(readOnly = true)
    public List<String> findAllCategories() {
        log.debug("Finding all categories");
        return productRepository.findAllCategories();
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
    public Product updateProduct(Long id, Product productUpdate) {
        log.info("Updating product with ID: {}", id);
        
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + id));
        
        // Verificar código de barras se foi alterado
        if (productUpdate.getBarcode() != null && !productUpdate.getBarcode().isEmpty() &&
            !productUpdate.getBarcode().equals(existingProduct.getBarcode())) {
            Optional<Product> productWithBarcode = productRepository.findByBarcode(productUpdate.getBarcode());
            if (productWithBarcode.isPresent()) {
                throw new IllegalArgumentException("Já existe um produto com este código de barras: " + productUpdate.getBarcode());
            }
        }
        
        existingProduct.setName(productUpdate.getName());
        existingProduct.setDescription(productUpdate.getDescription());
        existingProduct.setCategory(productUpdate.getCategory());
        existingProduct.setUnit(productUpdate.getUnit());
        existingProduct.setBrand(productUpdate.getBrand());
        existingProduct.setBarcode(productUpdate.getBarcode());
        
        Product savedProduct = productRepository.save(existingProduct);
        log.info("Product updated successfully with ID: {}", savedProduct.getId());
        
        return savedProduct;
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
            .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + id));
        
        product.setIsActive(true);
        productRepository.save(product);
        
        log.info("Product reactivated successfully with ID: {}", id);
    }
}