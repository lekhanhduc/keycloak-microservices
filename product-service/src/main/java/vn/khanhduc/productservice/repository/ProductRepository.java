package vn.khanhduc.productservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.khanhduc.productservice.entity.Product;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
}
