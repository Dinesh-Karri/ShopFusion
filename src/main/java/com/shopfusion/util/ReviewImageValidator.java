package com.shopfusion.util;

import com.shopfusion.model.ReviewImageUpload;
import com.shopfusion.service.ReviewSubmissionResult;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * Security validator and safe file-naming utility for customer review images.
 *
 * Implements strict server-side validation:
 * 1. Allowed formats ONLY: JPEG, PNG, WEBP.
 * 2. Magic-byte signature verification (never trusts browser Content-Type or file extension alone).
 * 3. Rejects mismatched extension/content combinations (e.g. evil.exe renamed to photo.jpg).
 * 4. Maximum size: 5 MB per individual image.
 * 5. Maximum images: 5 per review.
 * 6. Generates collision-resistant, cryptographically random, safe server-side filenames.
 */
public final class ReviewImageValidator {

    public static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB
    public static final int MAX_IMAGES_PER_REVIEW = 5;

    // Supported formats and mime-types
    public static final String FORMAT_JPEG = "JPEG";
    public static final String FORMAT_PNG = "PNG";
    public static final String FORMAT_WEBP = "WEBP";

    public static final String MIME_JPEG = "image/jpeg";
    public static final String MIME_PNG = "image/png";
    public static final String MIME_WEBP = "image/webp";

    // PNG magic bytes: 89 50 4E 47 0D 0A 1A 0A
    private static final byte[] PNG_SIGNATURE = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    // WEBP RIFF header: "RIFF" (bytes 0-3) and "WEBP" (bytes 8-11)
    private static final byte[] RIFF_HEADER = new byte[]{0x52, 0x49, 0x46, 0x46};
    private static final byte[] WEBP_HEADER = new byte[]{0x57, 0x45, 0x42, 0x50};

    // GIF magic bytes: "GIF87a" or "GIF89a"
    private static final byte[] GIF_HEADER = new byte[]{0x47, 0x49, 0x46};

    // PDF magic bytes: "%PDF-"
    private static final byte[] PDF_HEADER = new byte[]{0x25, 0x50, 0x44, 0x46};

    // DOS / Windows PE Executable magic bytes: "MZ"
    private static final byte[] EXE_HEADER = new byte[]{0x4D, 0x5A};

    // Linux ELF Executable: 7F 45 4C 46
    private static final byte[] ELF_HEADER = new byte[]{0x7F, 0x45, 0x4C, 0x46};

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private ReviewImageValidator() {
        // Prevent instantiation
    }

