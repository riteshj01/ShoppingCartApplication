package com.riteshTech.EcommerceStore.Using.Spring.Boot.Service;

import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Cart;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.Product;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Modal.UserDtls;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.CartRepo;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.ProductRepo;
import com.riteshTech.EcommerceStore.Using.Spring.Boot.Repository.UserDtlRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;

@Service
public class CartService  {
    @Autowired
    private CartRepo cartRepo;
    @Autowired
    private UserDtlRepo userDtlRepo;
    @Autowired
    private ProductRepo productRepo;

    public Cart cartSave(Integer pid,Integer uid){
        UserDtls userDtls = userDtlRepo.findById(uid).get();
        Product product = productRepo.findById(pid).get();
        Cart cartStatus = cartRepo.findByProductIdAndUserId(pid,uid);
        Cart cart = null;
        if(ObjectUtils.isEmpty(cartStatus)){
            cart = new Cart();
            cart.setProduct(product);
            cart.setUser(userDtls);
            cart.setQuantity(1);
            cart.setPrice(1*product.getDiscountPrice());

        }else{
            cart = cartStatus;
            cart.setPrice(cart.getQuantity()*product.getDiscountPrice());
            cart.setQuantity(cart.getQuantity()+1);

        }
        return cartRepo.save(cart);





    }
    public int getCartByUser(int uid){
        return cartRepo.countByUserId(uid);

    }
    public List<Cart> getCartByUserList(int uid){
        List<Cart> cart = cartRepo.findByUserId(uid);
        return cart;

    }

}
