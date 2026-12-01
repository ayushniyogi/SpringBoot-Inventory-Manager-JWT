package com.ayush.myApp.service;

import com.ayush.myApp.model.Product;
import com.ayush.myApp.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    ProductRepo repo;

//    List<Product> products = Arrays.asList(
//            new Product(101, "Nothing Phone (2a)", 20000),
//            new Product(102, "Lamzu Mice", 10000),
//            new Product(103, "Everglide Keyboard", 6000),
//            new Product(104, "Zowie Mousepad", 3500)
//    );



    public List<Product> getProducts(){
        return repo.findAll();
    }

    public Product getProdById(int prodId){
        return repo.findById(prodId).orElse(null);
    }

    public Product addProduct(Product prod){
        return repo.save(prod);
    }

    public Product updateProduct(int prodId, Product prod){
        if (!repo.existsById(prodId)) {
            return null;
        }
        prod.setId(prodId);
        return repo.save(prod);
    }

    public void deleteProduct(int prodId) {
        repo.deleteById(prodId);
    }
}
