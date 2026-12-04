package com.example.vms;

import com.example.vms.exception.custom.NotFoundException;
import com.example.vms.exception.custom.StorageException;
import com.example.vms.exception.custom.StorageFileNotFoundException;
import com.example.vms.mapper.VehicleDocumentMapper;
import com.example.vms.model.dto.document.VehicleDocumentDownload;
import com.example.vms.model.dto.document.VehicleDocumentResponse;
import com.example.vms.model.enums.DocumentStatus;
import com.example.vms.model.enums.DocumentType;
import com.example.vms.persistence.entity.VehicleDocumentEntity;
import com.example.vms.persistence.entity.VehicleEntity;
import com.example.vms.persistence.repository.VehicleDocumentRepository;
import com.example.vms.persistence.repository.VehicleRepository;
import com.example.vms.service.VehicleDocumentService;
import com.example.vms.service.files.StorageService;
import com.example.vms.service.validator.VehicleDocumentFileValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleDocumentServiceTest {

    @Mock
    private VehicleDocumentRepository documentRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private StorageService storageService;

    @Mock
    private VehicleDocumentMapper documentMapper;

    @Mock
    private VehicleDocumentFileValidator fileValidator;

    @InjectMocks
    private VehicleDocumentService documentService;

    private VehicleEntity vehicle;

    private MockMultipartFile file;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
                documentService,
                "expiryWarningDays",
                30
        );

        vehicle = new VehicleEntity();

        file = new MockMultipartFile(
                "file",
                "registration.pdf",
                "application/pdf",
                "test document content".getBytes()
        );
    }

    // ======================================================
    // Tests for uploadOrReplace()
    // ======================================================

    @Test
    void shouldUploadNewDocumentSuccessfully() {

        // Arrange
        Long vehicleId = 1L;

        DocumentType documentType = DocumentType.REGISTRATION;

        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate expiryDate = LocalDate.of(2027, 1, 1);

        String storedFilename = "generated-uuid.pdf";

        VehicleDocumentResponse expectedResponse =
                new VehicleDocumentResponse(
                        1L,
                        vehicleId,
                        documentType,
                        "registration.pdf",
                        "application/pdf",
                        (long) file.getSize(),
                        issueDate,
                        expiryDate,
                        LocalDateTime.now(),
                        LocalDateTime.now(),
                        DocumentStatus.VALID,
                        365L
                );

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        when(documentRepository.findByVehicle_IdAndDocumentType(
                vehicleId,
                documentType
        )).thenReturn(Optional.empty());

        when(storageService.store(file))
                .thenReturn(storedFilename);

        when(documentRepository.saveAndFlush(any(VehicleDocumentEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(documentMapper.entityToResponse(
                any(VehicleDocumentEntity.class),
                eq(30)
        )).thenReturn(expectedResponse);

        // Activate transaction synchronization for cleanup registration.
        TransactionSynchronizationManager.initSynchronization();

        try {

            // Act
            VehicleDocumentResponse actualResponse =
                    documentService.uploadOrReplace(
                            vehicleId,
                            documentType,
                            file,
                            issueDate,
                            expiryDate
                    );

            // Assert
            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse).isEqualTo(expectedResponse);

            verify(vehicleRepository).findById(vehicleId);

            verify(fileValidator).validate(file);

            verify(storageService).store(file);

            verify(documentRepository)
                    .findByVehicle_IdAndDocumentType(
                            vehicleId,
                            documentType
                    );

            verify(documentRepository)
                    .saveAndFlush(any(VehicleDocumentEntity.class));

            verify(documentMapper).entityToResponse(
                    any(VehicleDocumentEntity.class),
                    eq(30)
            );

            verify(storageService, never()).delete(anyString());

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // ======================================================
    // Tests for getDocuments()
    // ======================================================

    @Test
    void shouldReturnAllDocumentsForVehicle() {

        // Arrange
        Long vehicleId = 1L;

        VehicleDocumentEntity document1 = new VehicleDocumentEntity();
        VehicleDocumentEntity document2 = new VehicleDocumentEntity();

        List<VehicleDocumentEntity> documents =
                List.of(document1, document2);

        VehicleDocumentResponse response1 =
                mock(VehicleDocumentResponse.class);

        VehicleDocumentResponse response2 =
                mock(VehicleDocumentResponse.class);

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        when(documentRepository.findAllByVehicle_Id(vehicleId))
                .thenReturn(documents);

        when(documentMapper.entityToResponse(document1, 30))
                .thenReturn(response1);

        when(documentMapper.entityToResponse(document2, 30))
                .thenReturn(response2);

        // Act
        List<VehicleDocumentResponse> result =
                documentService.getDocuments(vehicleId);

        // Assert
        assertThat(result)
                .hasSize(2)
                .containsExactly(response1, response2);

        verify(vehicleRepository).findById(vehicleId);

        verify(documentRepository).findAllByVehicle_Id(vehicleId);

        verify(documentMapper).entityToResponse(document1, 30);

        verify(documentMapper).entityToResponse(document2, 30);
    }

    @Test
    void shouldReturnEmptyListWhenVehicleHasNoDocuments() {

        // Arrange
        Long vehicleId = 1L;

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        when(documentRepository.findAllByVehicle_Id(vehicleId))
                .thenReturn(List.of());

        // Act
        List<VehicleDocumentResponse> result =
                documentService.getDocuments(vehicleId);

        // Assert
        assertThat(result).isEmpty();

        verify(vehicleRepository).findById(vehicleId);

        verify(documentRepository).findAllByVehicle_Id(vehicleId);

        verifyNoInteractions(documentMapper);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenVehicleDoesNotExist() {

        // Arrange
        Long vehicleId = 999L;

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                documentService.getDocuments(vehicleId)
        ).isInstanceOf(NotFoundException.class);

        verify(vehicleRepository).findById(vehicleId);

        verifyNoInteractions(documentRepository, documentMapper);
    }

    // ======================================================
    // Tests for getDocument()
    // ======================================================

    @Test
    void shouldReturnDocumentSuccessfully() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 10L;

        VehicleDocumentEntity document = new VehicleDocumentEntity();

        VehicleDocumentResponse expectedResponse =
                mock(VehicleDocumentResponse.class);

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.of(document));

        when(documentMapper.entityToResponse(document, 30))
                .thenReturn(expectedResponse);

        // Act
        VehicleDocumentResponse result =
                documentService.getDocument(vehicleId, documentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(expectedResponse);

        verify(documentRepository)
                .findByIdAndVehicle_Id(documentId, vehicleId);

        verify(documentMapper)
                .entityToResponse(document, 30);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDocumentDoesNotExist() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 999L;

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                documentService.getDocument(vehicleId, documentId)
        ).isInstanceOf(NotFoundException.class);

        verify(documentRepository)
                .findByIdAndVehicle_Id(documentId, vehicleId);

        verifyNoInteractions(documentMapper);
    }


    // ======================================================
    // Tests for downloadDocument()
    // ======================================================

    @Test
    void shouldDownloadDocumentSuccessfully() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 10L;

        String storedFilename = "generated-uuid.pdf";
        String originalFilename = "registration.pdf";
        String contentType = "application/pdf";
        Long fileSize = 1024L;

        VehicleDocumentEntity document = new VehicleDocumentEntity();
        document.setStoredFilename(storedFilename);
        document.setOriginalFilename(originalFilename);
        document.setContentType(contentType);
        document.setFileSize(fileSize);

        Resource resource = mock(Resource.class);

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.of(document));

        when(storageService.loadAsResource(storedFilename))
                .thenReturn(resource);

        // Act
        VehicleDocumentDownload result =
                documentService.downloadDocument(vehicleId, documentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.resource()).isEqualTo(resource);
        assertThat(result.originalFilename()).isEqualTo(originalFilename);
        assertThat(result.contentType()).isEqualTo(contentType);
        assertThat(result.fileSize()).isEqualTo(fileSize);

        verify(documentRepository)
                .findByIdAndVehicle_Id(documentId, vehicleId);

        verify(storageService).loadAsResource(storedFilename);

        verifyNoInteractions(documentMapper);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenDownloadingNonExistingDocument() {
        // Arrange
        Long vehicleId = 1L;
        Long documentId = 999L;

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() ->
                documentService.downloadDocument(vehicleId, documentId)
        ).isInstanceOf(NotFoundException.class);

        verify(documentRepository)
                .findByIdAndVehicle_Id(documentId, vehicleId);

        verifyNoInteractions(storageService, documentMapper);
    }

    @Test
    void shouldPropagateStorageExceptionWhenFileCannotBeLoaded() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 10L;

        String storedFilename = "generated-uuid.pdf";

        VehicleDocumentEntity document = new VehicleDocumentEntity();
        document.setStoredFilename(storedFilename);

        StorageFileNotFoundException exception =
                new StorageFileNotFoundException("Could not read stored file.");

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.of(document));

        when(storageService.loadAsResource(storedFilename))
                .thenThrow(exception);

        // Act & Assert
        assertThatThrownBy(() ->
                documentService.downloadDocument(vehicleId, documentId)
        ).isInstanceOf(StorageFileNotFoundException.class)
                .isSameAs(exception);

        verify(storageService).loadAsResource(storedFilename);

        verifyNoInteractions(documentMapper);
    }

    // ======================================================
    // Tests for deleteDocument()
    // ======================================================

    @Test
    void shouldDeleteDocumentSuccessfully() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 10L;

        String storedFilename = "generated-uuid.pdf";

        VehicleDocumentEntity document = new VehicleDocumentEntity();
        document.setStoredFilename(storedFilename);

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.of(document));

        TransactionSynchronizationManager.initSynchronization();

        try {

            // Act
            documentService.deleteDocument(vehicleId, documentId);

            // Assert
            verify(documentRepository)
                    .findByIdAndVehicle_Id(documentId, vehicleId);

            verify(documentRepository).delete(document);

            // File must not be deleted before transaction commit.
            verify(storageService, never()).delete(anyString());

            // Verify that transaction cleanup was registered.
            assertThat(
                    TransactionSynchronizationManager
                            .getSynchronizations()
            ).hasSize(1);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldDeletePhysicalFileAfterTransactionCommit() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 10L;

        String storedFilename = "generated-uuid.pdf";

        VehicleDocumentEntity document = new VehicleDocumentEntity();
        document.setStoredFilename(storedFilename);

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.of(document));

        TransactionSynchronizationManager.initSynchronization();

        try {

            // Act
            documentService.deleteDocument(vehicleId, documentId);

            // Get the registered transaction callback.
            TransactionSynchronization synchronization =
                    TransactionSynchronizationManager
                            .getSynchronizations()
                            .get(0);

            // Simulate successful transaction commit.
            synchronization.afterCommit();

            // Assert
            verify(documentRepository).delete(document);

            verify(storageService).delete(storedFilename);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldNotDeletePhysicalFileWhenTransactionRollsBack() {

        // Arrange
        Long vehicleId = 1L;
        Long documentId = 10L;

        String storedFilename = "generated-uuid.pdf";

        VehicleDocumentEntity document = new VehicleDocumentEntity();
        document.setStoredFilename(storedFilename);

        when(documentRepository.findByIdAndVehicle_Id(
                documentId,
                vehicleId
        )).thenReturn(Optional.of(document));

        TransactionSynchronizationManager.initSynchronization();

        try {

            // Act
            documentService.deleteDocument(vehicleId, documentId);

            // Simulate transaction rollback.
            verify(storageService, never()).delete(anyString());

            // Assert that the callback does not delete the file on rollback.
            TransactionSynchronization synchronization =
                    TransactionSynchronizationManager
                            .getSynchronizations()
                            .get(0);

            synchronization.afterCompletion(
                    TransactionSynchronization.STATUS_ROLLED_BACK
            );

            verify(storageService, never()).delete(storedFilename);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // ======================================================
    // Tests for registerReplacementCleanup()
    // ======================================================

    @Test
    void shouldDeleteOldFileAfterReplacementCommit() {

        // Arrange
        String newFilename = "new-document.pdf";
        String oldFilename = "old-document.pdf";

        TransactionSynchronizationManager.initSynchronization();

        try {
            // Act
            ReflectionTestUtils.invokeMethod(
                    documentService,
                    "registerReplacementCleanup",
                    newFilename,
                    oldFilename
            );

            TransactionSynchronization synchronization =
                    TransactionSynchronizationManager
                            .getSynchronizations()
                            .get(0);

            synchronization.afterCommit();

            // Assert
            verify(storageService).delete(oldFilename);
            verify(storageService, never()).delete(newFilename);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldDeleteNewFileAfterReplacementRollback() {

        // Arrange
        String newFilename = "new-document.pdf";
        String oldFilename = "old-document.pdf";

        TransactionSynchronizationManager.initSynchronization();

        try {
            // Act
            ReflectionTestUtils.invokeMethod(
                    documentService,
                    "registerReplacementCleanup",
                    newFilename,
                    oldFilename
            );

            TransactionSynchronization synchronization =
                    TransactionSynchronizationManager
                            .getSynchronizations()
                            .get(0);

            synchronization.afterCompletion(
                    TransactionSynchronization.STATUS_ROLLED_BACK
            );

            // Assert
            verify(storageService).delete(newFilename);
            verify(storageService, never()).delete(oldFilename);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldNotDeleteOldFileWhenReplacingNewDocument() {

        // Arrange
        String newFilename = "new-document.pdf";

        TransactionSynchronizationManager.initSynchronization();

        try {
            // Act
            ReflectionTestUtils.invokeMethod(
                    documentService,
                    "registerReplacementCleanup",
                    newFilename,
                    null
            );

            TransactionSynchronization synchronization =
                    TransactionSynchronizationManager
                            .getSynchronizations()
                            .get(0);

            synchronization.afterCommit();

            // Assert
            verifyNoInteractions(storageService);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldNotDeleteFileWhenOldAndNewFilenamesAreSame() {

        // Arrange
        String filename = "document.pdf";

        TransactionSynchronizationManager.initSynchronization();

        try {
            // Act
            ReflectionTestUtils.invokeMethod(
                    documentService,
                    "registerReplacementCleanup",
                    filename,
                    filename
            );

            TransactionSynchronization synchronization =
                    TransactionSynchronizationManager
                            .getSynchronizations()
                            .get(0);

            synchronization.afterCommit();

            // Assert
            verifyNoInteractions(storageService);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // ======================================================
    // Tests for deleteFileQuietly()
    // ======================================================

    @Test
    void shouldDeleteFileSuccessfully() {

        // Arrange
        String filename = "document.pdf";

        // Act
        ReflectionTestUtils.invokeMethod(
                documentService,
                "deleteFileQuietly",
                filename
        );

        // Assert
        verify(storageService).delete(filename);
    }

    @Test
    void shouldNotDeleteFileWhenFilenameIsNull() {

        // Act
        ReflectionTestUtils.invokeMethod(
                documentService,
                "deleteFileQuietly",
                (String) null
        );

        // Assert
        verifyNoInteractions(storageService);
    }

    @Test
    void shouldNotDeleteFileWhenFilenameIsBlank() {

        // Act
        ReflectionTestUtils.invokeMethod(
                documentService,
                "deleteFileQuietly",
                "   "
        );

        // Assert
        verifyNoInteractions(storageService);
    }

    @Test
    void shouldNotThrowExceptionWhenFileDeletionFails() {

        // Arrange
        String filename = "document.pdf";

        doThrow(new StorageException("Storage deletion failed"))
                .when(storageService)
                .delete(filename);

        // Act & Assert
        assertThatCode(() ->
                ReflectionTestUtils.invokeMethod(
                        documentService,
                        "deleteFileQuietly",
                        filename
                )
        ).doesNotThrowAnyException();

        verify(storageService).delete(filename);
    }

    // ======================================================
    // Tests for registerDeletionCleanup()
    // ======================================================

    @Test
    void shouldRegisterDeletionCleanupAndDeleteFileAfterCommit() {
        String storedFilename = "registration-document.pdf";

        TransactionSynchronizationManager.initSynchronization();

        try {
            ReflectionTestUtils.invokeMethod(
                    documentService,
                    "registerDeletionCleanup",
                    storedFilename
            );

            List<TransactionSynchronization> synchronizations =
                    TransactionSynchronizationManager.getSynchronizations();

            assertThat(synchronizations).hasSize(1);

            synchronizations.get(0).afterCommit();

            verify(storageService).delete(storedFilename);

        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldNotDeleteFileWhenDeletionTransactionRollsBack() {
        String storedFilename = "registration-document.pdf";

        TransactionSynchronizationManager.initSynchronization();

        try {
            ReflectionTestUtils.invokeMethod(
                    documentService,
                    "registerDeletionCleanup",
                    storedFilename
            );

            List<TransactionSynchronization> synchronizations =
                    TransactionSynchronizationManager.getSynchronizations();

            assertThat(synchronizations).hasSize(1);

            synchronizations.get(0).afterCompletion(
                    TransactionSynchronization.STATUS_ROLLED_BACK
            );

            verifyNoInteractions(storageService);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

}