    /**
     * Validates an uploaded image by raw bytes and submitted filename.
     *
     * @param data              Raw byte array of the uploaded image
     * @param submittedFileName Name submitted by the client
     * @return ValidationResult indicating success or specific error details
     */
    public static ValidationResult validateImage(byte[] data, String submittedFileName) {
        // 1. Check null or empty
        if (data == null || data.length == 0) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "Uploaded image file is empty."
            );
        }

        // 2. Check maximum file size (5 MB)
        if (data.length > MAX_FILE_SIZE) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_IMAGE_TOO_LARGE,
                    "Image file exceeds maximum allowed size of 5 MB."
            );
        }

        // 3. Inspect declared filename for path traversal or malicious characters
        if (submittedFileName == null || submittedFileName.trim().isEmpty()) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "Uploaded image filename is missing."
            );
        }

        String sanitizedName = submittedFileName.trim();
        if (sanitizedName.contains("\0") || sanitizedName.contains("..") ||
                sanitizedName.contains("/") || sanitizedName.contains("\\")) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "Invalid image filename containing disallowed path characters."
            );
        }

        // 4. Extract and check declared extension
        int dotIdx = sanitizedName.lastIndexOf('.');
        if (dotIdx < 0 || dotIdx == sanitizedName.length() - 1) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "Uploaded image file lacks a valid extension."
            );
        }

        String ext = sanitizedName.substring(dotIdx).toLowerCase(Locale.ROOT);
        if (!ext.equals(".jpg") && !ext.equals(".jpeg") && !ext.equals(".png") && !ext.equals(".webp")) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "Unsupported image format '" + ext + "'. Only JPEG, PNG, and WEBP are supported."
            );
        }

        // 5. Inspect magic bytes for actual content format
        String detectedFormat = detectFormat(data);
        if (detectedFormat == null) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "File content is not a recognized JPEG, PNG, or WEBP image."
            );
        }

        // 6. Check for disallowed / dangerous types (SVG, GIF, PDF, Executables)
        if (isDisallowedType(data)) {
            return ValidationResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                    "Disallowed file type detected. Executables, scripts, SVGs, GIFs, and documents are forbidden."
            );
        }

        // 7. Verify extension matches detected magic-byte format
        if (FORMAT_JPEG.equals(detectedFormat)) {
            if (!ext.equals(".jpg") && !ext.equals(".jpeg")) {
                return ValidationResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                        "Mismatched file extension and content: file content is JPEG but extension is '" + ext + "'."
                );
            }
        } else if (FORMAT_PNG.equals(detectedFormat)) {
            if (!ext.equals(".png")) {
                return ValidationResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                        "Mismatched file extension and content: file content is PNG but extension is '" + ext + "'."
                );
            }
        } else if (FORMAT_WEBP.equals(detectedFormat)) {
            if (!ext.equals(".webp")) {
                return ValidationResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                        "Mismatched file extension and content: file content is WEBP but extension is '" + ext + "'."
                );
            }
        }

        // 8. Canonical extension and MIME type
        String canonicalExt = switch (detectedFormat) {
            case FORMAT_JPEG -> ".jpg";
            case FORMAT_PNG -> ".png";
            case FORMAT_WEBP -> ".webp";
            default -> ext;
        };

        String mimeType = switch (detectedFormat) {
            case FORMAT_JPEG -> MIME_JPEG;
            case FORMAT_PNG -> MIME_PNG;
            case FORMAT_WEBP -> MIME_WEBP;
            default -> "application/octet-stream";
        };

        ReviewImageUpload upload = new ReviewImageUpload(data, sanitizedName, detectedFormat, mimeType, canonicalExt);
        return ValidationResult.success(upload);
    }

    /**
     * Validates a ReviewImageUpload DTO.
     */
    public static ValidationResult validate(ReviewImageUpload upload) {
        if (upload == null) {
            return ValidationResult.failure(ReviewSubmissionResult.ERROR_INVALID_IMAGE, "Image upload cannot be null.");
        }
        return validateImage(upload.getData(), upload.getOriginalFileName());
    }

    /**
     * Detects image format from magic bytes.
     *
     * @param data File content bytes
     * @return FORMAT_JPEG, FORMAT_PNG, FORMAT_WEBP, or null if unknown
     */
    public static String detectFormat(byte[] data) {
        if (data == null || data.length < 3) {
            return null;
        }

        // 1. JPEG: starts with FF D8 FF
        if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return FORMAT_JPEG;
        }

        // 2. PNG: 8-byte signature
        if (data.length >= 8 && matchesPrefix(data, PNG_SIGNATURE)) {
            return FORMAT_PNG;
        }

        // 3. WEBP: RIFF + 4 bytes length + WEBP
        if (data.length >= 12 && matchesPrefix(data, RIFF_HEADER) && matchesOffset(data, 8, WEBP_HEADER)) {
            return FORMAT_WEBP;
        }

        return null;
    }

    /**
     * Checks if the file matches known dangerous signatures.
     */
    public static boolean isDisallowedType(byte[] data) {
        if (data == null || data.length < 3) {
            return false;
        }

        // GIF
        if (matchesPrefix(data, GIF_HEADER)) {
            return true;
        }

        // PDF
        if (data.length >= 4 && matchesPrefix(data, PDF_HEADER)) {
            return true;
        }

        // Windows PE (EXE/DLL)
        if (matchesPrefix(data, EXE_HEADER)) {
            return true;
        }

        // Linux ELF
        if (data.length >= 4 && matchesPrefix(data, ELF_HEADER)) {
            return true;
        }

        // Text / XML / SVG detection in initial bytes
        String prefixText = new String(data, 0, Math.min(data.length, 256)).toLowerCase(Locale.ROOT);
        if (prefixText.contains("<svg") || prefixText.contains("<?xml") || prefixText.contains("<html") ||
                prefixText.contains("<script")) {
            return true;
        }

        return false;
    }

    /**
     * Generates a safe, unforgeable, server-side filename using the pattern:
     * review_<reviewId>_<random-safe-id>.<extension>
     *
     * @param reviewId  Server-derived review identifier
     * @param extension Canonical file extension (e.g. ".jpg", ".png", ".webp")
     * @return Generated safe filename
     */
    public static String generateSafeFileName(Long reviewId, String extension) {
        if (reviewId == null || reviewId <= 0) {
            throw new IllegalArgumentException("Valid review ID required for filename generation.");
        }

        String safeExt;
        if (extension != null) {
            String ext = extension.toLowerCase(Locale.ROOT).trim();
            if (!ext.startsWith(".")) {
                ext = "." + ext;
            }
            if (ext.equals(".jpg") || ext.equals(".jpeg") || ext.equals(".png") || ext.equals(".webp")) {
                safeExt = ext;
            } else {
                safeExt = ".jpg";
            }
        } else {
            safeExt = ".jpg";
        }

        byte[] randomBytes = new byte[8];
        SECURE_RANDOM.nextBytes(randomBytes);
        String randomHex = HexFormat.of().formatHex(randomBytes);

        return "review_" + reviewId + "_" + randomHex + safeExt;
    }

    private static boolean matchesPrefix(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) return false;
        }
        return true;
    }

    private static boolean matchesOffset(byte[] data, int offset, byte[] target) {
        if (data.length < offset + target.length) return false;
        for (int i = 0; i < target.length; i++) {
            if (data[offset + i] != target[i]) return false;
        }
        return true;
    }

    /**
     * Result of image validation.
     */
    public static final class ValidationResult {
        private final boolean valid;
        private final String errorCode;
        private final String errorMessage;
        private final ReviewImageUpload upload;

        private ValidationResult(boolean valid, String errorCode, String errorMessage, ReviewImageUpload upload) {
            this.valid = valid;
            this.errorCode = errorCode;
            this.errorMessage = errorMessage;
            this.upload = upload;
        }

        public static ValidationResult success(ReviewImageUpload upload) {
            return new ValidationResult(true, null, null, upload);
        }

        public static ValidationResult failure(String errorCode, String errorMessage) {
            return new ValidationResult(false, errorCode, errorMessage, null);
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorCode() {
            return errorCode;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public ReviewImageUpload getUpload() {
            return upload;
        }
    }
}
