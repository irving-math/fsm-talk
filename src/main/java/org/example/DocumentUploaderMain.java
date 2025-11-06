package org.example;

public class DocumentUploaderMain {

    static void main(String[] args) {
        User user = new User();
        user.age = 19;
        DocumentUploader documentUploader = new DocumentUploaderImplV3(user);
        boolean result = false;
        do {
            result = documentUploader.saveDocument("http://www.google.com");
        } while (!result);
        IO.println(documentUploader.getDocumentUrls());
    }
}
