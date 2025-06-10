import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

class FindAndReplace extends JDialog {
	JTextField findTextArea, replaceTextArea;
	JButton findNext, replace, replaceAll, cancel;
	JTextArea textArea;

	int foundAtIndex = 0;

	public FindAndReplace(JFrame parent, JTextArea textArea){
		super(parent, "Find And Replace", false);
		this.textArea = textArea;

		setLayout(new GridLayout(3, 4, 5, 5));
		setSize(300, 150);

		findTextArea = new JTextField();
		replaceTextArea = new JTextField();

		findNext = new JButton("Find Next");
		replace = new JButton("Find Next");
		replaceAll = new JButton("Find Next");
		cancel = new JButton("Find Next");
	
		add(new JLabel("Find: "));
		add(findTextArea);
		add(new JLabel("Replace with: "));
		add(replaceTextArea);
		add(findNext);
		add(replace);
		add(replaceAll);
		add(cancel);

		findNext.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				findNext();
			}
		});

		replace.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				replace();
			}
		});

		replaceAll.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				replaceAll();
			}
		});

		cancel.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent e){
				dispose();
			}
		});

		setVisible(true);				
	}

	public void findNext(){
		String text = textArea.getText();
		String toFind = findTextArea.getText();

		if(toFind.isEmpty())
			return;

		foundAtIndex = text.indexOf(toFind, textArea.getCaretPosition());

		if(foundAtIndex >= 0){
			textArea.select(foundAtIndex, foundAtIndex + toFind.length());
			textArea.requestFocus();
		} else{
			JOptionPane.showMessageDialog(this, "No results found!");
		}
	}

	public void replace(){
		String selection = textArea.getSelectedText();
		String toFind = findTextArea.getText();
		String toReplace = replaceTextArea.getText();

		if(selection != null && selection.equals(toFind)) {
			textArea.replaceSelection(toReplace);
		}

		findNext();		
	}

	public void replaceAll(){
		String toFind = findTextArea.getText();
		String toReplace = replaceTextArea.getText();
		String text = textArea.getText();

		if(!toFind.isEmpty()){
			textArea.setText(text.replace(toFind, toReplace));
		}
	}
}