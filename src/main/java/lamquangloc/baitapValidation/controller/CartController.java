package lamquangloc.baitapValidation.controller;

import jakarta.servlet.http.HttpSession;
import lamquangloc.baitapValidation.model.CartItem;
import lamquangloc.baitapValidation.model.Order;
import lamquangloc.baitapValidation.model.OrderDetail;
import lamquangloc.baitapValidation.model.Product;
import lamquangloc.baitapValidation.repository.OrderDetailRepository;
import lamquangloc.baitapValidation.repository.OrderRepository;
import lamquangloc.baitapValidation.service.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    private static final String CART_SESSION_KEY = "CART_SESSION";

    private final ProductService productService;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    public CartController(ProductService productService,
                          OrderRepository orderRepository,
                          OrderDetailRepository orderDetailRepository) {
        this.productService = productService;
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {
        if (quantity < 1) {
            quantity = 1;
        }

        Product product = productService.getProductById(productId);
        if (product == null) {
            return "redirect:/products";
        }

        Map<Long, CartItem> cart = getCart(session);
        CartItem item = cart.get(productId);
        if (item == null) {
            item = new CartItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setImage(product.getImage());
            item.setQuantity(quantity);
            cart.put(productId, item);
        } else {
            item.setQuantity(item.getQuantity() + quantity);
        }

        session.setAttribute(CART_SESSION_KEY, cart);
        return "redirect:/products";
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, CartItem> cart = getCart(session);
        List<CartItem> items = new ArrayList<>(cart.values());
        long grandTotal = items.stream().mapToLong(CartItem::getTotal).sum();

        model.addAttribute("cartItems", items);
        model.addAttribute("grandTotal", grandTotal);
        return "cart/list";
    }

    @PostMapping("/update/{productId}")
    public String updateQuantity(@PathVariable Long productId,
                                 @RequestParam int quantity,
                                 HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        CartItem item = cart.get(productId);
        if (item != null) {
            if (quantity <= 0) {
                cart.remove(productId);
            } else {
                item.setQuantity(quantity);
            }
        }
        session.setAttribute(CART_SESSION_KEY, cart);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String removeItem(@PathVariable Long productId, HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(productId);
        session.setAttribute(CART_SESSION_KEY, cart);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(HttpSession session, Authentication authentication, Model model) {
        Map<Long, CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        Order order = new Order();
        order.setUsername(authentication != null ? authentication.getName() : "unknown");
        order.setCreatedAt(LocalDateTime.now());
        order.setTotalAmount(cart.values().stream().mapToLong(CartItem::getTotal).sum());
        Order savedOrder = orderRepository.save(order);

        for (CartItem item : cart.values()) {
            Product product = productService.getProductById(item.getProductId());
            if (product == null) {
                continue;
            }
            OrderDetail detail = new OrderDetail();
            detail.setOrder(savedOrder);
            detail.setProduct(product);
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQuantity());
            detail.setTotal(item.getTotal());
            orderDetailRepository.save(detail);
        }

        session.removeAttribute(CART_SESSION_KEY);
        model.addAttribute("order", savedOrder);
        return "order/success";
    }

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        Object sessionCart = session.getAttribute(CART_SESSION_KEY);
        if (sessionCart == null) {
            Map<Long, CartItem> newCart = new LinkedHashMap<>();
            session.setAttribute(CART_SESSION_KEY, newCart);
            return newCart;
        }
        return (Map<Long, CartItem>) sessionCart;
    }
}
