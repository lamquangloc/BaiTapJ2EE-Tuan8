package lamquangloc.baitapValidation.repository;

import lamquangloc.baitapValidation.model.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
}
