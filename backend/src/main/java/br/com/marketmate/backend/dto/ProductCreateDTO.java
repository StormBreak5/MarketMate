package br.com.marketmate.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductCreateDTO {
    
    @NotBlank(message = "Nome do produto é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    private String name;
    
    @Size(max = 1000, message = "Descrição deve ter no máximo 1000 caracteres")
    private String description;
    
    @Size(max = 50, message = "Categoria deve ter no máximo 50 caracteres")
    private String category;
    
    @Size(max = 20, message = "Unidade deve ter no máximo 20 caracteres")
    private String unit;
    
    @Size(max = 100, message = "Marca deve ter no máximo 100 caracteres")
    private String brand;
    
    @Size(max = 50, message = "Código de barras deve ter no máximo 50 caracteres")
    private String barcode;
}