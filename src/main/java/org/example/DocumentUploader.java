package org.example;

import java.util.Map;

public interface DocumentUploader {
    boolean saveDocument(String url);
    Map<String, String> getDocumentUrls();
}
