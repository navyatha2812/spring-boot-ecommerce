
package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.repository.ProductRepository;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.service.FakeStoreService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final FakeStoreService fakeStoreService;

    public ProductController(ProductRepository productRepository,
                             FakeStoreService fakeStoreService) {
        this.productRepository = productRepository;
        this.fakeStoreService = fakeStoreService;
    }

    // Create Product
    @PostMapping
    public ResponseEntity<Product> save(
            @Valid @RequestBody Product product) {

        Product savedProduct = productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    // Get All Products
    @GetMapping
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // Get Product By ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id " + id));
    }

    // Update Product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Integer id,
            @Valid @RequestBody Product product) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id " + id));

        existingProduct.setTitle(product.getTitle());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setImage(product.getImage());
        existingProduct.setRating(product.getRating());

        Product updatedProduct = productRepository.save(existingProduct);

        return ResponseEntity.ok(updatedProduct);
    }

    // Delete Product
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductById(
            @PathVariable Integer id) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id " + id));

        productRepository.delete(existingProduct);

        return ResponseEntity.ok("Product deleted successfully");
    }

    // Pagination
    @GetMapping("/pagination")
    public Page<Product> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return productRepository.findAll(pageable);
    }

    // Import Products From FakeStore API
    @PostMapping("/import")
    public ResponseEntity<List<Product>> importProducts() {

        List<Product> products = fakeStoreService.fetchAllProducts();

        for (Product product : products) {
            product.setId(null);
            productRepository.save(product);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(products);
    }
}
