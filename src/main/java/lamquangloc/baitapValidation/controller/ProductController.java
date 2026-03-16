package lamquangloc.baitapValidation.controller;

import jakarta.validation.Valid;
import lamquangloc.baitapValidation.model.Category;
import lamquangloc.baitapValidation.model.Product;
import lamquangloc.baitapValidation.service.CategoryService;
import lamquangloc.baitapValidation.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public String listProducts(Model model) {
        List<Product> productList = productService.getAllProducts();
        model.addAttribute("products", productList);
        return "product/list"; // list.html trong templates/product
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Product product = new Product();
        product.setCategory(new Category());
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/add";
    }

    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("product") Product product, BindingResult result,
                         @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return product.getId() != null ? "product/edit" : "product/add";
        }

        if (imageProduct != null && !imageProduct.isEmpty()) {
            productService.updateImage(product, imageProduct); // Xử lý ảnh
        } else if (product.getId() != null) {
            Product existingProduct = productService.getProductById(product.getId().intValue());
            if (existingProduct != null && existingProduct.getImage() != null) {
                product.setImage(existingProduct.getImage());
            }
        }
        
        // Cần set đầy đủ thông tin category
        if (product.getCategory() != null) {
            Category selectedCategory = categoryService.getCategoryById(product.getCategory().getId());
            product.setCategory(selectedCategory);
        }
        productService.saveProduct(product);
        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Product find = productService.getProductById(id);
        if (find == null) {
            return "error/404"; // Trang lỗi tùy chỉnh
        }
        model.addAttribute("product", find);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/edit";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") Integer id) {
        productService.deleteProduct(id);
        return "redirect:/products";
    }
}
