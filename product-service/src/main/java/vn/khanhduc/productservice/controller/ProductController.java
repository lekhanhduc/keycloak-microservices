package vn.khanhduc.productservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.khanhduc.productservice.dto.request.CreateProductRequest;
import vn.khanhduc.productservice.dto.response.ApiResponse;
import vn.khanhduc.productservice.dto.response.CreateProductResponse;
import vn.khanhduc.productservice.service.ProductService;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    ApiResponse<CreateProductResponse> createProduct(@RequestBody CreateProductRequest request) {
        var result = productService.createProduct(request);
        return ApiResponse.<CreateProductResponse>builder()
                .code(HttpStatus.OK.value())
                .message("Product created successfully")
                .result(result)
                .build();
    }

}
