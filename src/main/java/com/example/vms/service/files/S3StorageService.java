package com.example.vms.service.files;

import com.example.vms.config.S3StorageProperties;
import com.example.vms.exception.custom.StorageException;
import com.example.vms.exception.custom.StorageFileNotFoundException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.AbstractResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;

/**
 * AWS S3 implementation of the {@link StorageService} interface.
 *
 * <p>Stores, retrieves, and deletes files in a configured private
 * Amazon S3 bucket. The bucket must already exist and be accessible
 * using the configured AWS credentials.</p>
 */
@Service
@ConditionalOnProperty(
        prefix = "app.storage",
        name = "provider",
        havingValue = "s3"
)
public class S3StorageService implements StorageService {

    private final S3Client s3Client;
    private final String bucket;

    /**
     * Creates an S3 storage service using the provided AWS client
     * and storage configuration.
     *
     * @param s3Client   configured AWS S3 client
     * @param properties S3 storage properties containing the bucket name
     * @throws StorageException if the configured bucket name is empty
     */
    public S3StorageService(
            S3Client s3Client,
            S3StorageProperties properties
    ) {
        this.s3Client = s3Client;

        if (properties.getBucket() == null
                || properties.getBucket().isBlank()) {
            throw new StorageException(
                    "AWS S3 bucket name cannot be empty."
            );
        }

        this.bucket = properties.getBucket();
    }

    /**
     * Initializes the storage service.
     *
     * <p>No initialization is required because the S3 bucket is
     * provisioned and configured separately.</p>
     */
    @Override
    public void init() {
        // The S3 bucket must be created and configured separately.
        // This method intentionally does not create or modify buckets.
    }

    /**
     * Uploads a file to the configured S3 bucket using a generated
     * unique filename.
     *
     * <p>The original file extension is retained in lowercase.
     * The generated filename is returned for storage in the database.</p>
     *
     * @param file file to upload
     * @return generated filename (S3 object key)
     * @throws StorageException if the file is empty, its extension is
     *                          invalid, or the upload fails
     */
    @Override

    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new StorageException(
                    "Cannot store an empty file."
            );
        }

        String extension = StringUtils.getFilenameExtension(
                file.getOriginalFilename()
        );

        if (extension != null
                && !extension.matches("[a-zA-Z0-9]{1,10}")) {
            throw new StorageException(
                    "Invalid file extension."
            );
        }

        String storedFilename = UUID.randomUUID()
                + (extension == null
                ? ""
                : "." + extension.toLowerCase(Locale.ROOT));

        try (InputStream inputStream = file.getInputStream()) {

            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(storedFilename)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(
                            inputStream,
                            file.getSize()
                    )
            );

            return storedFilename;

        } catch (IOException | S3Exception e) {
            throw new StorageException(
                    "Failed to store file in AWS S3.",
                    e
            );
        }
    }
    /**
     * Retrieves an S3 object as a Spring {@link Resource}.
     *
     * <p>First retrieves the object's metadata to verify its existence
     * and obtain its content length. The actual file content is fetched
     * when the resource's input stream is opened.</p>
     *
     * @param filename S3 object key
     * @return resource representing the stored S3 object
     * @throws StorageFileNotFoundException if the object does not exist
     * @throws StorageException if the filename is invalid or retrieval fails
     */
    @Override
    public Resource loadAsResource(String filename) {

        validateFilename(filename);

        try {
            HeadObjectResponse metadata = s3Client.headObject(
                    HeadObjectRequest.builder()
                            .bucket(bucket)
                            .key(filename)
                            .build()
            );

            return new AbstractResource() {

                @Override
                public String getDescription() {
                    return "AWS S3 object: " + filename;
                }

                @Override
                public String getFilename() {
                    return filename;
                }

                @Override
                public long contentLength() {
                    return metadata.contentLength();
                }

                @Override
                public InputStream getInputStream() throws IOException {

                    GetObjectRequest request = GetObjectRequest.builder()
                            .bucket(bucket)
                            .key(filename)
                            .build();

                    try {
                        ResponseInputStream<GetObjectResponse> stream =
                                s3Client.getObject(request);

                        return stream;

                    } catch (S3Exception e) {
                        if (e.statusCode() == 404) {
                            throw new StorageFileNotFoundException(
                                    "Could not find stored file.",
                                    e
                            );
                        }

                        throw new StorageException(
                                "Failed to retrieve file from AWS S3.",
                                e
                        );
                    }
                }
            };

        } catch (S3Exception e) {

            if (e.statusCode() == 404) {
                throw new StorageFileNotFoundException(
                        "Could not find stored file.",
                        e
                );
            }

            throw new StorageException(
                    "Failed to retrieve file from AWS S3.",
                    e
            );
        }
    }

    /**
     * Deletes an object from the configured S3 bucket.
     *
     * @param filename S3 object key to delete
     * @throws StorageException if the filename is invalid or deletion fails
     */
    @Override
    public void delete(String filename) {

        validateFilename(filename);

        try {
            s3Client.deleteObject(
                    DeleteObjectRequest.builder()
                            .bucket(bucket)
                            .key(filename)
                            .build()
            );

        } catch (S3Exception e) {
            throw new StorageException(
                    "Failed to delete file from AWS S3.",
                    e
            );
        }
    }

    /**
     * Validates an S3 object key to prevent invalid or path-like filenames.
     *
     * <p>Rejects null, blank, and path-containing filenames.</p>
     *
     * @param filename S3 object key to validate
     * @throws StorageException if the filename is invalid
     */
    private void validateFilename(String filename) {

        if (filename == null
                || filename.isBlank()
                || filename.contains("/")
                || filename.contains("\\")
                || filename.equals(".")
                || filename.equals("..")) {
            throw new StorageException(
                    "Invalid storage filename."
            );
        }
    }
}