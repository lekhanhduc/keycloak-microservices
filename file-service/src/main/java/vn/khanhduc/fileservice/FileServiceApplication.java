package vn.khanhduc.fileservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import vn.khanhduc.fileservice.dto.S3Properties;

@SpringBootApplication
@EnableDiscoveryClient
@EnableConfigurationProperties(S3Properties.class)
public class FileServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileServiceApplication.class, args);
    }

}
