package com.riteshTech.EcommerceStore.Using.Spring.Boot.config;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.UserDtlRepo;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.UserDtlService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.util.AppConstant;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
public class AuthFailureHandler extends SimpleUrlAuthenticationFailureHandler {
    @Autowired
    private UserDtlRepo serviceRepo;
    @Autowired
    private UserDtlService userDtlService;
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String email = request.getParameter("username");
        UserDtls userDtls = serviceRepo.findByEmail(email);

        if(userDtls.getEnabled()){
            if(userDtls.getAccountNonLocked()){
                if(userDtls.getFailedAttempt()< AppConstant.ATTEMPT_TIME){
                    userDtlService.increaseFailedAttempt(userDtls);
                }else{
                    userDtlService.userAccountLocked(userDtls);
                    exception = new LockedException("your account is locked !! failed attempt 3");
                }


            }else {
                if(userDtlService.unlockAccountTimeExpired(userDtls)){

                exception = new LockedException("your account is Unlocked !! Please try again");
                }else {
                    exception = new LockedException("your account is locked");
                }
            }

        }else{
            exception = new LockedException("Your Account is inActive");
        }
        super.setDefaultFailureUrl("/signin?error");

        super.onAuthenticationFailure(request, response, exception);
    }
}
