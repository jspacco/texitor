package com.texitor;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class EditorView extends JFrame {
    private JTextArea textArea;
    private JLabel statusBar;
    private EditorController controller;
    private DocumentModel document;
    private CommandHistory history;

    private boolean isRefreshing = false;

    public EditorView(EditorController controller, DocumentModel document, CommandHistory history) {
        this.controller = controller;
        this.document = document;
        this.history = history;

        setTitle("Texitor - Untitled");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        statusBar = new JLabel(" Untitled");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        add(statusBar, BorderLayout.SOUTH);

        setupMenuBar();
        setupListeners();
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                controller.exit();
            }
        });

        refresh();
    }

    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open...");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem exitItem = new JMenuItem("Exit");

        newItem.addActionListener(e -> controller.newFile());
        openItem.addActionListener(e -> controller.openFile());
        saveItem.addActionListener(e -> controller.saveFile());
        exitItem.addActionListener(e -> controller.exit());

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Edit Menu
        JMenu editMenu = new JMenu("Edit");
        JMenuItem undoItem = new JMenuItem("Undo");
        JMenuItem redoItem = new JMenuItem("Redo");

        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));

        undoItem.addActionListener(e -> controller.undo());
        redoItem.addActionListener(e -> controller.redo());

        editMenu.add(undoItem);
        editMenu.add(redoItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);

        setJMenuBar(menuBar);
    }

    private void setupListeners() {
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                handleUpdate(e, true);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                handleUpdate(e, false);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Not used for plain text documents
            }

            private void handleUpdate(DocumentEvent e, boolean isInsert) {
                if (isRefreshing) return;
                
                int offset = e.getOffset();
                int length = e.getLength();
                
                if (isInsert) {
                    try {
                        String text = textArea.getText(offset, length);
                        // We need to use SwingUtilities.invokeLater to avoid mutation during notification
                        SwingUtilities.invokeLater(() -> controller.insertText(offset, text));
                    } catch (BadLocationException ex) {
                        ex.printStackTrace();
                    }
                } else {
                    // For removeUpdate, the text is already gone from JTextArea.
                    // But it's STILL in our DocumentModel because the controller hasn't been called yet.
                    SwingUtilities.invokeLater(() -> controller.deleteText(offset, offset + length));
                }
            }
        });
    }

    public void refresh() {
        isRefreshing = true;
        int caretPosition = textArea.getCaretPosition();
        textArea.setText(document.getText());
        try {
            if (caretPosition <= textArea.getDocument().getLength()) {
                textArea.setCaretPosition(caretPosition);
            }
        } catch (Exception e) {
            // Ignore caret position errors during refresh
        }
        
        String title = "Texitor - " + document.getFileName();
        if (document.isModified()) {
            title += " [modified]";
        }
        setTitle(title);
        statusBar.setText(" " + document.getFileName() + (document.isModified() ? " [modified]" : ""));
        
        isRefreshing = false;
    }
}
