package com.riteshTech.EcommerceStore.Using.Spring.Boot.Service;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Product;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.ProductRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepo productRepo;

    public Product saveProduct(Product product){
        return productRepo.save(product);
    }
    public List<Product> getAllProduct(){
        return productRepo.findAll();
    }
    public boolean deleteProduct(int id){
        Product product= productRepo.findById(id).orElse(null);
        if(!ObjectUtils.isEmpty(product)){
            productRepo.deleteById(id);
            return true;
        }else {
            return false;
        }


    }
    public Product getProductById(int id){
       return productRepo.findById(id).get();
    }

    public void removeSession(){
        HttpSession session = ((ServletRequestAttributes) (RequestContextHolder.getRequestAttributes())).getRequest().getSession();
        session.removeAttribute("productMsg");

    }
    public List<Product> getIsActive( String category){
        List<Product> products = null;
        if(ObjectUtils.isEmpty(category)){
            products = productRepo.findByStatusTrue();

        }else{
            products = productRepo.findByCategory(category);
        }
       return products;
    }

}
