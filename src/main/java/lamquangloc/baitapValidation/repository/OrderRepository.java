package lamquangloc.baitapValidation.repository;

import lamquangloc.baitapValidation.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

	@EntityGraph(attributePaths = {"orderDetails", "orderDetails.product"})
	List<Order> findByUsernameOrderByCreatedAtDesc(String username);

	@EntityGraph(attributePaths = {"orderDetails", "orderDetails.product"})
	List<Order> findAllByOrderByCreatedAtDesc();
}
