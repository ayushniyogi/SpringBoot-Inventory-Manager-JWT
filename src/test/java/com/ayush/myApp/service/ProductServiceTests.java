package com.ayush.myApp.service;

import com.ayush.myApp.model.Product;
import com.ayush.myApp.repository.ProductRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTests {

    private ProductRepo productRepo;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepo = mock(ProductRepo.class);
        productService = new ProductService();
        productService.repo = productRepo;
    }

    @Test
    void updateProductUsesPathIdInsteadOfRequestBodyId() {
        Product product = new Product();
        product.setId(999);
        when(productRepo.existsById(42)).thenReturn(true);
        when(productRepo.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updatedProduct = productService.updateProduct(42, product);

        assertEquals(42, updatedProduct.getId());
        verify(productRepo).save(product);
    }

    @Test
    void updateProductReturnsNullWhenProductDoesNotExist() {
        when(productRepo.existsById(42)).thenReturn(false);

        Product updatedProduct = productService.updateProduct(42, new Product());

        assertNull(updatedProduct);
        verify(productRepo, never()).save(any(Product.class));
    }
}
