package com.texitor;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DocumentModel document = new DocumentModel();
            CommandHistory history = new CommandHistory();
            EditorController controller = new EditorController(document, history);
            EditorView view = new EditorView(controller, document, history);
            
            controller.setView(view);
            view.setVisible(true);
        });
    }
}
