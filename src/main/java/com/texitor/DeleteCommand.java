package com.texitor;

public class DeleteCommand extends TextCommand {
    private String deletedText;

    public DeleteCommand(DocumentModel document, int position, String deletedText) {
        super(document, position);
        this.deletedText = deletedText;
    }

    @Override
    public void execute() {
        document.delete(position, deletedText.length());
    }

    @Override
    public void undo() {
        document.insert(position, deletedText);
    }

    @Override
    public String getDescription() {
        return "Delete '" + deletedText + "' at position " + position;
    }
}
