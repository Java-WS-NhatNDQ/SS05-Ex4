package com.re.ex4.controller;

import com.re.ex4.entity.Product;
import com.re.ex4.entity.request.ProductRequestDto;
import com.re.ex4.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;

    @GetMapping("")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(service.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductDetail(@PathVariable Long id) {
        Product detail = service.getProductDetail(id);
        if (detail == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(detail);
    }

    @PostMapping("")
    public ResponseEntity<?> createProduct(@RequestBody ProductRequestDto request) {
        if (request.getName() == null || request.getName().isEmpty() || request.getPrice() == null || request.getPrice() <= 0) {
            return ResponseEntity.badRequest().body("Name and price are required");
        }

        Product saved = service.saveProduct(Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .build());

        URI location = URI.create("/products/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody ProductRequestDto request) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        Product updated = service.updateProduct(id, Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .build());

        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Product> patchProduct(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        Product updt = Product.builder().id(id).build();

        for (String key : updates.keySet()) {
            if (key.equals("name")) {
                updt.setName((String) updates.get(key));
            } else if (key.equals("price")) {
                updt.setPrice(Double.valueOf(updates.get(key).toString()));
            }
        }

        service.saveProduct(updt);
        return ResponseEntity.ok(service.getProductDetail(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        service.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
