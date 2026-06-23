package com.booktrade.controller;

import com.booktrade.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(defaultValue = "common") String folder) {
        var url = fileService.uploadFile(file, folder);
        return ResponseEntity.ok(url);
    }

    @GetMapping("/{folder}/{fileName}")
    public ResponseEntity<byte[]> getFile(@PathVariable String folder,
                                          @PathVariable String fileName) {
        try {
            var objectName = folder + "/" + fileName;
            try (var in = fileService.getFile(objectName);
                 var out = new ByteArrayOutputStream()) {
                var buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                var headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                headers.setCacheControl("public, max-age=86400");
                return ResponseEntity.ok().headers(headers).body(out.toByteArray());
            }
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
