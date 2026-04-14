package com.texitor;

public class InsertCommand extends TextCommand {
    private String insertedText;

    public InsertCommand(DocumentModel document, int position, String text) {
        super(document, position);
        this.insertedText = text;
    }

    @Override
    public void execute() {
        document.insert(position, insertedText);
    }

    @Override
    public void undo() {
        document.delete(position, insertedText.length());
    }

    @Override
    public String getDescription() {
        return "Insert '" + insertedText + "' at position " + position;
    }
}
