package org.example;


import com.github.oxo42.stateless4j.StateMachine;
import com.github.oxo42.stateless4j.StateMachineConfig;

import java.util.HashMap;
import java.util.Map;

public class DocumentUploaderImplV3 implements DocumentUploader {
    User user;
    Map<String, String> documentUrls;

    public enum DocumentState {
        CHECK_AGE, INE_FRONT, INE_BACK, INCOMES, CURP, ADDRESS, FINAL
    }
    public enum Trigger {
        DOCUMENT_UPLOAD, AGE_18, AGE_MINOR_18
    }
    StateMachine<DocumentState, Trigger> stateMachine;

    public DocumentUploaderImplV3(User user) {
        this.user = user;
        this.documentUrls = new HashMap<>();
        this.stateMachine = createStateMachine();
        if (user.age >= 18) {
            this.stateMachine.fire(Trigger.AGE_18);
        } else {
            this.stateMachine.fire(Trigger.AGE_MINOR_18);
        }
    }

    public StateMachine<DocumentState, Trigger> createStateMachine() {
        StateMachineConfig<DocumentState, Trigger> config = new StateMachineConfig<>();

        config.configure(DocumentState.CHECK_AGE)
                .permit(Trigger.AGE_18, DocumentState.INE_FRONT)
                .permit(Trigger.AGE_MINOR_18, DocumentState.CURP);

        config.configure(DocumentState.INE_FRONT)
                .permit(Trigger.DOCUMENT_UPLOAD, DocumentState.INE_BACK);

        config.configure(DocumentState.INE_BACK)
                .permit(Trigger.DOCUMENT_UPLOAD, DocumentState.INCOMES)
                .onEntry(() -> IO.println("Sube la parte trasera de tu INE por favor"));

        config.configure(DocumentState.INCOMES)
                .permit(Trigger.DOCUMENT_UPLOAD, DocumentState.ADDRESS)
                .onEntry(() -> IO.println("Sube tu comprobante de ingresos por favor"));

        config.configure(DocumentState.ADDRESS)
                .permit(Trigger.DOCUMENT_UPLOAD, DocumentState.FINAL)
                .onEntry(() -> IO.println("Sube tu comprobante de domicilio por favor"));

        // Flow for minors than age 18
        config.configure(DocumentState.CURP)
                .permit(Trigger.DOCUMENT_UPLOAD, DocumentState.ADDRESS);
        return new StateMachine<>(DocumentState.CHECK_AGE, config);
    }

    @Override
    public boolean saveDocument(String url) {
        DocumentState state = stateMachine.getState();
        documentUrls.put(state.name(), url);
        stateMachine.fire(Trigger.DOCUMENT_UPLOAD);
        return stateMachine.isInState(DocumentState.FINAL);
    }

    @Override
    public Map<String, String> getDocumentUrls() {
        return documentUrls;
    }


}
