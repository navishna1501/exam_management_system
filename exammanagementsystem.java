package ExamManagementSystem; 
import java.awt.*; 
import java.awt.event.*; 
import java.io.*; 
 
public class ExamManagementSystem extends Frame implements 
ActionListener { 
 
    // UI components 
    private CardLayout cardLayout; 
    private Panel loginPanel, studentPanel, staffPanel, resultPanel; 
    private TextField usernameField, passwordField, studentNameField; 
    private Label loginMessageLabel, resultLabel; 
    private Button loginButton, nextButton, staffButton, logoutButton; 
    private CheckboxGroup optionsGroup; 
    private Checkbox[] options; 
    private int score = 0; 
    private int currentQuestionIndex = 0; 
    private TextArea resultsArea;  // For staff to view results 
    private String[] questions = { 
        "What is the capital of France?", 
        "What is the largest ocean on Earth?", 
        "What is the powerhouse of the cell?" 
    }; 
    private String[][] optionsText = { 
        {"Berlin", "Madrid", "Paris", "Rome"}, 
        {"Atlantic Ocean", "Indian Ocean", "Arctic Ocean", "Pacific 
Ocean"}, 
        {"Nucleus", "Mitochondria", "Ribosome", "Endoplasmic 
Reticulum"} 
    }; 
    private String[] correctAnswers = {"Paris", "Pacific Ocean", 
"Mitochondria"}; 
 
    // Default credentials 
 
19  
    private final String studentUsername = "student1"; 
    private final String studentPassword = "password"; 
    private final String staffUsername = "staff1"; 
    private final String staffPassword = "password"; 
 
    public ExamManagementSystem() { 
        // Set up the frame 
        setTitle("Exam Management System"); 
        setSize(600, 400); 
        setLayout(cardLayout = new CardLayout()); 
 
        // Create login panel 
        loginPanel = new Panel(); 
        loginPanel.setLayout(new GridLayout(4, 2)); 
        usernameField = new TextField(); 
        passwordField = new TextField(); 
        passwordField.setEchoChar('*'); 
        loginButton = new Button("Login"); 
        loginButton.addActionListener(this); 
        loginMessageLabel = new Label(""); 
        studentNameField = new TextField(); 
        loginPanel.add(new Label("Student Name:")); 
        loginPanel.add(studentNameField); 
        loginPanel.add(new Label("Username:")); 
        loginPanel.add(usernameField); 
        loginPanel.add(new Label("Password:")); 
        loginPanel.add(passwordField); 
        loginPanel.add(loginButton); 
        loginPanel.add(loginMessageLabel); 
 
        // Create student exam panel 
        studentPanel = new Panel(); 
        studentPanel.setLayout(new BorderLayout()); 
        resultLabel = new Label("Answer the questions"); 
        studentPanel.add(resultLabel, BorderLayout.NORTH); 
 
        Panel optionsPanel = new Panel(); 
 
20  
        optionsPanel.setLayout(new GridLayout(4, 1)); 
        optionsGroup = new CheckboxGroup(); 
        options = new Checkbox[4]; 
        for (int i = 0; i < 4; i++) { 
            options[i] = new Checkbox(optionsText[0][i], optionsGroup, 
false); 
            optionsPanel.add(options[i]); 
        } 
        studentPanel.add(optionsPanel, BorderLayout.CENTER); 
 
        nextButton = new Button("Next"); 
        nextButton.addActionListener(this); 
        studentPanel.add(nextButton, BorderLayout.SOUTH); 
 
        // Create staff panel 
        staffPanel = new Panel(); 
        staffPanel.setLayout(new BorderLayout()); 
        staffButton = new Button("View Results"); 
        staffButton.addActionListener(this); 
        staffPanel.add(staffButton, BorderLayout.NORTH); 
        logoutButton = new Button("Logout"); 
        logoutButton.addActionListener(this); 
        staffPanel.add(logoutButton, BorderLayout.SOUTH); 
 
        // TextArea to display student scores for staff 
        resultsArea = new TextArea(); 
        resultsArea.setEditable(false); 
        staffPanel.add(resultsArea, BorderLayout.CENTER); 
 
        // Add all panels to CardLayout 
        add("Login", loginPanel); 
        add("Student Exam", studentPanel); 
        add("Staff", staffPanel); 
 
        // Show login page by default 
        cardLayout.show(this, "Login"); 
 
 
21  
        // Close window event 
        addWindowListener(new WindowAdapter() { 
            public void windowClosing(WindowEvent we) { 
                System.exit(0); 
            } 
        }); 
 
        setVisible(true); 
    } 
 
    @Override 
    public void actionPerformed(ActionEvent e) { 
        if (e.getSource() == loginButton) { 
            String username = usernameField.getText().trim();  // Trim input 
            String password = passwordField.getText().trim();  // Trim input 
            String studentName = studentNameField.getText().trim();  // Trim 
input 
 
            // Validate login credentials 
            if (username.equals(studentUsername) && 
password.equals(studentPassword)) { // Student login 
                cardLayout.show(this, "Student Exam"); 
            } else if (username.equals(staffUsername) && 
password.equals(staffPassword)) { // Staff login 
                cardLayout.show(this, "Staff"); 
            } else { 
                loginMessageLabel.setText("Invalid credentials."); 
            } 
        } else if (e.getSource() == nextButton) { 
            // Check if the student answered correctly 
            String selectedOption = optionsGroup.getSelectedCheckbox() != 
null ?  
                optionsGroup.getSelectedCheckbox().getLabel() : null; 
            if (selectedOption != null) { 
                if 
(selectedOption.equals(correctAnswers[currentQuestionIndex])) { 
                    score++; 
 
22  
                } 
            } 
            // Load next question 
            currentQuestionIndex++; 
            if (currentQuestionIndex < questions.length) { 
                loadQuestion(currentQuestionIndex); 
            } else { 
                saveStudentScore(score); 
                cardLayout.show(this, "Login");  // Optionally, return to login 
after exam 
            } 
        } else if (e.getSource() == staffButton) { 
            viewAllStudentScores(); 
        } else if (e.getSource() == logoutButton) { 
            cardLayout.show(this, "Login"); 
        } 
    } 
 
    private void loadQuestion(int index) { 
        resultLabel.setText(questions[index]); 
        for (int i = 0; i < 4; i++) { 
            options[i].setLabel(optionsText[index][i]); 
            options[i].setState(false); 
        } 
    } 
 
    private void saveStudentScore(int score) { 
        String username = usernameField.getText().trim(); 
        String name = studentNameField.getText().trim(); // Get the student's 
name entered during login 
        try (BufferedWriter bw = new BufferedWriter(new 
FileWriter("student_scores.txt", true))) { 
            bw.write(username + ":" + name + ":" + score + "\n"); 
        } catch (IOException e) { 
            e.printStackTrace(); 
        } 
    } 
 
23  
 
    private void viewAllStudentScores() { 
        try (BufferedReader br = new BufferedReader(new 
FileReader("student_scores.txt"))) { 
            String line; 
            resultsArea.setText("");  // Clear previous results 
            resultsArea.append("Student Scores:\n"); 
            while ((line = br.readLine()) != null) { 
                resultsArea.append(line + "\n");  // Display each student's result 
            } 
        } catch (IOException e) { 
            e.printStackTrace(); 
        } 
    } 
 
    public static void main(String[] args) { 
        new ExamManagementSystem(); 
    } 
} 