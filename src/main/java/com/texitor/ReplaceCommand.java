package com.texitor;

public class ReplaceCommand extends TextCommand {
    private String oldText;
    private String newText;

    public ReplaceCommand(DocumentModel document, int position, String oldText, String newText) {
        super(document, position);
        this.oldText = oldText;
        this.newText = newText;
    }

    @Override
    public void execute() {
        document.replace(position, oldText.length(), newText);
    }

    @Override
    public void undo() {
        document.replace(position, newText.length(), oldText);
    }

    @Override
    public String getDescription() {
        return "Replace '" + oldText + "' with '" + newText + "' at position " + position;
    }
}
