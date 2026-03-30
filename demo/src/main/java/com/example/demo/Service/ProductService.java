package com.example.demo.Service;

import com.example.demo.Model.Product;
import com.example.demo.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAll() { return productRepository.findAll(); }
    public void add(Product product) { productRepository.save(product); }
    public Product getById(int id) { return productRepository.findById(id).orElse(null); }
    public void update(Product product) { productRepository.save(product); }
    public void delete(int id) { productRepository.deleteById(id); }

    // HÀM MỚI BỔ SUNG: Xử lý Tìm kiếm, Lọc, Sắp xếp và Phân trang
    public Page<Product> getProductsWithPaginationAndSort(String keyword, Integer categoryId, int pageNo, String sortField, String sortDir) {
        // Xử lý sắp xếp (Tăng dần / Giảm dần)
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();

        // Phân trang: Mặc định 5 sản phẩm 1 trang. Chú ý: Spring Data JPA đếm trang từ 0
        Pageable pageable = PageRequest.of(pageNo - 1, 5, sort);

        // Xử lý keyword null
        if (keyword == null) keyword = "";

        return productRepository.searchAndFilter(keyword, categoryId, pageable);
    }
}