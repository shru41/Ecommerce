package com.ecommerce.order.client;

import com.ecommerce.order.dto.CartDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "cart-service")
public interface CartServiceClient {
    @GetMapping("/api/cart/user/{userId}")
    CartDTO getCart(@PathVariable Long userId);
}
