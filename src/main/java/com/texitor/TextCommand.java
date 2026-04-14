package com.texitor;

public abstract class TextCommand implements Command {
    protected DocumentModel document;
    protected int position;

    public TextCommand(DocumentModel document, int position) {
        this.document = document;
        this.position = position;
    }

    public abstract String getDescription();
}
