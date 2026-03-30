package lamquangloc.baitapValidation.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class CartItem implements Serializable {
    private Long productId;
    private String productName;
    private long price;
    private String image;
    private int quantity;

    public long getTotal() {
        return price * quantity;
    }
}
