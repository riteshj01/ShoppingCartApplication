package com.riteshTech.EcommerceStore.Using.Spring.Boot.config;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.UserDtlRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class CustomUserDetailService implements UserDetailsService {
    @Autowired
    private UserDtlRepo userDtlRepo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDtls user= userDtlRepo.findByEmail(username);
        if(user==null){
            throw new UsernameNotFoundException("User not found");
        }else{
            return new customUser(user);

        }

    }
}
