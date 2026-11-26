package com.example.vms.service.validator;

import com.example.vms.exception.custom.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;

/**
 * Validates uploaded vehicle document files before they are stored.
 *
 * <p>Validation checks the file size, extension, declared content type,
 * and file signature. The checks help prevent clients from uploading
 * unsupported file types by changing only the filename or MIME type.</p>
 */
@Component
public class VehicleDocumentFileValidator {

    private static final int SIGNATURE_LENGTH = 8;

    @Value("${spring.servlet.multipart.max-file-size:10MB}")
    private DataSize maxFileSize;

    /**
     * Validates that the supplied file is present, within the configured
     * size limit, and is a supported PDF, JPEG, or PNG file.
     *
     * @param file uploaded multipart file
     * @throws BadRequestException if the file is empty, too large, or invalid
     */
    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please upload a document file.");
        }

        if (file.getSize() > maxFileSize.toBytes()) {
            throw new BadRequestException(
                    "File size exceeds the maximum allowed size."
            );
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {
            throw new BadRequestException("Invalid filename.");
        }

        String extension = StringUtils.getFilenameExtension(originalFilename);

        if (extension == null || extension.isBlank()) {
            throw new BadRequestException("File extension is required.");
        }

        extension = extension.toLowerCase(Locale.ROOT);

        String contentType = file.getContentType();

        boolean supportedType = switch (extension) {
            case "pdf" -> "application/pdf".equalsIgnoreCase(contentType);
            case "jpg", "jpeg" -> "image/jpeg".equalsIgnoreCase(contentType);
            case "png" -> "image/png".equalsIgnoreCase(contentType);
            default -> false;
        };

        if (!supportedType) {
            throw new BadRequestException(
                    "Only PDF, JPEG, and PNG files are allowed."
            );
        }

        validateFileSignature(file, extension);
    }

    /**
     * Checks the file's leading bytes against the expected signature for
     * its extension rather than trusting client-provided metadata.
     *
     * @param file uploaded multipart file
     * @param extension normalized file extension
     * @throws BadRequestException if the signature does not match or cannot
     *                              be read
     */
    private void validateFileSignature(
            MultipartFile file,
            String extension
    ) {
        try (var inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(SIGNATURE_LENGTH);

            boolean validSignature = switch (extension) {
                case "pdf" -> header.length >= 4
                        && header[0] == '%'
                        && header[1] == 'P'
                        && header[2] == 'D'
                        && header[3] == 'F';

                case "png" -> header.length >= 8
                        && (header[0] & 0xFF) == 0x89
                        && header[1] == 'P'
                        && header[2] == 'N'
                        && header[3] == 'G'
                        && header[4] == 0x0D
                        && header[5] == 0x0A
                        && header[6] == 0x1A
                        && header[7] == 0x0A;

                case "jpg", "jpeg" -> header.length >= 3
                        && (header[0] & 0xFF) == 0xFF
                        && (header[1] & 0xFF) == 0xD8
                        && (header[2] & 0xFF) == 0xFF;

                default -> false;
            };

            if (!validSignature) {
                throw new BadRequestException(
                        "File content does not match its extension."
                );
            }
        } catch (IOException exception) {
            throw new BadRequestException(
                    "Unable to read the uploaded file for validation.",
                    exception
            );
        }
    }
}
