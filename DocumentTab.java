import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.Font;
import java.io.File;

public class DocumentTab {
    JTextArea textArea;
    JScrollPane scrollPane;
    File currentFile;
    boolean isModified;

    public DocumentTab() {
        textArea = new JTextArea();
        textArea.setFont(new Font("Arial", Font.PLAIN, 16));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        scrollPane = new JScrollPane(textArea);
    }

    public String getTitle() {
        return (currentFile != null) ? currentFile.getName() : "Untitled";
    }
}
