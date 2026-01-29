package com.ecommerce.client.service;

import com.ecommerce.client.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiService {

    private final WebClient webClient;

    @Value("${api.gateway.url}")
    private String apiGatewayUrl;

    // Authentication
    public Mono<LoginResponse> login(String username, String password) {
        LoginRequest request = new LoginRequest(username, password);
        return webClient.post()
                .uri("/api/users/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(LoginResponse.class);
    }

    public Mono<UserDTO> register(UserDTO userDTO, String password) {
        return webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/api/users/auth/register")
                        .queryParam("password", password)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(userDTO)
                .retrieve()
                .bodyToMono(UserDTO.class);
    }

    // Products
    public Mono<List<ProductDTO>> getProducts(Long categoryId, Boolean enabled) {
        return webClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/api/products");
                    if (categoryId != null) builder.queryParam("categoryId", categoryId);
                    if (enabled != null) builder.queryParam("enabled", enabled);
                    return builder.build();
                })
                .retrieve()
                .bodyToFlux(ProductDTO.class)
                .collectList();
    }

    public Mono<ProductDTO> getProductById(Long id) {
        return webClient.get()
                .uri("/api/products/{id}", id)
                .retrieve()
                .bodyToMono(ProductDTO.class);
    }

    // Categories
    public Mono<List<CategoryDTO>> getCategories(Boolean enabled) {
        return webClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/api/products/categories");
                    if (enabled != null) builder.queryParam("enabled", enabled);
                    return builder.build();
                })
                .retrieve()
                .bodyToFlux(CategoryDTO.class)
                .collectList();
    }

    // Cart
    public Mono<CartDTO> getCart(Long userId, String token) {
        return webClient.get()
                .uri("/api/cart/user/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(CartDTO.class);
    }

    public Mono<CartDTO> addToCart(Long userId, Long productId, Integer quantity, String token) {
        CartItemDTO item = new CartItemDTO();
        item.setProductId(productId);
        item.setQuantity(quantity);
        
        return webClient.post()
                .uri("/api/cart/user/{userId}/items", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(item)
                .retrieve()
                .bodyToMono(CartDTO.class);
    }

    public Mono<CartDTO> removeFromCart(Long userId, Long itemId, String token) {
        return webClient.delete()
                .uri("/api/cart/user/{userId}/items/{itemId}", userId, itemId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(CartDTO.class);
    }

    public Mono<InventoryCheckResponse> validateCart(Long userId, String token) {
        return webClient.post()
                .uri("/api/cart/user/{userId}/validate", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToMono(InventoryCheckResponse.class);
    }

    // Orders
    public Mono<OrderDTO> createOrder(Long userId, Long addressId, String paymentMethod, String token) {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setUserId(userId);
        request.setAddressId(addressId);
        request.setPaymentMethod(paymentMethod);
        
        return webClient.post()
                .uri("/api/orders")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderDTO.class);
    }

    public Mono<List<OrderDTO>> getUserOrders(Long userId, String token) {
        return webClient.get()
                .uri("/api/orders/user/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToFlux(OrderDTO.class)
                .collectList();
    }

    // Addresses
    public Mono<List<AddressDTO>> getUserAddresses(Long userId, String token) {
        return webClient.get()
                .uri("/api/users/{userId}/addresses", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .bodyToFlux(AddressDTO.class)
                .collectList();
    }

    public Mono<AddressDTO> addAddress(Long userId, AddressDTO addressDTO, String token) {
        return webClient.post()
                .uri("/api/users/{userId}/addresses", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(addressDTO)
                .retrieve()
                .bodyToMono(AddressDTO.class);
    }
}
