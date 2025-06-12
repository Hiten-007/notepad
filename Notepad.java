import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.text.*;

public class Notepad extends JFrame implements ActionListener {
    JTextArea textArea;
    JMenuBar menuBar;
    JMenu fileMenu, editMenu, subMenu;
    JMenuItem save, saveAs, open, newFile, exit, cut, copy, paste, find;
    JCheckBoxMenuItem replace;
    JLabel statusBar;

    private boolean isModified = false;
    private File currentFile = null;

    public Notepad() {
        super("Notepad");
        textArea = new JTextArea();
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent de) { setModified(true); updateStatusBar(); }
            public void removeUpdate(DocumentEvent de) { setModified(true); updateStatusBar(); }
            public void insertUpdate(DocumentEvent de) { setModified(true); updateStatusBar(); }
        });

        textArea.addCaretListener(new CaretListener() {
            public void caretUpdate(CaretEvent e) {
                updateStatusBar();
            }
        });

        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Arial", Font.PLAIN, 16));

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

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
        replace = new JCheckBoxMenuItem("Replace", true);

        newFile.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, ActionEvent.CTRL_MASK));
        open.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, ActionEvent.CTRL_MASK));
        save.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK));
        saveAs.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK));
        exit.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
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
        cut.addActionListener(this);
        copy.addActionListener(this);
        paste.addActionListener(this);
        find.addActionListener(this);
        replace.addActionListener(this);

        statusBar = new JLabel("Characters: 00 | Lines: 00");
        add(statusBar, BorderLayout.SOUTH);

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
    	        textArea.copy();
    	        break;
    	    case "Cut":
    	    	textArea.cut();
    	    	break;
    	    case "Paste":
    	    	textArea.paste();
    	    	break;
    	    case "Find":
    	    case "Replace":
    	    	new FindAndReplace(this, textArea);
        }
    }

    private void updateStatusBar() {
        try {
            int caretPos = textArea.getCaretPosition();
            int line = textArea.getLineOfOffset(caretPos);
            int col = caretPos - textArea.getLineStartOffset(line);
        
            String text = textArea.getText();
            int chars = text.length();
            int words = text.trim().split("\\s+").length;
    
            statusBar.setText("Line: " + (line+1) + "| Col: " + col + "| Chars: " + chars + "| Words " + words);
        } catch(BadLocationException e){
            e.printStackTrace();
        }
    }



    private void setModified(boolean modified) {
        isModified = modified;
        updateTitle();
    }

    private void updateTitle() {
        String title = (currentFile != null) ? currentFile.getName() : "Untitled";
        if (isModified) 
        	title += "*";
        setTitle(title + " - Notepad");
    }

    private boolean confirmSave() {
        if (!isModified) 
        	return true;
        
        int option = JOptionPane.showConfirmDialog(this,
            "Do you want to save changes?",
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
            try (BufferedReader br = new BufferedReader(new FileReader(directory + fileName))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    content.append(line);
                    content.append("\n");
                }
                textArea.setText(CaesarCipher.decrypt(content.toString()));
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error opening file: " + e.getMessage());
            }
        }
    }

    private void newFile() {
        textArea.setText("");
        currentFile = null;
        setModified(false);
    }

    private boolean saveFile() {
        if (currentFile != null) {
            return saveToFile(currentFile);
        }
        return saveFileAs();
    }

    private boolean saveFileAs() {
        FileDialog fileDialog = new FileDialog(this, "Save As", FileDialog.SAVE);
        fileDialog.setFile("*.txt");
        fileDialog.setVisible(true);
        
        String directory = fileDialog.getDirectory();
        String fileName = fileDialog.getFile();
        if (fileName == null) 
        	return false;
        
        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }
        
        File file = new File(directory, fileName);
        return saveToFile(file);
    }

    private boolean saveToFile(File file) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(CaesarCipher.encrypt(textArea.getText()));
            currentFile = file;
            setModified(false);
            JOptionPane.showMessageDialog(this, "File saved successfully!");
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, 
            	"Error saving file: " + e.getMessage(),
             	"Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void exit() {
        if (confirmSave()) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable(){
        	public void run(){
        		new Notepad();
        	}
        });
    }
}
