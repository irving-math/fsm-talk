package org.example;


import com.github.oxo42.stateless4j.StateMachine;
import com.github.oxo42.stateless4j.StateMachineConfig;

import java.util.HashMap;
import java.util.Map;

public class DocumentUploaderImplV4 implements DocumentUploader {
    User user;
    Map<String, String> documentUrls;
    DocumentState state;
    public enum DocumentState {
        CHECK_AGE, INE_FRONT, INE_BACK, INCOMES, CURP, ADDRESS, FINAL
    }


    public DocumentUploaderImplV4(User user) {
        this.user = user;
        this.documentUrls = new HashMap<>();
        this.state = DocumentState.CHECK_AGE;
    }

    @Override
public boolean saveDocument(String url) {
    if (state == DocumentState.CHECK_AGE) {
        if (user.age >= 18) {
            state = DocumentState.INE_FRONT;
        } else {
            state = DocumentState.CURP;
        }
    }
    switch (state) {
        case INE_FRONT:
            documentUrls.put("INE_FRONT", url);
            IO.println("Sube la parte trasera de tu INE");
            state = DocumentState.INE_BACK;
            break;
        case INE_BACK:
            documentUrls.put("INE_BACK", url);
            IO.println("Sube tu comprobante de ingresos por favor");
            state = DocumentState.INCOMES;
            break;
        case INCOMES:
            documentUrls.put("INCOMES", url);
            IO.println("Sube tu comprobante de domicilio por favor");
            state = DocumentState.ADDRESS;
            break;
        case CURP:
            documentUrls.put("CURP", url);
            IO.println("Sube tu comprobante de domicilio por favor");
            state = DocumentState.ADDRESS;
            break;
        case ADDRESS:
            documentUrls.put("ADDRESS", url);
            IO.println("Documentos completados");
            state = DocumentState.FINAL;
            return true;
    }
    return false;
}

    @Override
    public Map<String, String> getDocumentUrls() {
        return documentUrls;
    }


}
