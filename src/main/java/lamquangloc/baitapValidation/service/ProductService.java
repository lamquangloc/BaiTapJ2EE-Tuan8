package lamquangloc.baitapValidation.service;

import lamquangloc.baitapValidation.model.Product;
import lamquangloc.baitapValidation.repository.CategoryRepository;
import lamquangloc.baitapValidation.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Page<Product> getProducts(String keyword, Integer categoryId, int page, int size, String sort) {
        Sort sortBy = Sort.by("id").ascending();
        if ("priceAsc".equalsIgnoreCase(sort)) {
            sortBy = Sort.by("price").ascending();
        } else if ("priceDesc".equalsIgnoreCase(sort)) {
            sortBy = Sort.by("price").descending();
        }

        Pageable pageable = PageRequest.of(page, size, sortBy);
        String safeKeyword = keyword == null ? "" : keyword.trim();

        if (!safeKeyword.isEmpty() && categoryId != null) {
            return productRepository.findByNameContainingIgnoreCaseAndCategory_Id(safeKeyword, categoryId, pageable);
        }
        if (!safeKeyword.isEmpty()) {
            return productRepository.findByNameContainingIgnoreCase(safeKeyword, pageable);
        }
        if (categoryId != null) {
            return productRepository.findByCategory_Id(categoryId, pageable);
        }
        return productRepository.findAll(pageable);
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product getProductById(int id) {
        return productRepository.findById((long) id).orElse(null);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public void deleteProduct(int id) {
        productRepository.deleteById((long) id);
    }

    // Kept from original to support image assignments visually
    public void updateImage(Product newProduct, MultipartFile imageProduct) {
        if (imageProduct == null || imageProduct.isEmpty()) {
            return;
        }

        String contentType = imageProduct.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Tệp tải lên không phải là hình ảnh!");
        }

        try {
            Path dirImages = Paths.get("static/images");
            if (!Files.exists(dirImages)) {
                Files.createDirectories(dirImages);
            }
            String newFileName = UUID.randomUUID() + "_" + imageProduct.getOriginalFilename();
            Path pathFileUpload = dirImages.resolve(newFileName);
            Files.copy(imageProduct.getInputStream(), pathFileUpload, StandardCopyOption.REPLACE_EXISTING);
            newProduct.setImage(newFileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
