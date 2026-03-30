package com.example.demo.Controller;

import com.example.demo.Model.*;
import com.example.demo.Repository.AccountRepository;
import com.example.demo.Repository.OrderDetailRepository;
import com.example.demo.Repository.OrderRepository;
import com.example.demo.Service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired private ProductService productService;
    @Autowired private OrderRepository orderRepository;
    @Autowired private OrderDetailRepository orderDetailRepository;
    @Autowired private AccountRepository accountRepository;

    // CÂU 5: Thêm vào giỏ hàng (Lưu session, có quantity)
    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") int productId,
                            @RequestParam("quantity") int quantity,
                            HttpSession session) {
        Product product = productService.getById(productId);
        if (product != null) {
            Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
            if (cart == null) cart = new HashMap<>();

            if (cart.containsKey(productId)) {
                CartItem item = cart.get(productId);
                item.setQuantity(item.getQuantity() + quantity);
            } else {
                cart.put(productId, new CartItem(product.getId(), product.getName(), product.getPrice(), quantity));
            }
            session.setAttribute("cart", cart);
        }
        return "redirect:/"; // Quay lại trang chủ
    }

    // CÂU 6: Xây dựng trang giỏ hàng
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();

        double total = cart.values().stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("totalPrice", total);
        return "cart";
    }

    // CÂU 7: Xây dựng chức năng Đặt hàng (Checkout)
    @PostMapping("/checkout")
    public String checkout(HttpSession session, Principal principal) {
        if (principal == null) return "redirect:/login";

        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        Account account = accountRepository.findByLoginName(principal.getName()).orElse(null);

        // 1. Tạo Order
        double total = cart.values().stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
        Order order = new Order();
        order.setAccount(account);
        order.setTotalAmount(total);
        orderRepository.save(order);

        // 2. Lưu Order Detail
        for (CartItem item : cart.values()) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(productService.getById(item.getProductId()));
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQuantity());
            orderDetailRepository.save(detail);
        }

        // 3. Xóa giỏ hàng
        session.removeAttribute("cart");

        // 👇 SỬA DÒNG NÀY: Thay vì chuyển về trang chủ, ta chuyển hướng đến trang Order Success
        return "redirect:/cart/order-success";
    }

    // 👇 THÊM HÀM NÀY: Để nhận request và hiển thị giao diện đặt hàng thành công
    @GetMapping("/order-success")
    public String orderSuccess() {
        return "order-success"; // Trỏ tới file order-success.html
    }

    // CÂU 6 (Nâng cấp): Cập nhật số lượng sản phẩm từ trang giỏ hàng
    @PostMapping("/update")
    public String updateQuantity(@RequestParam("productId") int productId,
                                 @RequestParam("quantity") int quantity,
                                 HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart != null && cart.containsKey(productId)) {
            CartItem item = cart.get(productId);

            // Nếu số lượng <= 0, coi như xóa; nếu không thì cập nhật
            if (quantity <= 0) {
                cart.remove(productId);
            } else {
                item.setQuantity(quantity);
            }
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart"; // Quay lại trang giỏ hàng để thấy thay đổi
    }

    // CÂU 6 (Nâng cấp): Xóa hẳn một sản phẩm khỏi giỏ
    @GetMapping("/remove/{id}")
    public String removeItem(@PathVariable("id") int productId, HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart != null && cart.containsKey(productId)) {
            cart.remove(productId);
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }
}