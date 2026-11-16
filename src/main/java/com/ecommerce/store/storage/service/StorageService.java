package com.ecommerce.store.storage.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction over where uploaded files live. LocalStorageService is used now;
 * an S3 implementation can be added later (app.storage.type=s3) without touching callers.
 */
public interface StorageService {

    /** Stores the file and returns its public URL path (e.g. /uploads/products/abc.jpg). */
    String store(MultipartFile file, String folder);

    /** Deletes a previously stored file; silently ignores unknown URLs. */
    void delete(String url);
}
