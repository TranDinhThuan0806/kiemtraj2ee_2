package com.example.springsecurity.controller;

import com.example.springsecurity.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.springsecurity.model.Product;
import com.example.springsecurity.service.ProductService;
import com.example.springsecurity.service.CategoryService;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CartService cartService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @GetMapping
    public String listProducts(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "sort", required = false) String sortDir,
            Model model, HttpSession session) {

        int pageSize = 5;
        Page<Product> productPage = productService.searchProducts(keyword, categoryId, page, pageSize, sortDir);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sort", sortDir);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));

        return "product/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/add";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute("product") Product product,
                              @RequestParam("category") Long categoryId,
                              @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) throws IOException {

        product.setCategory(categoryService.getCategoryById(categoryId));

        // Handle file upload
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = saveUploadedFile(imageFile);
            product.setImage("/uploads/" + fileName);
        }

        productService.saveProduct(product);
        return "redirect:/products";
    }

    @PostMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "product/edit";
    }

    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable("id") Long id,
                                @ModelAttribute("product") Product product,
                                @RequestParam("category") Long categoryId,
                                @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) throws IOException {

        product.setId(id);
        product.setCategory(categoryService.getCategoryById(categoryId));

        // Handle file upload - keep old image if no new file uploaded
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = saveUploadedFile(imageFile);
            product.setImage("/uploads/" + fileName);
        } else if (product.getImage() == null || product.getImage().isEmpty()) {
            // Keep old image
            Product oldProduct = productService.getProductById(id);
            if (oldProduct != null) {
                product.setImage(oldProduct.getImage());
            }
        }

        productService.saveProduct(product);
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id) {
        productService.deleteProduct(id);
        return "redirect:/products";
    }

    private String saveUploadedFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFileName = file.getOriginalFilename();
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString() + extension;

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }
}
