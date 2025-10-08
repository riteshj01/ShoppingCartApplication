package com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;


public interface CartRepo extends JpaRepository<Cart, Integer> {
    Cart findByProductIdAndUserId(Integer pid ,Integer uid);
    Integer countByUserId(int uid);
    List<Cart> findByUserId(Integer uid);

}
