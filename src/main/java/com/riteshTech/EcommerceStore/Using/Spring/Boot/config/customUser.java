package com.riteshTech.EcommerceStore.Using.Spring.Boot.config;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class customUser implements UserDetails {
    private UserDtls userDtls;

    public customUser(UserDtls userDtls) {

        this.userDtls = userDtls;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(userDtls.getRole());


        return Arrays.asList(authority);
    }

    @Override
    public String getPassword() {
        return userDtls.getPassword();

    }

    @Override
    public String getUsername() {

        return userDtls.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return
                userDtls.getAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {

        return userDtls.getEnabled();
    }
}
