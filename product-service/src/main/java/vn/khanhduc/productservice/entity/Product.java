package vn.khanhduc.productservice.entity;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.util.List;

@Document(collection = "products")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Product extends BaseEntity{

    private String name;

    private String description;

    private BigDecimal price;

    private List<MediaProduct> mediaProducts;

}
