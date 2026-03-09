package lamquangloc.baitapValidation.service;

import lamquangloc.baitapValidation.model.Category;
import lamquangloc.baitapValidation.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public void saveCategory(Category category) {
        categoryRepository.save(category);
    }

    public Category getCategoryById(Integer id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public void deleteCategory(Integer id) {
        categoryRepository.deleteById(id);
    }

    @PostConstruct
    public void init() {
        if (categoryRepository.count() == 0) {
            Category c1 = new Category();
            c1.setName("Điện thoại");
            Category c2 = new Category();
            c2.setName("Laptop");
            categoryRepository.save(c1);
            categoryRepository.save(c2);
        }
    }
}
