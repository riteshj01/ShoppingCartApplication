package com.riteshTech.EcommerceStore.Using.Spring.Boot.Controller;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Product;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.category;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.CategoryService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.ProductService;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Service.UserDtlService;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.condition.ProducesRequestCondition;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class adminController {
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductService productService;
    @Autowired
    private UserDtlService userDtlService;
    @ModelAttribute
    public void getUserDetails(Principal p, Model model){
        if(p!=null){
            String email = p.getName();
            UserDtls userDtls = userDtlService.getUserByEmail(email);
            model.addAttribute("user",userDtls);
        }}




    @GetMapping("/home")
    public String home() {
        return "admin/index";
    }

    @GetMapping("/addProduct")
    public String addProduct(Model model) {
        model.addAttribute("categories",categoryService.getAllCategory());
        return "admin/addProduct";
    }
    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product,@RequestParam("file") MultipartFile file,HttpSession session) throws IOException {
        String image = file != null ? file.getOriginalFilename() : "default.jpg";
        product.setImage(image);
        product.setDiscount(0);
        product.setDiscountPrice(product.getPrice());

        productService.saveProduct(product);
        session.setAttribute("productMsg","successfully added");
        if (!file.isEmpty()) {
            File saveFile = new ClassPathResource("static/img").getFile();

            Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img" + File.separator
                    + file.getOriginalFilename());

            // System.out.println(path);
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        }
        return "redirect:/admin/addProduct";

    }

    @GetMapping("/category")
    public String category(Model session) {
        session.addAttribute("categories", categoryService.getAllCategory());
        return "admin/category";
    }

    @PostMapping("/saveCategory")
    public String saveCategory(@ModelAttribute category cate, @RequestParam("file") MultipartFile file, HttpSession session) throws IOException {
        String image = file != null ? file.getOriginalFilename() : "default.jpg";
        cate.setImageName(image);

        if (categoryService.existByName(cate.getName())) {
            session.setAttribute("cateMsg", "this category already exist");

        } else {


            category category = categoryService.categorySave(cate);
            if (ObjectUtils.isEmpty(category)) {
                session.setAttribute("cateMsg", "Something is Wrong");
            } else {
                File saveFile = new ClassPathResource("static/img").getFile();

                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
                        + file.getOriginalFilename());

                System.out.println(path);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

                session.setAttribute("cateMsg", "successfully added");
            }

        }

        return "redirect:/admin/category";

    }

    @GetMapping("/edit/{id}")
    public String editCategory(@PathVariable int id, Model model) {
        category category = categoryService.getById(id);

        if (category != null) {
            model.addAttribute("category", category);

        } else {
            model.addAttribute("category", category);

        }
        return "admin/editCategory";


    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable int id, HttpSession session) {
        boolean f = categoryService.deleteCategory(id);
        if (f) {
            session.setAttribute("cateMsg", "delete Successfully ");

        } else {
            session.setAttribute("cateMsg", "delete Not Successfully ");
        }
        return "redirect:/admin/category";


    }


    @PostMapping("/editCategory")
    public String updateCategory(@ModelAttribute category category, @RequestParam("file") MultipartFile file,
                                 HttpSession session) throws IOException {

        category oldCategory = categoryService.getById(category.getId());
        String imageName = file.isEmpty() ? oldCategory.getImageName() : file.getOriginalFilename();

        if (!ObjectUtils.isEmpty(category)) {

            oldCategory.setName(category.getName());
            oldCategory.setStatus(category.getStatus());
            oldCategory.setImageName(imageName);
        }

        category updateCategory = categoryService.categorySave(oldCategory);

        if (!ObjectUtils.isEmpty(updateCategory)) {

            if (!file.isEmpty()) {
                File saveFile = new ClassPathResource("static/img").getFile();

                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img" + File.separator
                        + file.getOriginalFilename());

                // System.out.println(path);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }

            session.setAttribute("succMsg", "Category update success");
        } else {
            session.setAttribute("errorMsg", "something wrong on server");
        }

        return "redirect:/admin/category";

    }
    @GetMapping("/viewProduct")
    public String viewProduct(Model m){
        m.addAttribute("products",productService.getAllProduct());
        return "admin/viewProduct";
    }
    @GetMapping("/deleteP/{id}")
    public String deletePro(@PathVariable int id,HttpSession session){
       boolean f = productService.deleteProduct(id);
       if(f){
           session.setAttribute("productMsg","successfully deleted");

       }else {
           session.setAttribute("productMsg", "Not deleted");
       }
       return "redirect:/admin/viewProduct";
    }
    @GetMapping("/loadEdit/{id}")
    public String loadEdit(@PathVariable int id , Model model){
        model.addAttribute("products",productService.getProductById(id));
        model.addAttribute("categories",categoryService.getAllCategory());
        return "admin/editProduct";
    }
    @PostMapping("/editProduct")
    public String editProduct(@ModelAttribute Product product,@RequestParam("file") MultipartFile file,HttpSession session) throws IOException {
        String image = file != null ? file.getOriginalFilename() : "default.jpg";
        product.setImage(image);
        if(product.getDiscount()<0 || product.getDiscount()>100){
            session.setAttribute("productMsg","invalid discount");
        }else {
            double discount = product.getPrice()*(product.getDiscount()/100.0);
            double discountPrice=product.getPrice()-discount;
            product.setDiscountPrice(discountPrice);
            productService.saveProduct(product);
            session.setAttribute("productMsg", "successfully added");
            if (!file.isEmpty()) {
                File saveFile = new ClassPathResource("static/img").getFile();

                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img" + File.separator
                        + file.getOriginalFilename());

                // System.out.println(path);
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return "redirect:/admin/addProduct";

    }
    @GetMapping("/users")
    public String users(Model model){
        List<UserDtls> userDtlsList  = userDtlService.getUsers("ROLE_USER");
        model.addAttribute("users",userDtlsList);


        return "admin/users";
    }

    @GetMapping("/updateStatus")
    public String UpdateUserStatus(@RequestParam Boolean status,@RequestParam int id,HttpSession session){
        boolean b = userDtlService.updateStatus(status,id);
        if(b){
            session.setAttribute("regMsg","Updated Successfully");
            return "redirect:/admin/users";

        }else{
            session.setAttribute("regMsg","Something is Wrong on Server");
            return "redirect:/admin/users";
        }


    }


}

