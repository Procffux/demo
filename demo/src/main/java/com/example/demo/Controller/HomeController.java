package com.example.demo.Controller;

import com.example.demo.Model.Product;
import com.example.demo.Service.CategoryService;
import com.example.demo.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    // Mapping trang chủ để hiển thị danh sách sản phẩm cho khách
    @GetMapping("/")
    public String viewHomePage(Model model,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "categoryId", required = false) Integer categoryId,
                               @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
                               @RequestParam(value = "sortField", defaultValue = "price") String sortField,
                               @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir) {

        // Gọi service lấy dữ liệu
        Page<Product> page = productService.getProductsWithPaginationAndSort(keyword, categoryId, pageNo, sortField, sortDir);

        // Đẩy dữ liệu ra View
        model.addAttribute("listProducts", page.getContent());
        model.addAttribute("categories", categoryService.getAllCategories()); // Cho dropdown lọc

        // Dữ liệu phục vụ phân trang
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        // Dữ liệu phục vụ giữ trạng thái trên URL (khi next trang vẫn nhớ filter)
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);

        // Sẽ trả về file index.html (hoặc home.html) trong thư mục templates
        return "index";
    }
}