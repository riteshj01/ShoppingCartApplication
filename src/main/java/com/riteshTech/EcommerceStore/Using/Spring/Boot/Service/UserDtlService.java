package com.riteshTech.EcommerceStore.Using.Spring.Boot.Service;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.UserDtlRepo;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.util.AppConstant;
import com.sun.source.doctree.SeeTree;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Date;
import java.util.List;

@Service
public class UserDtlService {
    @Autowired
    private UserDtlRepo userDtlRepo;
    @Autowired
    private BCryptPasswordEncoder encoder;

    public UserDtls saveUserDtls(UserDtls userDtls){
        userDtls.setRole("ROLE_USER");
        String password = encoder.encode(userDtls.getPassword());
        userDtls.setPassword(password);


        return userDtlRepo.save(userDtls);
    }
    public UserDtls getUserByEmail(String email){
        return userDtlRepo.findByEmail(email);

    }
    public List<UserDtls> getUsers(String role){
        return userDtlRepo.findByRole(role);

    }
    public Boolean updateStatus(Boolean status, Integer id){
        UserDtls userDtls= userDtlRepo.getById(id);
        if(userDtls != null){
            userDtls.setEnabled(status);
            userDtlRepo.save(userDtls);
            return true;

        }
        return false;

    }
    public void increaseFailedAttempt(UserDtls userDtls){
        int attempt = userDtls.getFailedAttempt()+1;
        userDtls.setFailedAttempt(attempt);
        userDtlRepo.save(userDtls);

    }
    public void userAccountLocked(UserDtls userDtls){
        userDtls.setAccountNonLocked(false);
        userDtls.setLockTime(new Date());
        userDtlRepo.save(userDtls);

    }
    public Boolean unlockAccountTimeExpired(UserDtls userDtls){
        long locktime = userDtls.getLockTime().getTime();
        long unlockTime=locktime+ AppConstant.UNLOCK_DURATION_TIME;
        long currentTime = System.currentTimeMillis();
        if(currentTime>unlockTime){
            userDtls.setAccountNonLocked(true);
            userDtls.setFailedAttempt(0);
            userDtls.setLockTime(null);
            userDtlRepo.save(userDtls)
                   ;
            return true;
        }
        return false;

    }
    public void updateResetToken(String email, String resetToken){
        UserDtls userDtls = getUserByEmail(email);
        userDtls.setResetToken(resetToken);
        userDtlRepo.save(userDtls);

    }
    public UserDtls getUserByToken(String token){
       return userDtlRepo.findByResetToken(token);

    }
    public void updatePassword(UserDtls userDtls){

       userDtlRepo.save(userDtls);

    }
    public void resetAttempt(int userId){

    }

    public void removeSession(){
        HttpSession session = ((ServletRequestAttributes) (RequestContextHolder.getRequestAttributes())).getRequest().getSession();
        session.removeAttribute("regMsg");

    }
}
