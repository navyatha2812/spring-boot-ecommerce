
package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.repository.ProductRepository;
import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.service.FakeStoreService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@Tag(
    name = "Product Operations",
    description = "Manage product information, retrieve product records, and import products from an external API."
)
public class ProductController {

    private final ProductRepository productRepository;
    private final FakeStoreService fakeStoreService;

    public ProductController(ProductRepository productRepository,
                             FakeStoreService fakeStoreService) {
        this.productRepository = productRepository;
        this.fakeStoreService = fakeStoreService;
    }

    // Create Product
    @Operation(
        summary = "Register a new product",
        description = "Adds a product to the e-commerce database after checking the submitted details."
    )
    @ApiResponse(responseCode = "201", description = "Product created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid product details")
    @PostMapping
    public ResponseEntity<Product> save(
            @Valid @RequestBody Product product) {

        Product savedProduct = productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    // Get All Products
    @Operation(
        summary = "Retrieve product collection",
        description = "Displays all product records stored in the database."
    )
    @ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    @GetMapping
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // Get Product By ID
    @Operation(
        summary = "Retrieve a particular product",
        description = "Finds and returns the product matching the given ID."
    )
    @ApiResponse(responseCode = "200", description = "Product retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Integer id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id " + id));
    }

    // Update Product
    @Operation(
        summary = "Edit existing product information",
        description = "Updates the details of a product identified by its ID."
    )
    @ApiResponse(responseCode = "200", description = "Product updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid product details")
    @ApiResponse(responseCode = "404", description = "Product not found")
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
    @Operation(
        summary = "Remove a product",
        description = "Deletes the selected product from the database using its product ID."
    )
    @ApiResponse(responseCode = "200", description = "Product deleted successfully")
    @ApiResponse(responseCode = "404", description = "Product not found")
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
    @Operation(
        summary = "Browse products with pagination",
        description = "Returns a limited number of products per page."
    )
    @ApiResponse(responseCode = "200", description = "Paginated products retrieved successfully")
    @GetMapping("/pagination")
    public Page<Product> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return productRepository.findAll(pageable);
    }

    // Import Products From FakeStore API
    @Operation(
        summary = "Import products from FakeStore",
        description = "Retrieves product data from the FakeStore external API and stores the imported records in the local database."
    )
    @ApiResponse(responseCode = "201", description = "Products imported successfully")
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
