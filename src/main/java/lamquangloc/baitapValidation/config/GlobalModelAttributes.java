package lamquangloc.baitapValidation.config;

import jakarta.servlet.http.HttpSession;
import lamquangloc.baitapValidation.model.CartItem;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

@ControllerAdvice
public class GlobalModelAttributes {

    @SuppressWarnings("unchecked")
    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        Object cartObj = session.getAttribute("CART_SESSION");
        if (cartObj == null) {
            return 0;
        }

        Map<Long, CartItem> cart = (Map<Long, CartItem>) cartObj;
        return cart.values().stream().mapToInt(CartItem::getQuantity).sum();
    }
}
