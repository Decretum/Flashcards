import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class ViewCards {

	public static final String NEXT_PNG = "next.png";
	public static final String PREVIOUS_PNG = "previous.png";
	public static final String PROJECT_DIRECTORY = "user.dir";
	JFileChooser fileChooser;
	JButton middleButton;
	JButton cardButton;
	JButton choose;
	List<Card> deck;
	int index = -1;

	public ViewCards() {
		fileChooser = new JFileChooser();
		File workingDirectory = new File(System.getProperty(PROJECT_DIRECTORY));
		fileChooser.setCurrentDirectory(workingDirectory);
		fileChooser.setFileFilter(new JavaFileFilter());
		JFrame frame = new JFrame("Flash Cards");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(500, 300);
		middleButton = new JButton("Please select a deck");
		middleButton.addActionListener(ae -> {
			if (deck == null) {
				chooseCardSet();
			} else {
				flip();
			}
		});
		JButton next = new JButton(new ImageIcon(NEXT_PNG));
		next.addActionListener(ae -> nextCard());
		JButton previous = new JButton(new ImageIcon(PREVIOUS_PNG));
		previous.addActionListener(ae -> previousCard());
		cardButton = new JButton("O++O");
		choose = new JButton("Deck Selection");
		choose.addActionListener(ae -> chooseCardSet());
		frame.add(middleButton);
		frame.add(next, BorderLayout.EAST);
		frame.add(previous, BorderLayout.WEST);
		frame.add(choose, BorderLayout.NORTH);
		frame.add(cardButton, BorderLayout.SOUTH);

		// Use key bindings instead of a fragile KeyListener to make hotkeys reliable
		InputMap inputMap = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actionMap = frame.getRootPane().getActionMap();

		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "space_action");
		actionMap.put("space_action", new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// Don't double flip if space is pressed while the middle button is focused
				// (Swing naturally triggers focused buttons on space bar press).
				Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
				if (focusOwner != middleButton) {
					flip();
				}
			}
		});

		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left_action");
		actionMap.put("left_action", new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				previousCard();
			}
		});

		inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right_action");
		actionMap.put("right_action", new AbstractAction() {
			@Override
			public void actionPerformed(ActionEvent e) {
				nextCard();
			}
		});

		frame.setVisible(true);
	}

	private void chooseCardSet() {
		int result = fileChooser.showOpenDialog(null);
		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			try (FileReader fileReader = new FileReader(selectedFile);
				 Scanner scanner = new Scanner(fileReader)) {

				if (!scanner.hasNextInt()) {
					JOptionPane.showMessageDialog(null, "Invalid deck file format. It must start with the number of cards.", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				int numCards = scanner.nextInt();
				if (scanner.hasNextLine()) {
					scanner.nextLine();
				}
				deck = new ArrayList<>(numCards);
				for (int x = 0; x < numCards; x++) {
					if (!scanner.hasNextLine()) {
						break;
					}
					String frontText = scanner.nextLine();
					if (!scanner.hasNextLine()) {
						break;
					}
					String backText = scanner.nextLine();
					Card card = new Card(frontText, backText);
					deck.add(card);
				}
				if (deck.isEmpty()) {
					JOptionPane.showMessageDialog(null, "Deck is empty or invalid.", "Error", JOptionPane.ERROR_MESSAGE);
					return;
				}
				Collections.shuffle(deck);
				index = 0;
				middleButton.setText(deck.get(index).getText());
				cardButton.setText((index + 1) + "/" + deck.size());
				choose.setText(selectedFile.getName());
			} catch (IOException e) {
				JOptionPane.showMessageDialog(null, "Error opening deck: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				e.printStackTrace();
			}
		}
	}

	private void previousCard() {
		if (deck != null && !deck.isEmpty() && index != -1) {
			if (index == 0) {
				index = deck.size() - 1;
			} else {
				index--;
			}
			deck.get(index).resetToFront();
			middleButton.setText(deck.get(index).getText());
			cardButton.setText((index + 1) + "/" + deck.size());
		}
	}

	private void nextCard() {
		if (deck != null && !deck.isEmpty() && index != -1) {
			if (index == deck.size() - 1) {
				index = 0;
			} else {
				index++;
			}
			deck.get(index).resetToFront();
			middleButton.setText(deck.get(index).getText());
			cardButton.setText((index + 1) + "/" + deck.size());
		}
	}

	private void flip() {
		if (index != -1) {
			middleButton.setText(deck.get(index).flipAndGetText());
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(ViewCards::new);
	}
}
