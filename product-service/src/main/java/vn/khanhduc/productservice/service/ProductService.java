package vn.khanhduc.productservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.khanhduc.productservice.dto.request.CreateProductRequest;
import vn.khanhduc.productservice.dto.response.CreateProductResponse;
import vn.khanhduc.productservice.entity.Product;
import vn.khanhduc.productservice.repository.ProductRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    public CreateProductResponse createProduct(CreateProductRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .mediaProducts(request.getMediaProducts())
                .build();

        productRepository.save(product);


        log.info("Product created: {}", product.getName());

        return CreateProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .mediaProducts(product.getMediaProducts())
                .createdAt(product.getCreatedAt())
                .build();
    }

}
