package vn.khanhduc.fileservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.khanhduc.fileservice.dto.response.ApiResponse;
import vn.khanhduc.fileservice.dto.response.FileMetaDataResponse;
import vn.khanhduc.fileservice.service.FileService;
import java.util.List;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping
    ApiResponse<List<FileMetaDataResponse>> uploadMedia(@RequestParam List<MultipartFile> files) {
        var result = fileService.uploadFileSync(files);
        return ApiResponse.<List<FileMetaDataResponse>>builder()
                .code(HttpStatus.OK.value())
                .message("File uploaded successfully")
                .result(result)
                .build();
    }

}
