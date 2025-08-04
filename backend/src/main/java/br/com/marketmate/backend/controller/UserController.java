package br.com.marketmate.backend.controller;

import br.com.marketmate.backend.dto.*;
import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class UserController {
    
    private final UserService userService;
    
    /**
     * Criar usuário
     */
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserCreateDTO userCreateDTO) {
        log.info("Request to create user with email: {}", userCreateDTO.getEmail());
        
        User user = new User();
        user.setName(userCreateDTO.getName());
        user.setEmail(userCreateDTO.getEmail());
        user.setPassword(userCreateDTO.getPassword());
        
        User savedUser = userService.createUser(user);
        UserResponseDTO response = convertToResponseDTO(savedUser);
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    /**
     * Buscar usuário por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {
        log.info("Request to get user by ID: {}", id);
        
        return userService.findById(id)
            .map(user -> ResponseEntity.ok(convertToResponseDTO(user)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar usuário por email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponseDTO> getUserByEmail(@PathVariable String email) {
        log.info("Request to get user by email: {}", email);
        
        return userService.findActiveUserByEmail(email)
            .map(user -> ResponseEntity.ok(convertToResponseDTO(user)))
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Listar todos os usuários ativos
     */
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllActiveUsers() {
        log.info("Request to get all active users");
        
        List<User> users = userService.findAllActiveUsers();
        List<UserResponseDTO> response = users.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Atualizar usuário
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id, 
            @Valid @RequestBody UserUpdateDTO userUpdateDTO) {
        log.info("Request to update user with ID: {}", id);
        
        try {
            User userUpdate = new User();
            userUpdate.setName(userUpdateDTO.getName());
            userUpdate.setEmail(userUpdateDTO.getEmail());
            userUpdate.setPassword(userUpdateDTO.getPassword());
            
            User updatedUser = userService.updateUser(id, userUpdate);
            UserResponseDTO response = convertToResponseDTO(updatedUser);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error updating user: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Desativar usuário
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        log.info("Request to deactivate user with ID: {}", id);
        
        try {
            userService.deactivateUser(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deactivating user: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Reativar usuário
     */
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<UserResponseDTO> reactivateUser(@PathVariable Long id) {
        log.info("Request to reactivate user with ID: {}", id);
        
        try {
            userService.reactivateUser(id);
            return userService.findById(id)
                .map(user -> ResponseEntity.ok(convertToResponseDTO(user)))
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.error("Error reactivating user: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Verificar se email existe
     */
    @GetMapping("/exists/{email}")
    public ResponseEntity<Boolean> checkEmailExists(@PathVariable String email) {
        log.info("Request to check if email exists: {}", email);
        
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }
    
    /**
     * Converter User para UserResponseDTO
     */
    private UserResponseDTO convertToResponseDTO(User user) {
        return UserResponseDTO.builder()
            .id(user.getId())
            .name(user.getName())
            .email(user.getEmail())
            .isActive(user.getIsActive())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }
}