package com.ayush.myApp.controller;

import com.ayush.myApp.model.Product;
import com.ayush.myApp.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    ProductService ps;

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts(){
        return ResponseEntity.ok(ps.getProducts());
    }

    @GetMapping("/products/{prodId}")
    public ResponseEntity<Product> getProdById(@PathVariable int prodId){
        Product product = ps.getProdById(prodId);
        if(product!=null){
            return ResponseEntity.ok(product);
        }
        else{
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/products")
    public ResponseEntity<?> addProduct(@RequestBody Product prod){
        Product product = ps.addProduct(prod);
        return ResponseEntity.status(HttpStatus.CREATED).body("Product Created Successfully");
    }

    @PutMapping("/products/{prodId}")
    public ResponseEntity<String> updateProduct(@PathVariable int prodId, @RequestBody Product prod){
        Product product = null;
        product = ps.updateProduct(prodId, prod);
        if(product != null){
            return new ResponseEntity<>("Updated Successfully", HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("Failed to Update", HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("product/{prodId}")
    public ResponseEntity<String> deleteProduct(@PathVariable int prodId){
        Product product = ps.getProdById(prodId);
        if(product != null){
            ps.deleteProduct(prodId);
            return new ResponseEntity<>("Product Deleted Successfully", HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("Failed to Delete", HttpStatus.NOT_FOUND);
        }
    }
}
