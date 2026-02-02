package vn.khanhduc.fileservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import vn.khanhduc.fileservice.dto.S3Properties;
import vn.khanhduc.fileservice.dto.response.FileMetaDataResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {

    private final S3Client s3Client;
    private final S3Properties s3Properties;

    public List<FileMetaDataResponse> uploadFileSync(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            log.warn("Upload files is null or empty");
            return new ArrayList<>();
        }

        List<FileMetaDataResponse> fileMetaData = new ArrayList<>();

        for (int i = 0; i < files.size(); i++) {
            MultipartFile file = files.get(i);
            validateUploadFile(file);

            try {
                String imageUrl = uploadFileToS3(file);

                FileMetaDataResponse metaData = FileMetaDataResponse.builder()
                        .name(file.getOriginalFilename())
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .url(imageUrl)
                        .displayOrder(i + 1)
                        .build();

                fileMetaData.add(metaData);
            } catch (IOException e) {
                log.error("Failed to upload file error: {}", e.getMessage());
                throw new RuntimeException("Failed to upload file error: " + e.getMessage());
            }
        }
        return fileMetaData;
    }

    private String uploadFileToS3(MultipartFile file) throws IOException {

        String bucket = s3Properties.getBucketName();
        String region = s3Properties.getRegion();

        String key = generateKeyName(file);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();

        RequestBody requestBody = RequestBody.fromBytes(file.getBytes());
        s3Client.putObject(putObjectRequest, requestBody);

        log.info("Successfully uploaded file: {} to bucket: {}", key, bucket);

        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucket, region, key);
    }

    private void validateUploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            log.warn("Skipping empty file: {}", file.getOriginalFilename());
            return;
        }

        if (file.getSize() > s3Properties.getMaxFileSize()) {
            log.warn("Upload file size is greater than s3 file size");
            throw new RuntimeException("Upload file size is greater than s3 file size");
        }
    }

    public static String generateKeyName(MultipartFile file) {
        String originalFilename = Objects.requireNonNull(file.getOriginalFilename());
        return UUID.randomUUID() + "_" + originalFilename
                .substring(originalFilename.lastIndexOf("."));
    }
}
