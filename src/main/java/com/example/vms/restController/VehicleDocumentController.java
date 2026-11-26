package com.example.vms.restController;

import com.example.vms.model.dto.document.UploadVehicleDocumentRequest;
import com.example.vms.model.dto.document.VehicleDocumentDownload;
import com.example.vms.model.dto.document.VehicleDocumentResponse;
import com.example.vms.model.enums.DocumentType;
import com.example.vms.service.VehicleDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Exposes REST endpoints for managing documents associated with a vehicle.
 *
 * <p>Each vehicle may have one current document for each document type.
 * Uploading an existing type replaces that document and its dates.
 * Document expiry status is returned independently for every document.</p>
 */
@Tag(
        name = "Vehicle Document Resource",
        description = "API for uploading, replacing, retrieving, downloading, "
                + "and deleting vehicle documents"
)
@RestController
@RequestMapping("/api/vehicles/{vehicleId}/documents")
@RequiredArgsConstructor
@Validated
public class VehicleDocumentController {

    private final VehicleDocumentService documentService;

    /**
     * Uploads a new document or replaces the current document of the same
     * type for the specified vehicle.
     */
    @Operation(summary = "Upload or replace a vehicle document")
    @PutMapping(
            value = "/{documentType}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<VehicleDocumentResponse> uploadOrReplace(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId,

            @PathVariable DocumentType documentType,

            @Valid @ModelAttribute UploadVehicleDocumentRequest request
    ) {
        VehicleDocumentResponse response = documentService.uploadOrReplace(
                vehicleId,
                documentType,
                request.getFile(),
                request.getIssueDate(),
                request.getExpiryDate()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all document metadata for the specified vehicle.
     */
    @Operation(summary = "Get all documents of a vehicle")
    @GetMapping
    public ResponseEntity<List<VehicleDocumentResponse>> getDocuments(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId
    ) {
        return ResponseEntity.ok(documentService.getDocuments(vehicleId));
    }

    /**
     * Retrieves metadata for one document belonging to the specified vehicle.
     */
    @Operation(summary = "Get a vehicle document by id")
    @GetMapping("/{documentId}")
    public ResponseEntity<VehicleDocumentResponse> getDocument(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId,

            @Positive(message = "Document ID must be positive")
            @PathVariable Long documentId
    ) {
        return ResponseEntity.ok(
                documentService.getDocument(vehicleId, documentId)
        );
    }

    /**
     * Downloads the physical file for a document belonging to the vehicle.
     */
    @Operation(summary = "Download a vehicle document")
    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId,

            @Positive(message = "Document ID must be positive")
            @PathVariable Long documentId
    ) {
        VehicleDocumentDownload download =
                documentService.downloadDocument(vehicleId, documentId);

        ContentDisposition contentDisposition =
                ContentDisposition.attachment()
                        .filename(
                                download.originalFilename(),
                                StandardCharsets.UTF_8
                        )
                        .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .contentLength(download.fileSize())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        contentDisposition.toString()
                )
                .body(download.resource());
    }

    /**
     * Deletes a document and, after the database transaction commits,
     * its associated physical file.
     */
    @Operation(summary = "Delete a vehicle document by id")
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @Positive(message = "Vehicle ID must be positive")
            @PathVariable Long vehicleId,

            @Positive(message = "Document ID must be positive")
            @PathVariable Long documentId
    ) {
        documentService.deleteDocument(vehicleId, documentId);
        return ResponseEntity.noContent().build();
    }
}
