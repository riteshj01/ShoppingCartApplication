package com.riteshTech.EcommerceStore.Using.Spring.Boot.Service;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.category;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.CategoryRepo;
import jakarta.servlet.http.HttpSession;
import jdk.jfr.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
@Service
public class CategoryService {
    @Autowired
    private CategoryRepo repo;

    public category categorySave(category category){
        return repo.save(category);
    }
    public List<category> getAllCategory(){
       return repo.findAll();

    }
    public boolean existByName(String name){
        return repo.existsByName(name);
    }
    public void removeSession(){
        HttpSession session = ((ServletRequestAttributes) (RequestContextHolder.getRequestAttributes())).getRequest().getSession();
        session.removeAttribute("cateMsg");

    }
    public boolean deleteCategory(int id){

        category category=repo.findById(id).orElse(null);
        if(!ObjectUtils.isEmpty(category)){
            repo.deleteById(id);
            return true;
        }
        return false;


    }
    public List<category> getIsStatus(){
        return repo.findByStatusTrue();
    }
    public category getById(int id){
        return repo.findById(id).get();
    }

}
