package com.scm.SmartContactManager.Validator;

import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FileValidator implements ConstraintValidator<ValidFile, MultipartFile> {

    // Maximum file size: 2MB
    private static final long MAX_FILE_SIZE = 1024 * 1024 * 2;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp"
    );

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {

        // Allow empty files (file upload is optional)
        if (file == null || file.isEmpty()) {
            return true;
        }

        // Validate File Size (Max 2MB)
        if (file.getSize() > MAX_FILE_SIZE) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("File size should be less than 2MB")
                   .addConstraintViolation();
            return false;
        }

        // Validate File Content Type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Only PNG, JPEG, or WEBP image files are allowed")
                   .addConstraintViolation();
            return false;
        }

        return true;
    }
}