import javax.swing.*;

import java.awt.*;
import java.io.*;

public class CreateCards {

	JTextField[] textFields;
	JTextField deckNameField;
	int numCards;

	public CreateCards() {
		JFrame frame = new JFrame("Flash Card Setup");
		frame.setSize(300, 300);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		String input = JOptionPane.showInputDialog(frame, "Number of cards:", "0");
		if (input == null) {
			frame.dispose();
			return;
		}
		try {
			numCards = Integer.parseInt(input);
			if (numCards < 0) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(frame, "Invalid number of cards. Setup will exit.", "Error", JOptionPane.ERROR_MESSAGE);
			frame.dispose();
			return;
		}

		JPanel panel = new JPanel(new GridLayout(numCards + 3, 2, 1, 1));
		JScrollPane scrollPane = new JScrollPane(panel);
		panel.add(new JLabel("Name of Deck:"));
		deckNameField = new JTextField(10);
		panel.add(deckNameField);
		panel.add(new JLabel("Front:", SwingConstants.CENTER));
		panel.add(new JLabel("Back:", SwingConstants.CENTER));
		textFields = new JTextField[2 * numCards];
		for (int x = 0; x < textFields.length; x++) {
			textFields[x] = new JTextField(10);
			panel.add(textFields[x]);
		}
		JButton create = new JButton("Create!");
		create.addActionListener(ae -> {
			String deckName = deckNameField.getText().trim();
			if (deckName.isEmpty()) {
				JOptionPane.showMessageDialog(frame, "Please enter a valid Deck Name.", "Error", JOptionPane.ERROR_MESSAGE);
				return;
			}
			try (PrintWriter writer = new PrintWriter(new File(deckName + ".txt"))) {
				writer.println(numCards);
				for (JTextField jTextField : textFields) {
					writer.println(jTextField.getText());
				}
				JOptionPane.showMessageDialog(scrollPane, "Successfully created " + deckName + ".txt");
			} catch (IOException e) {
				JOptionPane.showMessageDialog(frame, "Error creating deck file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				e.printStackTrace();
			}
		});
		panel.add(create);
		JButton close = new JButton("Close");
		close.addActionListener(ae -> frame.dispose());
		panel.add(close);
		frame.add(scrollPane);
		frame.setVisible(true);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(CreateCards::new);
	}
}
