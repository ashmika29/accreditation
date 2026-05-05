package com.audit.accreditation_system.service;

import com.audit.accreditation_system.model.Criteria;
import com.audit.accreditation_system.model.Document;
import com.audit.accreditation_system.model.User;
import com.audit.accreditation_system.repository.CriteriaRepository;
import com.audit.accreditation_system.repository.DocumentRepository;
import com.audit.accreditation_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/*
 * Service layer:
 * Owns file validation, local storage, and document metadata persistence.
 */
@Service
public class DocumentService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp");

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png", "gif", "webp");

    private final DocumentRepository documentRepository;
    private final CriteriaRepository criteriaRepository;
    private final UserRepository userRepository;
    private final Path uploadDirectory;

    public DocumentService(
            DocumentRepository documentRepository,
            CriteriaRepository criteriaRepository,
            UserRepository userRepository,
            @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.documentRepository = documentRepository;
        this.criteriaRepository = criteriaRepository;
        this.userRepository = userRepository;
        this.uploadDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<Document> findAllDocuments() {
        return documentRepository.findAll();
    }

    @Transactional
    public Document uploadDocument(Long criteriaId, String username, MultipartFile file) {
        validateFile(file);

        Criteria criteria = criteriaRepository.findById(criteriaId)
                .orElseThrow(() -> new IllegalArgumentException("Criteria not found: " + criteriaId));
        User uploadedBy = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String storedName = UUID.randomUUID() + "-" + originalName;
        Path targetPath = uploadDirectory.resolve(storedName).normalize();

        if (!targetPath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        try {
            Files.createDirectories(uploadDirectory);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store uploaded file", ex);
        }

        Document document = new Document(originalName, targetPath.toString(), criteria, uploadedBy);
        return documentRepository.save(document);
    }

    @Transactional(readOnly = true)
    public Document findDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
    }

    @Transactional(readOnly = true)
    public Resource loadDocumentResource(Long id) {
        Document document = findDocument(id);
        try {
            Path filePath = Paths.get(document.getFilePath()).toAbsolutePath().normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalStateException("Document file is not readable");
            }

            return resource;
        } catch (MalformedURLException ex) {
            throw new IllegalStateException("Document file path is invalid", ex);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file to upload");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = getExtension(originalName);
        String contentType = file.getContentType();

        if (!ALLOWED_EXTENSIONS.contains(extension)
                || contentType == null
                || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Only PDF and image files are allowed");
        }
    }

    private String getExtension(String fileName) {
        int index = fileName == null ? -1 : fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
