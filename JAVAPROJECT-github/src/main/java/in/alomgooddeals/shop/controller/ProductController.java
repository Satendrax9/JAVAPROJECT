package in.alomgooddeals.shop.controller;

import in.alomgooddeals.shop.model.Product;
import in.alomgooddeals.shop.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
/**
 * REST controller managing the IT hardware catalog: public browsing/search
 * and admin-restricted product creation, updates, and soft deletion.
 */
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String category,
                              @RequestParam(required = false, name = "q") String query) {
        if (query != null) {
            return productService.search(query);
        }
        if (category != null) {
            return productService.listByCategory(category);
        }
        return productService.listAll();
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable long id) {
        return productService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(product));
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable long id, @RequestBody Product product) {
        return productService.update(id, product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        productService.remove(id);
        return ResponseEntity.noContent().build();
    }
}
