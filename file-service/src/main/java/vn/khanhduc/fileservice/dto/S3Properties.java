package vn.khanhduc.fileservice.dto;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "aws.s3")
@Data
public class S3Properties {
    private String bucketName;
    private String accessKey;
    private String secretKey;
    private long maxFileSize = 1024 * 1024 * 300;
    private String region;
}
