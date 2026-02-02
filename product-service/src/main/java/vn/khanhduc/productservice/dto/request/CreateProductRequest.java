package vn.khanhduc.productservice.dto.request;

import lombok.Getter;
import vn.khanhduc.productservice.entity.MediaProduct;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class CreateProductRequest {
    private String name;
    private String description;
    private BigDecimal price;
    private List<MediaProduct> mediaProducts;
}
