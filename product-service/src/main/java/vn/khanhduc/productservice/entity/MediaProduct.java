package vn.khanhduc.productservice.entity;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class MediaProduct {
    private String name;
    private String url;
    private String contentType;
    private Integer displayOrder;
}
