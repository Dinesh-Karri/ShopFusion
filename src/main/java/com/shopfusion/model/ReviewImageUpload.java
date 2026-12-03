package com.shopfusion.model;

import java.io.Serializable;

/**
 * Data Transfer Object representing an uploaded image file for a customer review.
 * Holds validated binary bytes, detected format, MIME type, and safe extension.
 * Keeps HTTP Servlet Part dependencies decoupled from business logic and DAO layers.
 */
public class ReviewImageUpload implements Serializable {

    private static final long serialVersionUID = 1L;

    private byte[] data;
    private String originalFileName;
    private String detectedFormat; // JPEG, PNG, WEBP
    private String mimeType;       // image/jpeg, image/png, image/webp
    private String extension;      // .jpg, .png, .webp
    private long size;

    public ReviewImageUpload() {
    }

    public ReviewImageUpload(byte[] data, String originalFileName) {
        this.data = data;
        this.originalFileName = originalFileName;
        this.size = (data != null) ? data.length : 0;
    }

    public ReviewImageUpload(byte[] data, String originalFileName, String detectedFormat,
                             String mimeType, String extension) {
        this.data = data;
        this.originalFileName = originalFileName;
        this.detectedFormat = detectedFormat;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = (data != null) ? data.length : 0;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
        this.size = (data != null) ? data.length : 0;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getDetectedFormat() {
        return detectedFormat;
    }

    public void setDetectedFormat(String detectedFormat) {
        this.detectedFormat = detectedFormat;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }
}
