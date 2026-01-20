package com.subhan.project.service;

import com.subhan.project.dto.AddToCartRequest;
import com.subhan.project.model.CartItem;
import com.subhan.project.model.Product;
import com.subhan.project.repository.CartItemRepository;
import com.subhan.project.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public CartItem addToCart(AddToCartRequest request) {
        Optional<Product> productOpt = productRepository.findById(request.getProductId());
        if (productOpt.isEmpty()) {
            throw new IllegalArgumentException("Product not found: " + request.getProductId());
        }

        List<CartItem> userCartItems = cartItemRepository.findByUserId(request.getUserId());

        for (CartItem item : userCartItems) {
            if (item.getProductId().equals(request.getProductId())) {
                item.setQuantity(item.getQuantity() + request.getQuantity());
                return cartItemRepository.save(item);
            }
        }

        CartItem newItem = new CartItem();
        newItem.setUserId(request.getUserId());
        newItem.setProductId(request.getProductId());
        newItem.setQuantity(request.getQuantity());
        return cartItemRepository.save(newItem);
    }

    public List<CartItem> getCartForUser(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public void clearCartForUser(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}

