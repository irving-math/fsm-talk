package org.example;

import java.util.HashMap;
import java.util.Map;

public class DocumentUploaderImpl implements DocumentUploader {
    User user;
    Map<String, String> documentUrls;

    public DocumentUploaderImpl(User user) {
        this.user = user;
        this.documentUrls = new HashMap<>();
    }

    @Override
public boolean saveDocument(String url) {
    if (user.age >= 18) {
        if (documentUrls.containsKey("INE_FRONT")) {
            if (documentUrls.containsKey("INE_BACK")) {
                if (documentUrls.containsKey("COMPROBANTE_INGRESOS")) {
                    documentUrls.put("COMPROBANTE_DOMICILIO", url);
                    IO.println("Documentos completados");
                    return true;
                } else {
                    documentUrls.put("COMPROBANTE_INGRESOS", url);
                    IO.println("Sube tu comprobante de domicilio por favor");
                }
            } else {
                documentUrls.put("INE_BACK", url);
                IO.println("Sube tu comprobante de ingresos por favor");
            }
        } else {
            documentUrls.put("INE_FRONT", url);
            IO.println("Sube la parte trasera de tu INE");
        }
    } else {
        if (this.documentUrls.containsKey("CURP")) {
            documentUrls.put("COMPROBANTE_DOMICILIO", url);
            IO.println("Documentos completados");
            return true;
        } else {
            documentUrls.put("CURP", url);
            IO.println("Sube tu comprobante de domicilio por favor");
        }
    }
    return false;
}

    @Override
    public Map<String, String> getDocumentUrls() {
        return documentUrls;
    }
}