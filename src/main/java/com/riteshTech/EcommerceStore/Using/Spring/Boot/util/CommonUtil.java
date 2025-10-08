package com.riteshTech.EcommerceStore.Using.Spring.Boot.util;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
@Service
public class CommonUtil {
    @Autowired
    private JavaMailSender javaMailSender;
    public  Boolean sendEmail(String url,String receipentMail) throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage);
        helper.setFrom("riteshjangid@238gmail.com","shopping app");
        helper.setTo(receipentMail);
        String content = "<p>Hello,</p>" + "<p>You have requested to reset your password.</p>"
                + "<p>Click the link below to change your password:</p>" + "<p><a href=\"" + url
                + "\">Change my password</a></p>";
        helper.setSubject("reset password");
        helper.setText(content);
        javaMailSender.send(mimeMessage);

        return true;
    }
    public static String genrateUrl(HttpServletRequest request){
        String siteUrl=request.getRequestURL().toString();
        return siteUrl.replace(request.getServletPath(),"");
    }
}
