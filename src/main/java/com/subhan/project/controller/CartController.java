package com.subhan.project.controller;

import com.subhan.project.dto.AddToCartRequest;
import com.subhan.project.model.CartItem;
import com.subhan.project.model.Product;
import com.subhan.project.repository.ProductRepository;
import com.subhan.project.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final ProductRepository productRepository;

    public CartController(CartService cartService, ProductRepository productRepository) {
        this.cartService = cartService;
        this.productRepository = productRepository;
    }

    @PostMapping("/add")
    public CartItem addToCart(@RequestBody AddToCartRequest request) {
        return cartService.addToCart(request);
    }

    @GetMapping("/{userId}")
    public List<Map<String, Object>> getCart(@PathVariable String userId) {
        List<CartItem> items = cartService.getCartForUser(userId);

        return items.stream().map(item -> {
            Map<String, Object> result = new HashMap<>();
            result.put("id", item.getId());
            result.put("userId", item.getUserId());
            result.put("productId", item.getProductId());
            result.put("quantity", item.getQuantity());

            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            productOpt.ifPresent(product -> {
                Map<String, Object> productInfo = new HashMap<>();
                productInfo.put("id", product.getId());
                productInfo.put("name", product.getName());
                productInfo.put("price", product.getPrice());
                result.put("product", productInfo);
            });

            return result;
        }).toList();
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Map<String, String>> clearCart(@PathVariable String userId) {
        cartService.clearCartForUser(userId);
        Map<String, String> body = new HashMap<>();
        body.put("message", "Cart cleared successfully");
        return ResponseEntity.ok(body);
    }
}

