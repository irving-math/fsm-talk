package org.example;

import java.util.HashMap;
import java.util.Map;

public class DocumentUploaderImplV2 implements DocumentUploader{
    User user;
    Map<String, String> documentUrls;

    public DocumentUploaderImplV2(User user) {
        this.user = user;
        this.documentUrls = new HashMap<>();
    }

    @Override
public boolean saveDocument(String url) {
    if (user.age >= 18) {
        if (!documentUrls.containsKey("INE_FRONT")) {
            documentUrls.put("INE_FRONT", url);
            IO.println("Sube la parte trasera de tu INE");
            return false;
        }

        if (!documentUrls.containsKey("INE_BACK")) {
            documentUrls.put("INE_BACK", url);
            IO.println("Sube tu comprobante de domicilio por favor");
            return false;
        }

        if (!documentUrls.containsKey("COMPROBANTE_INGRESOS")) {
            documentUrls.put("COMPROBANTE_DOMICILIO", url);
            IO.println("Sube tu comprobante de ingresos por favor");
            return false;
        }

        documentUrls.put("COMPROBANTE_DOMICILIO", url);
        IO.println("Documentos completados");
        return true;
    }

    if (!documentUrls.containsKey("CURP")) {
        documentUrls.put("CURP", url);
        IO.println("Sube tu comprobante de domicilio por favor");
        return false;
    }

    documentUrls.put("COMPROBANTE_DOMICILIO", url);
    IO.println("Documentos completados");
    return true;
}

    @Override
    public Map<String, String> getDocumentUrls() {
        return documentUrls;
    }
}