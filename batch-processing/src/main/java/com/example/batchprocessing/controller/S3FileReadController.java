package com.example.batchprocessing.controller;

import com.example.batchprocessing.config.S3Properties;
import com.example.batchprocessing.dto.InputRecordDto;
import com.example.batchprocessing.dto.S3FileReadResponse;
import com.example.batchprocessing.service.FileParsingService;
import com.example.batchprocessing.service.S3FileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/s3/files")
public class S3FileReadController {

    private final S3FileService s3FileService;
    private final FileParsingService fileParsingService;
    private final S3Properties s3Properties;

    public S3FileReadController(
            S3FileService s3FileService,
            FileParsingService fileParsingService,
            S3Properties s3Properties
    ) {
        this.s3FileService = s3FileService;
        this.fileParsingService = fileParsingService;
        this.s3Properties = s3Properties;
    }

    @GetMapping("/read")
    public S3FileReadResponse readFile(@RequestParam String key) {
        byte[] fileContent = s3FileService.downloadFile(key);
        List<InputRecordDto> rows = fileParsingService.parse(key, fileContent);

        return new S3FileReadResponse(
                s3Properties.bucket(),
                key,
                fileParsingService.detectFileType(key),
                rows.size(),
                rows
        );
    }
}
