package com.example.question4_Commerce_api.controller;

import com.example.question4_Commerce_api.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private List<Product> products = new ArrayList<>();

    public ProductController() {
        products.add(new Product(1L, "iPhone 15", "Apple smartphone", 1200.0, "Electronics", 10, "Apple"));
        products.add(new Product(2L, "Galaxy S24", "Samsung smartphone", 1100.0, "Electronics", 8, "Samsung"));
        products.add(new Product(3L, "Dell Laptop", "Business laptop", 900.0, "Computers", 5, "Dell"));
        products.add(new Product(4L, "HP Laptop", "Student laptop", 850.0, "Computers", 0, "HP"));
        products.add(new Product(5L, "Sony Headphones", "Noise cancelling", 200.0, "Accessories", 15, "Sony"));
        products.add(new Product(6L, "Apple Watch", "Smart watch", 400.0, "Wearables", 6, "Apple"));
        products.add(new Product(7L, "Nike Shoes", "Running shoes", 150.0, "Fashion", 20, "Nike"));
        products.add(new Product(8L, "Adidas Jacket", "Sports jacket", 180.0, "Fashion", 0, "Adidas"));
        products.add(new Product(9L, "Logitech Mouse", "Wireless mouse", 50.0, "Accessories", 30, "Logitech"));
        products.add(new Product(10L, "Canon Camera", "DSLR camera", 700.0, "Electronics", 4, "Canon"));
    }

    // GET all products (with pagination)
    @GetMapping
    public List<Product> getAll(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int limit) {
        int start = page * limit;
        int end = Math.min(start + limit, products.size());
        return products.subList(start, end);
    }

    // GET by ID
    @GetMapping("/{productId}")
    public ResponseEntity<Product> getById(@PathVariable Long productId) {
        return products.stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // By category
    @GetMapping("/category/{category}")
    public List<Product> getByCategory(@PathVariable String category) {
        return products.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // By brand
    @GetMapping("/brand/{brand}")
    public List<Product> getByBrand(@PathVariable String brand) {
        return products.stream()
                .filter(p -> p.getBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    // Search by keyword
    @GetMapping("/search")
    public List<Product> search(@RequestParam String keyword) {
        return products.stream()
                .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()) ||
                             p.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Price range
    @GetMapping("/price-range")
    public List<Product> priceRange(@RequestParam Double min, @RequestParam Double max) {
        return products.stream()
                .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                .collect(Collectors.toList());
    }

    // In stock
    @GetMapping("/in-stock")
    public List<Product> inStock() {
        return products.stream()
                .filter(p -> p.getStockQuantity() > 0)
                .collect(Collectors.toList());
    }

    // POST new product
    @PostMapping
    public ResponseEntity<Product> add(@RequestBody Product product) {
        products.add(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    // PUT update product
    @PutMapping("/{productId}")
    public ResponseEntity<Product> update(@PathVariable Long productId,
                                          @RequestBody Product updated) {
        for (Product p : products) {
            if (p.getProductId().equals(productId)) {
                p.setName(updated.getName());
                p.setDescription(updated.getDescription());
                p.setPrice(updated.getPrice());
                p.setCategory(updated.getCategory());
                p.setBrand(updated.getBrand());
                p.setStockQuantity(updated.getStockQuantity());
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    // PATCH stock
    @PatchMapping("/{productId}/stock")
    public ResponseEntity<Product> updateStock(@PathVariable Long productId,
                                               @RequestParam int quantity) {
        for (Product p : products) {
            if (p.getProductId().equals(productId)) {
                p.setStockQuantity(quantity);
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE product
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(@PathVariable Long productId) {
        products.removeIf(p -> p.getProductId().equals(productId));
        return ResponseEntity.noContent().build();
    }
}