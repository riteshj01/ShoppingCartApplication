package com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserDtlRepo extends JpaRepository<UserDtls,Integer> {
    UserDtls findByEmail(String email);
    List<UserDtls> findByRole(String role);
    UserDtls findByResetToken(String token);


}
