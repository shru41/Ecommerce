package com.ecommerce.client.controller;

import com.ecommerce.client.dto.*;
import com.ecommerce.client.service.ApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import reactor.core.publisher.Mono;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ApiService apiService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        String token = (String) session.getAttribute("token");
        if (token == null) {
            return "redirect:/login";
        }
        return "redirect:/products";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, 
                       @RequestParam String password,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        try {
            LoginResponse response = apiService.login(username, password).block();
            if (response != null && response.getToken() != null) {
                session.setAttribute("token", response.getToken());
                session.setAttribute("userId", response.getId());
                session.setAttribute("username", response.getUsername());
                session.setAttribute("roles", response.getRoles());
                return "redirect:/products";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Invalid credentials");
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("error", "Login failed");
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam String email,
                          @RequestParam String firstName,
                          @RequestParam String lastName,
                          RedirectAttributes redirectAttributes) {
        try {
            UserDTO userDTO = new UserDTO();
            userDTO.setUsername(username);
            userDTO.setEmail(email);
            userDTO.setFirstName(firstName);
            userDTO.setLastName(lastName);
            
            UserDTO created = apiService.register(userDTO, password).block();
            if (created != null) {
                redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
                return "redirect:/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Registration failed: " + e.getMessage());
            return "redirect:/register";
        }
        return "redirect:/register";
    }

    @GetMapping("/products")
    public String products(@RequestParam(required = false) Long categoryId,
                           Model model,
                           HttpSession session) {
        String token = (String) session.getAttribute("token");
        if (token == null) {
            return "redirect:/login";
        }

        try {
            List<CategoryDTO> categories = apiService.getCategories(true).block();
            List<ProductDTO> products = apiService.getProducts(categoryId, true).block();
            
            model.addAttribute("categories", categories);
            model.addAttribute("products", products);
            model.addAttribute("selectedCategory", categoryId);
            return "products";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading products: " + e.getMessage());
            return "products";
        }
    }

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        String token = (String) session.getAttribute("token");
        Long userId = (Long) session.getAttribute("userId");
        
        if (token == null || userId == null) {
            return "redirect:/login";
        }

        try {
            CartDTO cart = apiService.getCart(userId, token).block();
            model.addAttribute("cart", cart);
            return "cart";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading cart: " + e.getMessage());
            return "cart";
        }
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                           @RequestParam Integer quantity,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        String token = (String) session.getAttribute("token");
        Long userId = (Long) session.getAttribute("userId");
        
        if (token == null || userId == null) {
            return "redirect:/login";
        }

        try {
            apiService.addToCart(userId, productId, quantity, token).block();
            redirectAttributes.addFlashAttribute("success", "Product added to cart");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding to cart: " + e.getMessage());
        }
        return "redirect:/products";
    }

    @PostMapping("/cart/remove/{itemId}")
    public String removeFromCart(@PathVariable Long itemId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        String token = (String) session.getAttribute("token");
        Long userId = (Long) session.getAttribute("userId");
        
        if (token == null || userId == null) {
            return "redirect:/login";
        }

        try {
            apiService.removeFromCart(userId, itemId, token).block();
            redirectAttributes.addFlashAttribute("success", "Item removed from cart");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error removing item: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(Model model, HttpSession session) {
        String token = (String) session.getAttribute("token");
        Long userId = (Long) session.getAttribute("userId");
        
        if (token == null || userId == null) {
            return "redirect:/login";
        }

        try {
            CartDTO cart = apiService.getCart(userId, token).block();
            List<AddressDTO> addresses = apiService.getUserAddresses(userId, token).block();
            
            model.addAttribute("cart", cart);
            model.addAttribute("addresses", addresses);
            return "checkout";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading checkout: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping("/checkout")
    public String placeOrder(@RequestParam Long addressId,
                            @RequestParam String paymentMethod,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        String token = (String) session.getAttribute("token");
        Long userId = (Long) session.getAttribute("userId");
        
        if (token == null || userId == null) {
            return "redirect:/login";
        }

        try {
            // Validate cart first
            InventoryCheckResponse validation = apiService.validateCart(userId, token).block();
            if (validation == null || !validation.getAvailable()) {
                redirectAttributes.addFlashAttribute("error", 
                    "Some items are out of stock. Please update your cart.");
                return "redirect:/cart";
            }

            OrderDTO order = apiService.createOrder(userId, addressId, paymentMethod, token).block();
            redirectAttributes.addFlashAttribute("success", "Order placed successfully! Order ID: " + order.getId());
            return "redirect:/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error placing order: " + e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/orders")
    public String orders(Model model, HttpSession session) {
        String token = (String) session.getAttribute("token");
        Long userId = (Long) session.getAttribute("userId");
        
        if (token == null || userId == null) {
            return "redirect:/login";
        }

        try {
            List<OrderDTO> orders = apiService.getUserOrders(userId, token).block();
            model.addAttribute("orders", orders);
            return "orders";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading orders: " + e.getMessage());
            return "orders";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
