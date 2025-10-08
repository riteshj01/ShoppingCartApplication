package com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepo extends JpaRepository<category,Integer> {
    public boolean existsByName(String name);
    List<category> findByStatusTrue();

}
