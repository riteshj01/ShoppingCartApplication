package com.riteshTech.EcommerceStore.Using.Spring.Boot.Controller;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Cart;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Product;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.category;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.CartRepo;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.CartService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.CategoryService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.ProductService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.UserDtlService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.util.CommonUtil;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.Banner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@Controller
public class HomeController {
    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private UserDtlService userDtlService;
    @Autowired
    private CartService cartService;
    @Autowired
    private CommonUtil commonUtil;
    @Autowired
    private BCryptPasswordEncoder encoder;
    @ModelAttribute
    public void getUserDetails(Principal p,Model model){
        if(p!=null){
            String email = p.getName();
            UserDtls userDtls = userDtlService.getUserByEmail(email);
            model.addAttribute("user",userDtls);
            int cartCount =cartService.getCartByUser(userDtls.getId());
            model.addAttribute("cartCount",cartCount);
        }
        List<category> list = categoryService.getIsStatus();
        model.addAttribute("category",list);



    }



    @GetMapping("/")
    public String index(){
        return "index";
    }
    @GetMapping("/signin")
    public String login(){
        return "login";
    }
    @GetMapping("/register")
    public String register(){
        return "register";
    }
    @PostMapping("/saveUser")
    public String saveUserDtl(@ModelAttribute UserDtls userDtls, @RequestParam("file") MultipartFile file, HttpSession session) throws IOException {
        String imageName=file.isEmpty()?"default.jpg":file.getOriginalFilename();
        userDtls.setImage(imageName);
        userDtls.setEnabled(true);
        UserDtls userDtlSave= userDtlService.saveUserDtls(userDtls);
        if(!ObjectUtils.isEmpty(userDtlSave)){
            if(!file.isEmpty()){
                File fileSave= new ClassPathResource("static/img").getFile();
                Path path = Paths.get(fileSave.getAbsolutePath()+File.separator+"profile_img"+File.separator+file.getOriginalFilename());
                Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);

            }
            session.setAttribute("regMsg","register Successfully");
        }else{
            session.setAttribute("regMsg","Something is Wrong on Server");
        }

        return "register";
    }
    @GetMapping("/product")
    public String product(Model model, @RequestParam (value = "category",defaultValue = "")String cate){
        List<category> cat = categoryService.getIsStatus();
        List<Product> pro = productService.getIsActive(cate);
        model.addAttribute("categories",cat);
        model.addAttribute("products",pro);
        model.addAttribute("paramValue",cate);

        return "product";
    }
    @GetMapping("/productView/{id}")
    public String productView(@PathVariable int id,Model model){
        model.addAttribute("product",productService.getProductById(id));

        return "productView";
    }
    @GetMapping("/forgetPassword")
    public String forgetPassword(){
        return "forgetPassword";
    }
    @PostMapping("/forgetPassword")
    public String processForgetPassword(@RequestParam String email, HttpSession session, HttpServletRequest request) throws MessagingException, UnsupportedEncodingException {
        UserDtls userDtls = userDtlService.getUserByEmail(email);
        if(ObjectUtils.isEmpty(userDtls)){
            session.setAttribute("regMsg","Invalid email");

        }else{

            String resetToken = UUID.randomUUID().toString();
           userDtlService.updateResetToken(email,resetToken);
           String url =CommonUtil.genrateUrl(request)+"/resetPassword?token="+resetToken;
            Boolean sendEmail= commonUtil.sendEmail(url,email);
            if(sendEmail){
                session.setAttribute("regMsg","please check your email password sent");

            }else {
                session.setAttribute("regMsg", "Something is Wrong on server");
            }

        }
        return "redirect:/forgetPassword";
    }
    @GetMapping("/resetPassword")
    public String resetPassword(@RequestParam String token ,HttpSession session,Model model){
        UserDtls resetToken = userDtlService.getUserByToken(token);
        if(ObjectUtils.isEmpty(resetToken)){
            model.addAttribute("msg","Invalid token ");
            return "message";

        }
        model.addAttribute("token",token);

        return "resetPassword";

    }
    @PostMapping("/resetPassword")
    public String updatePassword(@RequestParam String token ,@RequestParam String password,HttpSession session, Model model){
        System.out.println(token);
        UserDtls resetToken = userDtlService.getUserByToken(token);
        if(resetToken==null){
            model.addAttribute("msg","Invalid token ");
            return "message";

        }
        resetToken.setPassword(encoder.encode(password));
        resetToken.setResetToken(null);
        userDtlService.updatePassword(resetToken);
        session.setAttribute("regMsg","SuccessFully password Update");

        return "resetPassword";


    }
    @GetMapping("/addCart")
    public String addCart(@RequestParam Integer pid,@RequestParam Integer uid,HttpSession session){
        Cart saveCart = cartService.cartSave(pid,uid);
        if(ObjectUtils.isEmpty(saveCart)){
            session.setAttribute("regMsg","failed to AddCart");

        }else{
            session.setAttribute("regMsg","successfully added in your Cart");
        }
        return "redirect:/productView/"+pid;
    }
    @GetMapping("/cart")
    public String cartload(){
        return "cart";
    }




}
