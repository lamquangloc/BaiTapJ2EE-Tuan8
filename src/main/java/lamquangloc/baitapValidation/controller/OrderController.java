package lamquangloc.baitapValidation.controller;

import lamquangloc.baitapValidation.model.Order;
import lamquangloc.baitapValidation.repository.OrderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping
    public String listOrders(Authentication authentication, Model model) {
        if (authentication == null) {
            model.addAttribute("orders", Collections.emptyList());
            model.addAttribute("isAdmin", false);
            return "order/list";
        }

        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        List<Order> orders = isAdmin
            ? orderRepository.findAllByOrderByCreatedAtDesc()
            : orderRepository.findByUsernameOrderByCreatedAtDesc(authentication.getName());

        model.addAttribute("orders", orders);
        model.addAttribute("isAdmin", isAdmin);
        return "order/list";
    }
}
