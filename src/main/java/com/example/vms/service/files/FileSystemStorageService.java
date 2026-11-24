package com.example.vms.service.files;

import com.example.vms.config.StorageProperties;
import com.example.vms.exception.custom.StorageException;
import com.example.vms.exception.custom.StorageFileNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileSystemStorageService implements StorageService {

    private final Path rootLocation;


    public FileSystemStorageService(StorageProperties properties) {

        String location = properties.getLocation();

        if (location == null || location.isBlank()) {
            throw new StorageException(
                    "File upload location cannot be empty."
            );
        }

        this.rootLocation = Paths.get(location)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new StorageException("Cannot store an empty file.");
        }

        String extension = StringUtils.getFilenameExtension(
                file.getOriginalFilename()
        );

        if (extension != null && !extension.matches("[a-zA-Z0-9]{1,10}")) {
            throw new StorageException("Invalid file extension.");
        }

        String storedFilename = UUID.randomUUID()
                + (extension == null
                ? ""
                : "." + extension.toLowerCase(Locale.ROOT));

        Path destination = resolveSafePath(storedFilename);

        try {
            Files.createDirectories(rootLocation);

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination);
            }

            return storedFilename;

        } catch (IOException e) {
            throw new StorageException("Failed to store file.", e);
        }
    }


    @Override
    public Path load(String filename) {
        return resolveSafePath(filename);
    }


    @Override
    public Resource loadAsResource(String filename) {

        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

            throw new StorageFileNotFoundException(
                    "Could not read stored file."
            );

        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException(
                    "Could not read stored file.", e
            );
        }
    }


    @Override
    public void init() {

        try {
            Files.createDirectories(rootLocation);

        } catch (IOException e) {
            throw new StorageException(
                    "Could not initialize storage.", e
            );
        }
    }


    @Override
    public void delete(String filename) {

        Path file = resolveSafePath(filename);

        try {
            Files.deleteIfExists(file);

        } catch (IOException e) {
            throw new StorageException("Failed to delete file.", e);
        }
    }


    private Path resolveSafePath(String filename) {

        if (filename == null || filename.isBlank()) {
            throw new StorageException("Invalid storage filename.");
        }

        Path file = rootLocation.resolve(filename)
                .normalize()
                .toAbsolutePath();

        if (!file.startsWith(rootLocation)
                || file.equals(rootLocation)
                || file.getParent() == null
                || !file.getParent().equals(rootLocation)) {

            throw new StorageException("Invalid storage path.");
        }

        return file;
    }
}
