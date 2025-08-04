package br.com.marketmate.backend.service;

import br.com.marketmate.backend.model.User;
import br.com.marketmate.backend.repository.UserRepository;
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
public class UserService {
    
    private final UserRepository userRepository;
    // private final PasswordEncoder passwordEncoder; // Vamos adicionar isso quando configurarmos segurança
    
    /**
     * Criar um novo usuário
     */
    public User createUser(User user) {
        log.info("Creating new user with email: {}", user.getEmail());
        
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email já está em uso: " + user.getEmail());
        }
        
        // user.setPassword(passwordEncoder.encode(user.getPassword())); // Criptografar senha
        user.setIsActive(true);
        
        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());
        
        return savedUser;
    }
    
    /**
     * Buscar usuário por ID
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        log.debug("Finding user by ID: {}", id);
        return userRepository.findById(id);
    }
    
    /**
     * Buscar usuário por email
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        log.debug("Finding user by email: {}", email);
        return userRepository.findByEmail(email);
    }
    
    /**
     * Buscar usuário ativo por email
     */
    @Transactional(readOnly = true)
    public Optional<User> findActiveUserByEmail(String email) {
        log.debug("Finding active user by email: {}", email);
        return userRepository.findActiveUserByEmail(email);
    }
    
    /**
     * Listar todos os usuários ativos
     */
    @Transactional(readOnly = true)
    public List<User> findAllActiveUsers() {
        log.debug("Finding all active users");
        return userRepository.findAllActiveUsers();
    }
    
    /**
     * Atualizar usuário
     */
    public User updateUser(Long id, User userUpdate) {
        log.info("Updating user with ID: {}", id);
        
        User existingUser = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + id));
        
        // Verificar se o email já está em uso por outro usuário
        if (!existingUser.getEmail().equals(userUpdate.getEmail()) && 
            userRepository.existsByEmail(userUpdate.getEmail())) {
            throw new IllegalArgumentException("Email já está em uso: " + userUpdate.getEmail());
        }
        
        existingUser.setName(userUpdate.getName());
        existingUser.setEmail(userUpdate.getEmail());
        
        if (userUpdate.getPassword() != null && !userUpdate.getPassword().isEmpty()) {
            // existingUser.setPassword(passwordEncoder.encode(userUpdate.getPassword()));
            existingUser.setPassword(userUpdate.getPassword()); // Temporário até configurar segurança
        }
        
        User savedUser = userRepository.save(existingUser);
        log.info("User updated successfully with ID: {}", savedUser.getId());
        
        return savedUser;
    }
    
    /**
     * Desativar usuário (soft delete)
     */
    public void deactivateUser(Long id) {
        log.info("Deactivating user with ID: {}", id);
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + id));
        
        user.setIsActive(false);
        userRepository.save(user);
        
        log.info("User deactivated successfully with ID: {}", id);
    }
    
    /**
     * Reativar usuário
     */
    public void reactivateUser(Long id) {
        log.info("Reactivating user with ID: {}", id);
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + id));
        
        user.setIsActive(true);
        userRepository.save(user);
        
        log.info("User reactivated successfully with ID: {}", id);
    }
    
    /**
     * Verificar se email existe
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}