package com.texitor;

public class DocumentModel {
    private StringBuilder content;
    private boolean modified;
    private java.io.File currentFile;

    public DocumentModel() {
        this.content = new StringBuilder();
        this.modified = false;
        this.currentFile = null;
    }

    public void insert(int position, String text) {
        if (position >= 0 && position <= content.length()) {
            content.insert(position, text);
            modified = true;
        }
    }

    public void delete(int start, int length) {
        if (start >= 0 && start + length <= content.length()) {
            content.delete(start, start + length);
            modified = true;
        }
    }

    public void replace(int position, int length, String newText) {
        if (position >= 0 && position + length <= content.length()) {
            content.replace(position, position + length, newText);
            modified = true;
        }
    }

    public String getText() {
        return content.toString();
    }

    public String getText(int start, int end) {
        if (start >= 0 && end <= content.length() && start <= end) {
            return content.substring(start, end);
        }
        return "";
    }

    public int getLength() {
        return content.length();
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean modified) {
        this.modified = modified;
    }

    public String getFileName() {
        return currentFile == null ? "Untitled" : currentFile.getName();
    }

    public java.io.File getCurrentFile() {
        return currentFile;
    }

    public void setCurrentFile(java.io.File file) {
        this.currentFile = file;
    }

    public void clear() {
        content.setLength(0);
        modified = false;
        currentFile = null;
    }
}
