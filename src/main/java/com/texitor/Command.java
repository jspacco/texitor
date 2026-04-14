package com.texitor;

public interface Command {
    void execute();
    void undo();
    String getDescription();
}
