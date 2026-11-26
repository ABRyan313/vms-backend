package com.example.vms.model.dto.document;

import org.springframework.core.io.Resource;

/**
 * Holds the file resource and metadata required by the document download
 * endpoint.
 */
public record VehicleDocumentDownload(
        Resource resource,
        String originalFilename,
        String contentType,
        Long fileSize
) {
}
