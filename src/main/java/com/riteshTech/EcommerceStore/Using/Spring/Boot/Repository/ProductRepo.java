package com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product,Integer> {
    List<Product> findByStatusTrue();
    List<Product> findByCategory(String category);

}
