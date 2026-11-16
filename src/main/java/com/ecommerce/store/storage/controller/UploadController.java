package com.ecommerce.store.storage.controller;

import com.ecommerce.store.storage.service.StorageService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Image upload for the admin dashboard (product images, category images, banners, logo). */
@RestController
@RequestMapping("/api/admin/uploads")
@RequiredArgsConstructor
public class UploadController {

    private final StorageService storage;

    public record UploadResponse(String url) {}

    /** folder: products | categories | banners | brands | site */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponse upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam(defaultValue = "products") String folder) {
        return new UploadResponse(storage.store(file, folder));
    }

    @PostMapping(path = "/multiple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<UploadResponse> uploadMany(@RequestParam("files") List<MultipartFile> files,
                                           @RequestParam(defaultValue = "products") String folder) {
        return files.stream().map(f -> new UploadResponse(storage.store(f, folder))).toList();
    }

    @DeleteMapping
    public void delete(@RequestParam String url) {
        storage.delete(url);
    }
}
