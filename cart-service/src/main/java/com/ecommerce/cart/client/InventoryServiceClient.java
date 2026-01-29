package com.ecommerce.cart.client;

import com.ecommerce.cart.dto.InventoryCheckDTO;
import com.ecommerce.cart.dto.InventoryCheckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service")
public interface InventoryServiceClient {
    @PostMapping("/api/inventory/check")
    InventoryCheckResponse checkInventory(@RequestBody InventoryCheckDTO checkDTO);
}
