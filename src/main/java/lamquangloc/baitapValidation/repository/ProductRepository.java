package lamquangloc.baitapValidation.repository;

import lamquangloc.baitapValidation.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
	Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

	Page<Product> findByCategory_Id(Integer categoryId, Pageable pageable);

	Page<Product> findByNameContainingIgnoreCaseAndCategory_Id(String keyword, Integer categoryId, Pageable pageable);
}
