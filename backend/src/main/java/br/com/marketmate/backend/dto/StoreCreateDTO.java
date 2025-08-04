package br.com.marketmate.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreCreateDTO {
    
    @NotBlank(message = "Nome da loja é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    private String name;
    
    @Size(max = 200, message = "Endereço deve ter no máximo 200 caracteres")
    private String address;
    
    @Size(max = 50, message = "Cidade deve ter no máximo 50 caracteres")
    private String city;
    
    @Size(max = 50, message = "Estado deve ter no máximo 50 caracteres")
    private String state;
    
    @Size(max = 10, message = "CEP deve ter no máximo 10 caracteres")
    private String zipCode;
    
    @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres")
    private String phone;
}