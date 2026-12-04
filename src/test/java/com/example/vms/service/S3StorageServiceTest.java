package com.example.vms.service;

import com.example.vms.config.S3StorageProperties;
import com.example.vms.exception.custom.StorageException;
import com.example.vms.exception.custom.StorageFileNotFoundException;
import com.example.vms.service.files.S3StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class S3StorageServiceTest {

    private S3Client s3Client;
    private S3StorageService storageService;

    private static final String BUCKET = "vms-test-bucket";

    @BeforeEach
    void setUp() {
        s3Client = mock(S3Client.class);

        S3StorageProperties properties = new S3StorageProperties();
        properties.setBucket(BUCKET);

        storageService = new S3StorageService(s3Client, properties);
    }

    @Test
    void initShouldCompleteWithoutException() {
        assertDoesNotThrow(() -> storageService.init());

        verifyNoInteractions(s3Client);
    }

    @Test
    void storeShouldUploadFileAndReturnGeneratedFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "registration.PDF",
                "application/pdf",
                "test document".getBytes()
        );

        String storedFilename = storageService.store(file);

        assertNotNull(storedFilename);
        assertTrue(storedFilename.endsWith(".pdf"));

        verify(s3Client).putObject(
                any(PutObjectRequest.class),
                any(software.amazon.awssdk.core.sync.RequestBody.class)
        );
    }

    @Test
    void storeShouldThrowExceptionWhenFileIsEmpty() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.pdf",
                "application/pdf",
                new byte[0]
        );

        assertThrows(
                StorageException.class,
                () -> storageService.store(file)
        );

        verifyNoInteractions(s3Client);
    }

    @Test
    void storeShouldThrowExceptionWhenFileIsNull() {
        assertThrows(
                StorageException.class,
                () -> storageService.store(null)
        );

        verifyNoInteractions(s3Client);
    }

    @Test
    void storeShouldThrowExceptionWhenExtensionIsInvalid() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "document.invalid-extension!",
                "application/pdf",
                "test".getBytes()
        );

        assertThrows(
                StorageException.class,
                () -> storageService.store(file)
        );

        verifyNoInteractions(s3Client);
    }

    @Test
    void storeShouldThrowExceptionWhenS3UploadFails() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "registration.pdf",
                "application/pdf",
                "test document".getBytes()
        );

        when(s3Client.putObject(
                any(PutObjectRequest.class),
                any(software.amazon.awssdk.core.sync.RequestBody.class)
        )).thenThrow(s3Exception(500));

        assertThrows(
                StorageException.class,
                () -> storageService.store(file)
        );
    }

    @Test
    void loadAsResourceShouldReturnResourceWhenObjectExists() {
        String filename = UUID.randomUUID() + ".pdf";

        when(s3Client.headObject(any(HeadObjectRequest.class)))
                .thenReturn(
                        HeadObjectResponse.builder()
                                .contentLength(123L)
                                .build()
                );

        Resource resource = storageService.loadAsResource(filename);

        assertNotNull(resource);
        assertEquals(filename, resource.getFilename());
        assertEquals(123L, assertDoesNotThrow(resource::contentLength));

        verify(s3Client).headObject(any(HeadObjectRequest.class));
    }

    @Test
    void loadAsResourceShouldThrowNotFoundWhenObjectDoesNotExist() {
        when(s3Client.headObject(any(HeadObjectRequest.class)))
                .thenThrow(s3Exception(404));

        assertThrows(
                StorageFileNotFoundException.class,
                () -> storageService.loadAsResource("missing.pdf")
        );
    }

    @Test
    void loadAsResourceShouldThrowStorageExceptionWhenS3Fails() {
        when(s3Client.headObject(any(HeadObjectRequest.class)))
                .thenThrow(s3Exception(500));

        assertThrows(
                StorageException.class,
                () -> storageService.loadAsResource("document.pdf")
        );
    }

    @Test
    void loadAsResourceShouldRejectInvalidFilename() {
        assertThrows(
                StorageException.class,
                () -> storageService.loadAsResource("../document.pdf")
        );

        verifyNoInteractions(s3Client);
    }

    @Test
    void deleteShouldDeleteObjectFromS3() {
        String filename = UUID.randomUUID() + ".pdf";

        assertDoesNotThrow(() -> storageService.delete(filename));

        verify(s3Client).deleteObject(
                any(DeleteObjectRequest.class)
        );
    }

    @Test
    void deleteShouldThrowStorageExceptionWhenS3Fails() {
        when(s3Client.deleteObject(any(DeleteObjectRequest.class)))
                .thenThrow(s3Exception(500));

        assertThrows(
                StorageException.class,
                () -> storageService.delete("document.pdf")
        );
    }

    @Test
    void deleteShouldRejectInvalidFilename() {
        assertThrows(
                StorageException.class,
                () -> storageService.delete("../document.pdf")
        );

        verifyNoInteractions(s3Client);
    }

    private S3Exception s3Exception(int statusCode) {
        return (S3Exception) S3Exception.builder()
                .message("Simulated S3 error")
                .statusCode(statusCode)
                .build();
    }
}
