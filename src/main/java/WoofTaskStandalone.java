// Dog-themed task manager built with Java Swing
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.util.*;
import java.util.List;

public class WoofTaskStandalone {
    private static final String DATABASE_FILE = "tasks.txt";
    private static final String IMAGES_PATH = "src/main/resources/images/";
    
    private JFrame frame;
    private JPanel taskPanel;
    private JLabel taskCountLabel;
    private JLabel emptyTaskLabel;
    private List<Task> taskList;
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WoofTaskStandalone().createAndShowGUI());
    }
    
    public WoofTaskStandalone() {
        taskList = new ArrayList<>();
        loadTasksFromFile();
    }
    
    private void createAndShowGUI() {
        frame = new JFrame("WoofTask - Task Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.setSize(1000, 700);
        frame.setResizable(false);
        frame.getContentPane().setBackground(new Color(0x212A3E));
        frame.setLocationRelativeTo(null);
        
        // Set application icon
        try {
            ImageIcon icon = new ImageIcon(IMAGES_PATH + "wooftasklogo1.png");
            frame.setIconImage(icon.getImage());
        } catch (Exception e) {
            System.out.println("Could not load application icon");
        }
        
        setupPanels();
        setupButtons();
        updateTaskDisplay();
        
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                saveTasksToFile();
            }
        });
        
        frame.setVisible(true);
    }
    
    private void setupPanels() {
        // Left panel for controls
        RoundedPanel controlPanel = new RoundedPanel(20);
        controlPanel.setBackground(new Color(0x394867));
        controlPanel.setBounds(13, 10, 295, 635);
        controlPanel.setLayout(null);
        
        // Logo
        try {
            JLabel logo = new JLabel();
            ImageIcon logoIcon = new ImageIcon(IMAGES_PATH + "wooftasklogo.png");
            logo.setIcon(logoIcon);
            logo.setBounds(0, 350, 300, 300);
            controlPanel.add(logo);
        } catch (Exception e) {
            System.out.println("Could not load logo");
            JLabel logo = new JLabel("🐕 WoofTask", JLabel.CENTER);
            logo.setFont(new Font("Century Gothic", Font.BOLD, 24));
            logo.setForeground(new Color(0x95c8d8));
            logo.setBounds(0, 350, 295, 100);
            controlPanel.add(logo);
        }
        
        // Task display panel
        taskPanel = new RoundedPanel(20);
        taskPanel.setLayout(new BoxLayout(taskPanel, BoxLayout.Y_AXIS));
        taskPanel.setBackground(new Color(0x567189));
        taskPanel.setBounds(320, 40, 650, 605);
        taskPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Task count panel
        RoundedPanel countPanel = new RoundedPanel(20);
        countPanel.setBounds(900, 5, 70, 30);
        countPanel.setBackground(new Color(0x607099));
        countPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        taskCountLabel = new JLabel("0");
        try {
            ImageIcon todoIcon = new ImageIcon(IMAGES_PATH + "todoimg.png");
            taskCountLabel.setIcon(todoIcon);
        } catch (Exception e) {
            System.out.println("Could not load todo icon");
        }
        taskCountLabel.setFont(new Font("Century Gothic", Font.BOLD, 15));
        taskCountLabel.setIconTextGap(10);
        taskCountLabel.setForeground(Color.WHITE);
        countPanel.add(taskCountLabel);
        
        // Empty task message
        emptyTaskLabel = new JLabel("You have no tasks right now");
        try {
            ImageIcon emptyIcon = new ImageIcon(IMAGES_PATH + "emptytaskimg.png");
            emptyTaskLabel.setIcon(emptyIcon);
        } catch (Exception e) {
            System.out.println("Could not load empty task icon");
        }
        emptyTaskLabel.setFont(new Font("Century Gothic", Font.PLAIN, 15));
        emptyTaskLabel.setHorizontalTextPosition(JLabel.LEFT);
        emptyTaskLabel.setVerticalTextPosition(JLabel.BOTTOM);
        emptyTaskLabel.setForeground(Color.WHITE);
        
        frame.add(controlPanel);
        frame.add(taskPanel);
        frame.add(countPanel);
    }
    
    private void setupButtons() {
        // Create button
        JButton createButton = createStyledButton("Create a task", IMAGES_PATH + "createimg.png");
        createButton.setBounds(20, 30, 250, 85);
        createButton.addActionListener(e -> createTask());
        
        // Update button
        JButton updateButton = createStyledButton("Update a task", IMAGES_PATH + "updateimg.png");
        updateButton.setBounds(20, 150, 250, 85);
        updateButton.addActionListener(e -> updateTask());
        
        // Delete button
        JButton deleteButton = createStyledButton("Delete a task", IMAGES_PATH + "deleteimg.png");
        deleteButton.setBounds(20, 270, 250, 85);
        deleteButton.addActionListener(e -> deleteTask());
        
        // Clear all button
        RoundedButton clearButton = new RoundedButton("Clear All");
        clearButton.setBounds(790, 5, 105, 30);
        try {
            ImageIcon clearIcon = new ImageIcon(IMAGES_PATH + "clearimg.png");
            clearButton.setIcon(clearIcon);
        } catch (Exception e) {
            System.out.println("Could not load clear icon");
        }
        clearButton.setFont(new Font("Century Gothic", Font.BOLD, 15));
        clearButton.setCornerRadius(20);
        clearButton.setBackgroundColor(new Color(0x607099));
        clearButton.setFocusable(false);
        clearButton.setForeground(new Color(0x212A3E));
        clearButton.setIconTextGap(10);
        clearButton.addActionListener(e -> clearAllTasks());
        
        // Add buttons to control panel
        RoundedPanel controlPanel = (RoundedPanel) frame.getContentPane().getComponent(0);
        controlPanel.add(createButton);
        controlPanel.add(updateButton);
        controlPanel.add(deleteButton);
        
        frame.add(clearButton);
    }
    
    private JButton createStyledButton(String text, String iconPath) {
        JButton button = new JButton(text);
        try {
            ImageIcon icon = new ImageIcon(iconPath);
            button.setIcon(icon);
        } catch (Exception e) {
            System.out.println("Could not load icon: " + iconPath);
        }
        button.setFont(new Font("Century Gothic", Font.BOLD, 20));
        button.setFocusable(false);
        button.setForeground(new Color(0x95c8d8));
        button.setBackground(new Color(0x394867));
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private void createTask() {
        String taskDescription = JOptionPane.showInputDialog(frame, "What do you need to do?");
        if (taskDescription != null && !taskDescription.trim().isEmpty()) {
            String subject = JOptionPane.showInputDialog(frame, "Assign subject for this task:");
            if (subject != null && !subject.trim().isEmpty()) {
                Task newTask = new Task(taskDescription.trim(), subject.trim(), false);
                taskList.add(newTask);
                updateTaskDisplay();
                saveTasksToFile();
            }
        }
    }
    
    private void updateTask() {
        if (taskList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No tasks available to update.");
            return;
        }
        
        String[] taskDescriptions = taskList.stream()
            .map(Task::getDisplayText)
            .toArray(String[]::new);
        
        JComboBox<String> taskComboBox = new JComboBox<>(taskDescriptions);
        taskComboBox.setBackground(Color.WHITE);
        taskComboBox.setPreferredSize(new Dimension(300, 30));
        
        Object[] message = {"Select a task to update:", taskComboBox};
        
        int option = JOptionPane.showConfirmDialog(frame, message, "Update a Task", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            int selectedIndex = taskComboBox.getSelectedIndex();
            String[] options = {"Done", "Not Done"};
            int choice = JOptionPane.showOptionDialog(
                frame, "Mark task as:", "Update Task Status",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);
            
            if (choice >= 0) {
                taskList.get(selectedIndex).setCompleted(choice == 0);
                updateTaskDisplay();
                saveTasksToFile();
            }
        }
    }
    
    private void deleteTask() {
        if (taskList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No tasks available to delete.");
            return;
        }
        
        String[] taskDescriptions = taskList.stream()
            .map(Task::getDisplayText)
            .toArray(String[]::new);
        
        JComboBox<String> taskComboBox = new JComboBox<>(taskDescriptions);
        taskComboBox.setBackground(Color.WHITE);
        taskComboBox.setPreferredSize(new Dimension(300, 30));
        
        Object[] message = {"Select a task to delete:", taskComboBox};
        
        int option = JOptionPane.showConfirmDialog(frame, message, "Delete a Task", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            int selectedIndex = taskComboBox.getSelectedIndex();
            taskList.remove(selectedIndex);
            updateTaskDisplay();
            saveTasksToFile();
        }
    }
    
    private void clearAllTasks() {
        if (taskList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "There are no tasks to clear.");
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(frame, 
            "Are you sure you want to clear all tasks?", 
            "Confirmation", JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            taskList.clear();
            updateTaskDisplay();
            saveTasksToFile();
        }
    }
    
    private void updateTaskDisplay() {
        taskPanel.removeAll();
        
        if (taskList.isEmpty()) {
            taskPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 250));
            taskPanel.add(emptyTaskLabel);
        } else {
            taskPanel.setLayout(new BoxLayout(taskPanel, BoxLayout.Y_AXIS));
            for (Task task : taskList) {
                JLabel taskLabel = createTaskLabel(task);
                taskPanel.add(taskLabel);
            }
        }
        
        taskCountLabel.setText(String.valueOf(taskList.size()));
        taskPanel.revalidate();
        taskPanel.repaint();
    }
    
    private JLabel createTaskLabel(Task task) {
        JLabel label = new JLabel(task.getDisplayText());
        
        try {
            ImageIcon icon = task.isCompleted() 
                ? new ImageIcon(IMAGES_PATH + "doneimg.png")
                : new ImageIcon(IMAGES_PATH + "notdoneimg.png");
            label.setIcon(icon);
        } catch (Exception e) {
            // Fallback to emojis if images don't load
            label.setText((task.isCompleted() ? "✅ " : "⭕ ") + task.getDisplayText());
        }
        
        label.setHorizontalTextPosition(JLabel.LEFT);
        label.setVerticalTextPosition(JLabel.BOTTOM);
        label.setFont(new Font("Century Gothic", Font.PLAIN, 25));
        label.setForeground(Color.WHITE);
        label.setIconTextGap(20);
        
        return label;
    }
    
    private void loadTasksFromFile() {
        File file = new File(DATABASE_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Task task = Task.fromString(line);
                if (task != null) {
                    taskList.add(task);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading tasks: " + e.getMessage());
        }
    }
    
    private void saveTasksToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATABASE_FILE))) {
            for (Task task : taskList) {
                writer.write(task.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving tasks: " + e.getMessage());
        }
    }
}

// Custom rounded button
class RoundedButton extends JButton {
    private Color backgroundColor = Color.WHITE;
    private int cornerRadius = 10;

    public RoundedButton(String text) {
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        super.paintComponent(g2);
        g2.dispose();
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
}

// Custom rounded panel
class RoundedPanel extends JPanel {
    private int cornerRadius;

    public RoundedPanel(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(getBackground());
        g2d.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        g2d.dispose();
    }
}

// Task class
class Task {
    private String description;
    private String subject;
    private boolean completed;
    
    public Task(String description, String subject, boolean completed) {
        this.description = description;
        this.subject = subject;
        this.completed = completed;
    }
    
    public String getDisplayText() {
        return description + " - " + subject;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
    
    @Override
    public String toString() {
        return description + "|" + subject + "|" + completed;
    }
    
    public static Task fromString(String str) {
        try {
            String[] parts = str.split("\\|");
            if (parts.length == 3) {
                return new Task(parts[0], parts[1], Boolean.parseBoolean(parts[2]));
            }
        } catch (Exception e) {
            System.err.println("Error parsing task: " + str);
        }
        return null;
    }
}