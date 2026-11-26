package com.example.vms.service;

import com.example.vms.exception.custom.BadRequestException;
import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.mapper.VehicleDocumentMapper;
import com.example.vms.model.dto.document.VehicleDocumentDownload;
import com.example.vms.model.dto.document.VehicleDocumentResponse;
import com.example.vms.model.enums.DocumentType;
import com.example.vms.persistence.entity.VehicleDocumentEntity;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.repository.VehicleDocumentRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import com.example.vms.service.files.StorageService;
import com.example.vms.service.validator.VehicleDocumentFileValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.List;

/**
 * Handles vehicle document metadata and physical file operations.
 *
 * <p>Each vehicle can have one current document for each
 * {@link DocumentType}. Re-uploading the same type replaces its file and
 * dates; other document types retain their own issue and expiry dates.</p>
 *
 * <p>Physical file cleanup is coordinated with database transactions:
 * replacement and deletion operations remove old files only after the
 * corresponding database transaction commits.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class VehicleDocumentService {

    private final VehicleDocumentRepository documentRepository;
    private final VehicleRepository vehicleRepository;
    private final StorageService storageService;
    private final VehicleDocumentMapper documentMapper;
    private final VehicleDocumentFileValidator fileValidator;

    @Value("${app.vehicle-document.expiry-warning-days:30}")
    private int expiryWarningDays;

    /**
     * Uploads a vehicle document or replaces the existing document of the
     * same type. The issue and expiry dates belong to this document record,
     * so each document type can have an independent expiry date.
     *
     * @param vehicleId vehicle that owns the document
     * @param documentType type of document being uploaded
     * @param file uploaded PDF, JPEG, or PNG file
     * @param issueDate date on which the document was issued
     * @param expiryDate document expiry date; may be {@code null} if unknown
     * @return saved document metadata, including its calculated expiry status
     */
    @Transactional
    public VehicleDocumentResponse uploadOrReplace(
            Long vehicleId,
            DocumentType documentType,
            MultipartFile file,
            LocalDate issueDate,
            LocalDate expiryDate
    ) {
        VehicleEntity vehicle = findVehicle(vehicleId);

        validateDocumentType(documentType);
        validateDates(issueDate, expiryDate);
        fileValidator.validate(file);

        VehicleDocumentEntity document = documentRepository
                .findByVehicle_IdAndDocumentType(vehicleId, documentType)
                .orElseGet(VehicleDocumentEntity::new);

        String oldStoredFilename = document.getStoredFilename();
        String newStoredFilename = storageService.store(file);

        try {
            document.setVehicle(vehicle);
            document.setDocumentType(documentType);
            document.setOriginalFilename(
                    getSafeOriginalFilename(file.getOriginalFilename())
            );
            document.setStoredFilename(newStoredFilename);
            document.setContentType(file.getContentType());
            document.setFileSize(file.getSize());
            document.setIssueDate(issueDate);
            document.setExpiryDate(expiryDate);

            VehicleDocumentEntity savedDocument =
                    documentRepository.saveAndFlush(document);

            registerReplacementCleanup(
                    newStoredFilename,
                    oldStoredFilename
            );

            return documentMapper.entityToResponse(
                    savedDocument,
                    expiryWarningDays
            );
        } catch (RuntimeException exception) {
            // The database transaction will roll back. Remove the newly
            // stored file so it does not become an orphan.
            deleteFileQuietly(newStoredFilename);
            throw exception;
        }
    }

    /**
     * Retrieves all document records belonging to the specified vehicle.
     * Each response contains the expiry status calculated from that
     * document's own expiry date.
     *
     * @param vehicleId vehicle whose documents are requested
     * @return document metadata for the vehicle
     */
    @Transactional(readOnly = true)
    public List<VehicleDocumentResponse> getDocuments(Long vehicleId) {
        findVehicle(vehicleId);

        return documentRepository.findAllByVehicle_Id(vehicleId)
                .stream()
                .map(document -> documentMapper.entityToResponse(
                        document,
                        expiryWarningDays
                ))
                .toList();
    }

    /**
     * Retrieves metadata for a document belonging to the specified vehicle.
     *
     * @param vehicleId owning vehicle ID
     * @param documentId document ID
     * @return document metadata and calculated expiry status
     */
    @Transactional(readOnly = true)
    public VehicleDocumentResponse getDocument(
            Long vehicleId,
            Long documentId
    ) {
        VehicleDocumentEntity document = findDocument(vehicleId, documentId);

        return documentMapper.entityToResponse(
                document,
                expiryWarningDays
        );
    }

    /**
     * Loads the physical file and its download metadata.
     *
     * @param vehicleId owning vehicle ID
     * @param documentId document ID
     * @return resource, original filename, content type, and file size
     */
    @Transactional(readOnly = true)
    public VehicleDocumentDownload downloadDocument(
            Long vehicleId,
            Long documentId
    ) {
        VehicleDocumentEntity document = findDocument(vehicleId, documentId);

        Resource resource = storageService.loadAsResource(
                document.getStoredFilename()
        );

        return new VehicleDocumentDownload(
                resource,
                document.getOriginalFilename(),
                document.getContentType(),
                document.getFileSize()
        );
    }

    /**
     * Deletes the document record and schedules its physical file for
     * deletion after the database transaction commits.
     *
     * @param vehicleId owning vehicle ID
     * @param documentId document ID
     */
    @Transactional
    public void deleteDocument(Long vehicleId, Long documentId) {
        VehicleDocumentEntity document = findDocument(vehicleId, documentId);
        String storedFilename = document.getStoredFilename();

        documentRepository.delete(document);
        registerDeletionCleanup(storedFilename);
    }

    /**
     * Finds a vehicle or raises a not-found exception.
     *
     * @param vehicleId vehicle ID to look up
     * @return matching vehicle entity
     * @throws NotFoundException if no vehicle exists with the supplied ID
     */
    private VehicleEntity findVehicle(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException(
                        "Vehicle not found with ID: " + vehicleId
                ));
    }

    /**
     * Finds a document constrained to its owning vehicle. This prevents a
     * caller from accessing a document through a different vehicle's URL.
     *
     * @param vehicleId owning vehicle ID
     * @param documentId document ID
     * @return matching document entity
     * @throws NotFoundException if the document does not belong to the vehicle
     */
    private VehicleDocumentEntity findDocument(
            Long vehicleId,
            Long documentId
    ) {
        return documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        ).orElseThrow(() -> new NotFoundException(
                "Document not found with ID: " + documentId
                        + " for vehicle ID: " + vehicleId
        ));
    }

    /**
     * Ensures a document type has been supplied.
     *
     * @param documentType document type from the request
     * @throws BadRequestException if the document type is null
     */
    private void validateDocumentType(DocumentType documentType) {
        if (documentType == null) {
            throw new BadRequestException("Document type is required.");
        }
    }

    /**
     * Validates the dates for one document. Expiry is optional, but when
     * supplied it cannot be earlier than the issue date.
     *
     * @param issueDate document issue date
     * @param expiryDate document expiry date, if known
     * @throws BadRequestException if the issue date is missing or invalid
     */
    private void validateDates(
            LocalDate issueDate,
            LocalDate expiryDate
    ) {
        if (issueDate == null) {
            throw new BadRequestException("Issue date is required.");
        }

        if (issueDate.isAfter(LocalDate.now())) {
            throw new BadRequestException(
                    "Issue date cannot be in the future."
            );
        }

        if (expiryDate != null && expiryDate.isBefore(issueDate)) {
            throw new BadRequestException(
                    "Expiry date cannot be before issue date."
            );
        }
    }

    /**
     * Removes client-side path information from the supplied filename before
     * storing it as display metadata.
     *
     * @param originalFilename filename supplied by the multipart request
     * @return sanitized filename only
     */
    private String getSafeOriginalFilename(String originalFilename) {
        String cleanedPath = StringUtils.cleanPath(originalFilename);
        String filename = StringUtils.getFilename(cleanedPath);

        if (filename == null || filename.isBlank()) {
            throw new BadRequestException("Invalid filename.");
        }

        return filename;
    }

    /**
     * Registers cleanup so the old file is deleted only after a successful
     * replacement commit. If the transaction rolls back, the new file is
     * deleted instead.
     *
     * @param newFilename newly stored file
     * @param oldFilename previously stored file, or null for a first upload
     */
    private void registerReplacementCleanup(
            String newFilename,
            String oldFilename
    ) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        if (oldFilename != null
                                && !oldFilename.equals(newFilename)) {
                            deleteFileQuietly(oldFilename);
                        }
                    }

                    @Override
                    public void afterCompletion(int status) {
                        if (status != STATUS_COMMITTED) {
                            deleteFileQuietly(newFilename);
                        }
                    }
                }
        );
    }

    /**
     * Registers physical file deletion to run only after the database
     * deletion has committed.
     *
     * @param storedFilename stored file identifier to delete
     */
    private void registerDeletionCleanup(String storedFilename) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        deleteFileQuietly(storedFilename);
                    }
                }
        );
    }

    /**
     * Attempts to delete a physical file without masking the result of the
     * database operation. Failures are logged for operational follow-up.
     *
     * @param filename stored file identifier
     */
    private void deleteFileQuietly(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }

        try {
            storageService.delete(filename);
        } catch (RuntimeException exception) {
            log.error(
                    "Could not delete stored vehicle document file: {}",
                    filename,
                    exception
            );
        }
    }
}
