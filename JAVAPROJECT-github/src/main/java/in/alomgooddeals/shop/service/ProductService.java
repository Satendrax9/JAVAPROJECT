package in.alomgooddeals.shop.service;

import in.alomgooddeals.shop.dao.ProductDao;
import in.alomgooddeals.shop.exception.BadRequestException;
import in.alomgooddeals.shop.exception.ResourceNotFoundException;
import in.alomgooddeals.shop.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
/**
 * Business service for catalog querying, search validation, and admin CRUD operations.
 */
public class ProductService {

    private final ProductDao productDao;

    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }

    public List<Product> listAll() {
        return productDao.findAllActive();
    }

    public List<Product> listByCategory(String category) {
        return productDao.findByCategory(category);
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().length() < 2) {
            throw new BadRequestException("Search text must have at least 2 characters");
        }
        return productDao.search(keyword.trim());
    }

    public Product getById(long id) {
        return productDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }

    public Product create(Product p) {
        validate(p);
        long id = productDao.insert(p);
        return getById(id);
    }

    public Product update(long id, Product p) {
        getById(id);                       // throws if it does not exist
        validate(p);
        p.setId(id);
        productDao.update(p);
        return getById(id);
    }

    public void remove(long id) {
        if (productDao.deactivate(id) == 0) {
            throw new ResourceNotFoundException("Product " + id + " not found");
        }
    }

    private void validate(Product p) {
        if (p.getName() == null || p.getName().isBlank()) {
            throw new BadRequestException("Product name is required");
        }
        if (p.getPrice() == null || p.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Price cannot be negative");
        }
        if (p.getStock() < 0) {
            throw new BadRequestException("Stock cannot be negative");
        }
    }
}
