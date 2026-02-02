package vn.khanhduc.productservice.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import vn.khanhduc.productservice.entity.MediaProduct;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class CreateProductResponse {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private List<MediaProduct> mediaProducts;
    private LocalDateTime createdAt;
}
