package com.texitor;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class EditorController {
    private DocumentModel document;
    private CommandHistory history;
    private EditorView view;

    public EditorController(DocumentModel document, CommandHistory history) {
        this.document = document;
        this.history = history;
    }

    public void setView(EditorView view) {
        this.view = view;
    }

    public void insertText(int position, String text) {
        Command cmd = new InsertCommand(document, position, text);
        history.execute(cmd);
        view.refresh();
    }

    public void deleteText(int start, int end) {
        String deleted = document.getText(start, end);
        Command cmd = new DeleteCommand(document, start, deleted);
        history.execute(cmd);
        view.refresh();
    }

    public void replaceText(int position, int length, String newText) {
        String oldText = document.getText(position, position + length);
        Command cmd = new ReplaceCommand(document, position, oldText, newText);
        history.execute(cmd);
        view.refresh();
    }

    public void undo() {
        history.undo();
        view.refresh();
    }

    public void redo() {
        history.redo();
        view.refresh();
    }

    public void newFile() {
        if (checkUnsavedChanges()) {
            document.clear();
            history.clear();
            view.refresh();
        }
    }

    public void openFile() {
        if (!checkUnsavedChanges()) return;

        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
                document.clear();
                document.insert(0, content);
                document.setCurrentFile(file);
                document.setModified(false);
                history.clear();
                view.refresh();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(view, "Error opening file: " + e.getMessage());
            }
        }
    }

    public void saveFile() {
        if (document.getCurrentFile() == null) {
            saveFileAs();
        } else {
            saveToFile(document.getCurrentFile());
        }
    }

    public void saveFileAs() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            saveToFile(fileChooser.getSelectedFile());
        }
    }

    private void saveToFile(File file) {
        try {
            Files.write(file.toPath(), document.getText().getBytes());
            document.setCurrentFile(file);
            document.setModified(false);
            view.refresh();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(view, "Error saving file: " + e.getMessage());
        }
    }

    public void exit() {
        if (checkUnsavedChanges()) {
            System.exit(0);
        }
    }

    private boolean checkUnsavedChanges() {
        if (document.isModified()) {
            int option = JOptionPane.showConfirmDialog(view, "Save changes to " + document.getFileName() + "?", "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION);
            if (option == JOptionPane.YES_OPTION) {
                saveFile();
                return !document.isModified();
            } else if (option == JOptionPane.CANCEL_OPTION) {
                return false;
            }
        }
        return true;
    }
}
