import javax.swing.SwingUtilities;

class AutoSave extends Thread {
    private Notepad notepad;
    private boolean running = true;

    public AutoSave(Notepad notepad) {
        this.notepad = notepad;
    }

    public void run() {
        while (running) {
            try {
                Thread.sleep(10000); 
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        for (DocumentTab tab : notepad.getOpenTabs()) {
                            if (tab.isModified && tab.currentFile != null) {
                                notepad.saveToFile(tab, tab.currentFile);
                            }
                        }
                    }
                });
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void endThread() {
        running = false;
        interrupt();
    }
}
