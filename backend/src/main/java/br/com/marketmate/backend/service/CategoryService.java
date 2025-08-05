package br.com.marketmate.backend.service;

import br.com.marketmate.backend.dto.CategoryCreateDTO;
import br.com.marketmate.backend.dto.CategoryResponseDTO;
import br.com.marketmate.backend.dto.CategoryUpdateDTO;
import br.com.marketmate.backend.model.Category;
import br.com.marketmate.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    public CategoryResponseDTO create(CategoryCreateDTO createDTO) {
        // Verificar se já existe uma categoria com esse nome
        if (categoryRepository.existsByNameIgnoreCase(createDTO.getName())) {
            throw new RuntimeException("Já existe uma categoria com este nome");
        }
        
        Category category = new Category();
        category.setName(createDTO.getName());
        category.setDescription(createDTO.getDescription());
        category.setColor(createDTO.getColor());
        category.setIsActive(true);
        
        Category savedCategory = categoryRepository.save(category);
        return convertToResponseDTO(savedCategory);
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findAllActive() {
        return categoryRepository.findAllActive()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CategoryResponseDTO findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        return convertToResponseDTO(category);
    }
    
    public CategoryResponseDTO update(Long id, CategoryUpdateDTO updateDTO) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        
        // Verificar se o novo nome já existe em outra categoria
        if (updateDTO.getName() != null && 
            categoryRepository.existsByNameIgnoreCaseAndIdNot(updateDTO.getName(), id)) {
            throw new RuntimeException("Já existe uma categoria com este nome");
        }
        
        if (updateDTO.getName() != null) {
            category.setName(updateDTO.getName());
        }
        if (updateDTO.getDescription() != null) {
            category.setDescription(updateDTO.getDescription());
        }
        if (updateDTO.getColor() != null) {
            category.setColor(updateDTO.getColor());
        }
        
        Category savedCategory = categoryRepository.save(category);
        return convertToResponseDTO(savedCategory);
    }
    
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        
        // Soft delete - marcar como inativa
        category.setIsActive(false);
        categoryRepository.save(category);
    }
    
    public void activate(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        
        category.setIsActive(true);
        categoryRepository.save(category);
    }
    
    private CategoryResponseDTO convertToResponseDTO(Category category) {
        return CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .color(category.getColor())
                .isActive(category.getIsActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}