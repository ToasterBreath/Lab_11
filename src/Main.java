
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        // Set Look and Feel to System Look and Feel for a modern, decent appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default Swing look and feel
        }

        SwingUtilities.invokeLater(() -> {
            RecursiveListerFrame frame = new RecursiveListerFrame();
            frame.setVisible(true);
        });
    }
}

class RecursiveListerFrame extends JFrame {
    private final JTextArea textArea;
    private final JButton startButton;
    private final JButton quitButton;
    private int fileCount = 0;
    private int directoryCount = 0;

    public RecursiveListerFrame() {
        super("Recursive Directory File Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 600);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);

        // Main layout panel with border and spacing
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // 1. Title JLabel
        JLabel titleLabel = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setBorder(new EmptyBorder(5, 5, 10, 5));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 2. JTextArea with JScrollPane
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        textArea.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 3. Button Controls (Start and Quit)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        startButton = new JButton("Start (Select Directory)");
        startButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        startButton.setPreferredSize(new Dimension(220, 38));
        startButton.setToolTipText("Select a directory using JFileChooser and list all contained files recursively.");

        quitButton = new JButton("Quit");
        quitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        quitButton.setPreferredSize(new Dimension(120, 38));
        quitButton.setToolTipText("Exit the application.");

        buttonPanel.add(startButton);
        buttonPanel.add(quitButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Action Listeners
        startButton.addActionListener(new StartButtonListener());
        quitButton.addActionListener(e -> System.exit(0));
    }

    private class StartButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            // Set JFileChooser to only allow directory selection
            fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            fileChooser.setDialogTitle("Select a Directory to List Files Recursively");
            fileChooser.setCurrentDirectory(new File("."));

            int choice = fileChooser.showOpenDialog(RecursiveListerFrame.this);
            if (choice == JFileChooser.APPROVE_OPTION) {
                File selectedDirectory = fileChooser.getSelectedFile();
                if (selectedDirectory != null && selectedDirectory.exists() && selectedDirectory.isDirectory()) {
                    processDirectory(selectedDirectory);
                } else {
                    JOptionPane.showMessageDialog(
                            RecursiveListerFrame.this,
                            "Please select a valid existing directory.",
                            "Invalid Directory",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        }
    }

    private void processDirectory(File rootDirectory) {
        textArea.setText("");
        fileCount = 0;
        directoryCount = 0;

        startButton.setEnabled(false);
        textArea.append("Root Directory: " + rootDirectory.getAbsolutePath() + "\n");
        textArea.append("Scanning files and subdirectories recursively...\n");
        textArea.append("=".repeat(80) + "\n\n");

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                listFilesRecursively(rootDirectory);
                return null;
            }

            @Override
            protected void done() {
                textArea.append("\n" + "=".repeat(80) + "\n");
                textArea.append(String.format("Scan Complete! Found %d file(s) across %d sub-directory(ies).\n", fileCount, directoryCount));
                textArea.setCaretPosition(0);
                startButton.setEnabled(true);
            }
        };

        worker.execute();
    }

    public void listFilesRecursively(File directory) {
        if (directory == null || !directory.exists() || !directory.isDirectory()) {
            return;
        }

        File[] files = directory.listFiles();
        if (files == null) {
            return; // Directory cannot be read / permission denied
        }

        for (File file : files) {
            if (file.isDirectory()) {
                directoryCount++;
                textArea.append("[DIR]  " + file.getAbsolutePath() + "\n");
                // Recursive call for subdirectories
                listFilesRecursively(file);
            } else if (file.isFile()) {
                fileCount++;
                textArea.append("       " + file.getAbsolutePath() + "\n");
            }
        }
    }

    // Getters for testing/verification if needed
    public JTextArea getTextArea() {
        return textArea;
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getQuitButton() {
        return quitButton;
    }

    public int getFileCount() {
        return fileCount;
    }

    public int getDirectoryCount() {
        return directoryCount;
    }
}
