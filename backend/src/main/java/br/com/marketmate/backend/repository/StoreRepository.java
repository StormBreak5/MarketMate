package br.com.marketmate.backend.repository;

import br.com.marketmate.backend.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
    
    List<Store> findByNameContainingIgnoreCase(String name);
    
    List<Store> findByCity(String city);
    
    List<Store> findByState(String state);
    
    @Query("SELECT s FROM Store s WHERE s.isActive = true")
    List<Store> findAllActiveStores();
    
    @Query("SELECT s FROM Store s WHERE s.city = :city AND s.isActive = true")
    List<Store> findActiveStoresByCity(@Param("city") String city);
    
    @Query("SELECT s FROM Store s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%')) AND s.isActive = true")
    List<Store> findActiveStoresByNameContaining(@Param("name") String name);
}