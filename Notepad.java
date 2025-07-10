import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


public class Notepad extends JFrame implements ActionListener {
    private JTabbedPane tabbedPane;
    private List<DocumentTab> openTabs;

    JMenuBar menuBar;
    JMenu fileMenu, editMenu, subMenu;
    JMenuItem save, saveAs, open, newFile, exit, cut, copy, paste, find, replace, closeTab;
    JLabel statusBar;

    private AutoSave autoSave;

    public Notepad() {
        super("Notepad");
        
        statusBar = new JLabel("Characters: 00 | Lines: 00");
        add(statusBar, BorderLayout.SOUTH);

        tabbedPane = new JTabbedPane();
        openTabs = new ArrayList<>();
        add(tabbedPane, BorderLayout.CENTER);

        tabbedPane.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent ce) {
                updateStatusBar();
                updateTitle();
            }
        });

        createNewTab();

        menuBar = new JMenuBar();

        fileMenu = new JMenu("File");
        editMenu = new JMenu("Edit");
        subMenu = new JMenu("Sub Menu");

        save = new JMenuItem("Save");
        saveAs = new JMenuItem("Save As");
        open = new JMenuItem("Open");
        newFile = new JMenuItem("New");
        exit = new JMenuItem("Exit");
        cut = new JMenuItem("Cut");
        copy = new JMenuItem("Copy");
        paste = new JMenuItem("Paste");
        find = new JMenuItem("Find");
        replace = new JMenuItem("Replace");
        closeTab = new JMenuItem("Close Tab");

        newFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
        open.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
        save.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        saveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
        exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        closeTab.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_W, ActionEvent.CTRL_MASK));
        cut.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
        copy.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
        paste.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
        find.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));

        fileMenu.add(newFile);
        fileMenu.addSeparator();
        fileMenu.add(open);
        fileMenu.addSeparator();
        fileMenu.add(save);
        fileMenu.addSeparator();
        fileMenu.add(saveAs);
        fileMenu.addSeparator();
        fileMenu.add(exit);
        fileMenu.add(closeTab);

        editMenu.add(cut);
        editMenu.add(copy);
        editMenu.add(paste);
        editMenu.addSeparator();
        editMenu.add(subMenu);

        subMenu.add(find);
        subMenu.add(replace);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        setJMenuBar(menuBar);

        save.addActionListener(this);
        saveAs.addActionListener(this);
        open.addActionListener(this);
        newFile.addActionListener(this);
        exit.addActionListener(this);
        closeTab.addActionListener(this);
        cut.addActionListener(this);
        copy.addActionListener(this);
        paste.addActionListener(this);
        find.addActionListener(this);
        replace.addActionListener(this);

        autoSave = new AutoSave(this);
        autoSave.start();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (autoSave != null) {
                autoSave.endThread();
            }
            saveFile();
        }));

        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent ae) {
        String action = ae.getActionCommand();
        switch (action) {
            case "Save":
                saveFile();
                break;
            case "Save As":
                saveFileAs();
                break;
            case "Open":
                if(confirmSave()){
                    openFile();
                }
                break;
            case "New":
                if(confirmSave()){
                    newFile();
                }
                break;
            case "Exit":
                exit();
                break;
            case "Copy":
                getCurrentTab().textArea.copy();
                break;
            case "Cut":
                getCurrentTab().textArea.cut();
                break;
            case "Paste":
                getCurrentTab().textArea.paste();
                break;
            case "Find":
            case "Replace":
                new FindAndReplace(this, getCurrentTab().textArea);
                break;
            case "Close Tab":
                closeCurrentTab();
                break;
        }
    }

    private void createNewTab() {
        final DocumentTab tab = new DocumentTab();
    
        tab.textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent de) {
                markModified(tab);
                updateStatusBar();
            }
    
            public void removeUpdate(DocumentEvent de) {
                markModified(tab);
                updateStatusBar();
            }
    
            public void changedUpdate(DocumentEvent de) {
                markModified(tab);
                updateStatusBar();
            }
        });
    
        tab.textArea.addCaretListener(new CaretListener() {
            public void caretUpdate(CaretEvent ce) { updateStatusBar(); }
        });
    
        openTabs.add(tab);
        tabbedPane.addTab(tab.getTitle(), tab.scrollPane);
        tabbedPane.setSelectedComponent(tab.scrollPane);
    
        updateTitle();
        updateStatusBar();
    }

    private void markModified(DocumentTab tab) {
        tab.isModified = true;
        updateTabTitle(tab);
    }
    
    private void updateTabTitle(DocumentTab tab) {
        int index = openTabs.indexOf(tab);
        if (index != -1) {
            String title = (tab.currentFile != null) ? tab.currentFile.getName() : "Untitled";
            if (tab.isModified) title += "*";
            tabbedPane.setTitleAt(index, title);
            if (getCurrentTab() == tab) updateTitle();
        }
    }


    private DocumentTab getCurrentTab() {
        int index = tabbedPane.getSelectedIndex();
        return (index >= 0) ? openTabs.get(index) : null;
    }

    private void updateStatusBar() {
        DocumentTab currentTab = getCurrentTab();
        if (currentTab == null) {
            statusBar.setText("No file open.");
            return;
        }
    
        try {
            int caretPosition = currentTab.textArea.getCaretPosition();
            int line = currentTab.textArea.getLineOfOffset(caretPosition);
            int col = caretPosition - currentTab.textArea.getLineStartOffset(line);
    
            String content = currentTab.textArea.getText();
            int chars = content.length();
            int words = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
    
            statusBar.setText("Line: " + (line + 1) + " | Col: " + (col + 1) +
                    " | Chars: " + chars + " | Words: " + words);
        } catch (BadLocationException e) {
            statusBar.setText("Line: 1 | Col: 1 | Chars: 0 | Words: 0");
        }
    }


    private void updateTitle() {
        DocumentTab tab = getCurrentTab();
        if (tab != null) {
            String title = (tab.currentFile != null) ? tab.currentFile.getName() : "Untitled";
            if (tab.isModified) {
                title += "*";
            }
            setTitle(title + " - Notepad");
        } else {
            setTitle("Notepad");
        }
    }


    private boolean confirmSave() {
        DocumentTab tab = getCurrentTab();
        if (tab == null || !tab.isModified) {
            return true;
        }
    
        int option = JOptionPane.showConfirmDialog(this,
            "Do you want to save changes to " + tab.getTitle() + "?",
            "Notepad",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE);
    
        if (option == JOptionPane.YES_OPTION) {
            return saveFile();
        } else if (option == JOptionPane.NO_OPTION) {
            return true;
        }
        return false;
    }


    private void openFile() {
        FileDialog fileDialog = new FileDialog(this, "Open", FileDialog.LOAD);
        fileDialog.setVisible(true);
        String directory = fileDialog.getDirectory();
        String fileName = fileDialog.getFile();
    
        if (fileName != null) {
            File file = new File(directory, fileName);
    
            for (DocumentTab tab : openTabs) {
                if (file.equals(tab.currentFile)) {
                    tabbedPane.setSelectedComponent(tab.scrollPane);
                    return;
                }
            }
    
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    content.append(line).append("\n");
                }
    
                DocumentTab tab = new DocumentTab();
                tab.textArea.setText(CaesarCipher.decrypt(content.toString()));
                tab.currentFile = file;
                tab.isModified = false;
    
                openTabs.add(tab);
                tabbedPane.addTab(tab.getTitle(), tab.scrollPane);
                int index = tabbedPane.indexOfComponent(tab.scrollPane);
                tabbedPane.setToolTipTextAt(index, file.getAbsolutePath());
                tabbedPane.setSelectedComponent(tab.scrollPane);
                updateTitle();
                updateStatusBar();
    
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error opening file: " + e.getMessage());
            }
        }
    }



    private void newFile() {
        createNewTab();
    }

    public boolean saveFile() {
        DocumentTab tab = getCurrentTab();
        if (tab == null) return false;
    
        if (tab.currentFile != null) {
            return saveToFile(tab, tab.currentFile);
        } else {
            return saveFileAs();
        }
    }


    public boolean saveFileAs() {
        DocumentTab tab = getCurrentTab();
        if (tab == null) return false;
    
        FileDialog fileDialog = new FileDialog(this, "Save As", FileDialog.SAVE);
        fileDialog.setFile("*.txt");
        fileDialog.setVisible(true);
    
        String directory = fileDialog.getDirectory();
        String fileName = fileDialog.getFile();
        if (fileName == null) return false;
    
        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }
    
        File file = new File(directory, fileName);
        return saveToFile(tab, file);
    }


    public boolean saveToFile(DocumentTab tab, File file) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(CaesarCipher.encrypt(tab.textArea.getText()));
            tab.currentFile = file;
            tab.isModified = false;
            updateTabTitle(tab);
    
            String currentStatus = statusBar.getText();
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            String updatedStatus = currentStatus + " File saved at: " + time;
            statusBar.setText(updatedStatus);
    
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error saving file: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void closeCurrentTab() {
        DocumentTab tab = getCurrentTab();
        if (tab == null) return;
    
        if (!tab.isModified || confirmSave()) {
            int index = tabbedPane.getSelectedIndex();
            tabbedPane.remove(index);
            openTabs.remove(tab);
    
            if (tabbedPane.getTabCount() == 0) {
                updateTitle();
                statusBar.setText("No file open.");
            } else {
                updateTitle();
                updateStatusBar();
            }

        }
    }


    private void exit() {
        if (autoSave != null) autoSave.endThread();
    
        for (int i = 0; i < openTabs.size(); i++) {
            tabbedPane.setSelectedIndex(i); 
            if (!confirmSave()) return;    
        }
    
        System.exit(0);
    }

    public List<DocumentTab> getOpenTabs() {
        return openTabs;
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable(){
            public void run(){
                new Notepad();
            }
        });
    }
}