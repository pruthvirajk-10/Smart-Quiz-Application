
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SmartQuizApplication extends JFrame {

    private JTextField nameField;
    private JTextField rollField;

    private JLabel questionLabel;
    private JLabel timerLabel;
    private JLabel countLabel;

    private JRadioButton[] options;
    private ButtonGroup optionGroup;

    private JButton previousButton;
    private JButton nextButton;
    private JButton submitButton;

    private int currentQuestion = 0;
    private int timeLeft = 300;

    private int[] selectedAnswers;

    private Timer timer;

    private Student student;
    private Quiz quiz;

    public SmartQuizApplication() {

        setTitle("Smart Quiz Application");
        setSize(760, 560);
        setMinimumSize(new Dimension(760, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        quiz = new Quiz();

        showWelcomeScreen();
    }

    // ---------------- WELCOME SCREEN ----------------

    private void showWelcomeScreen() {

        if (timer != null) {
            timer.stop();
        }

        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(
                "SMART QUIZ APPLICATION",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setBorder(BorderFactory.createEmptyBorder(30, 10, 20, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 10));

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(40, 150, 40, 150)
        );

        nameField = new JTextField();
        rollField = new JTextField();

        JButton startButton = new JButton("Start Quiz");
        startButton.setFont(new Font("Arial", Font.BOLD, 16));

        formPanel.add(new JLabel("Enter Student Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Enter Roll Number:"));
        formPanel.add(rollField);
        formPanel.add(startButton);

        startButton.addActionListener(e -> startQuiz());

        JLabel instruction = new JLabel(
                "10 Questions | 5 Minutes | Java and OOP",
                SwingConstants.CENTER
        );

        instruction.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 20, 10)
        );

        add(heading, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(instruction, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    // ---------------- START QUIZ ----------------

    private void startQuiz() {

        String name = nameField.getText().trim();
        String roll = rollField.getText().trim();

        if (name.isEmpty() || roll.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter student name and roll number."
            );
            return;
        }

        student = new Student(name, roll);

        currentQuestion = 0;
        timeLeft = 300;

        selectedAnswers = new int[quiz.getQuestionCount()];

        for (int i = 0; i < selectedAnswers.length; i++) {
            selectedAnswers[i] = -1;
        }

        showQuizScreen();
        startTimer();
    }

    // ---------------- QUIZ SCREEN ----------------

    private void showQuizScreen() {

        getContentPane().removeAll();

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // TOP PANEL

        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel("JAVA OOP QUIZ");

        heading.setFont(new Font("Arial", Font.BOLD, 24));

        timerLabel = new JLabel("Time: 05:00");

        timerLabel.setFont(new Font("Arial", Font.BOLD, 20));

        topPanel.add(heading, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);

        // CENTER PANEL

        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));

        centerPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 10, 20, 10)
        );

        questionLabel = new JLabel();

        questionLabel.setFont(new Font("Arial", Font.BOLD, 19));

        centerPanel.add(questionLabel, BorderLayout.NORTH);

        JPanel optionPanel = new JPanel(new GridLayout(4, 1, 10, 15));

        options = new JRadioButton[4];

        optionGroup = new ButtonGroup();

        for (int i = 0; i < 4; i++) {

            options[i] = new JRadioButton();

            options[i].setFont(new Font("Arial", Font.PLAIN, 17));

            optionGroup.add(options[i]);

            optionPanel.add(options[i]);

            final int answerNumber = i;

            options[i].addActionListener(e -> {

                selectedAnswers[currentQuestion] = answerNumber;

                updateCount();

            });
        }

        centerPanel.add(optionPanel, BorderLayout.CENTER);

        // BOTTOM PANEL

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 12));

        countLabel = new JLabel("", SwingConstants.CENTER);

        countLabel.setFont(new Font("Arial", Font.BOLD, 15));

        // BUTTON PANEL - FIXED THREE BUTTON LAYOUT

        JPanel buttonPanel = new JPanel(
                new GridLayout(1, 3, 15, 0)
        );

        previousButton = new JButton("Previous");

        nextButton = new JButton("Next");

        submitButton = new JButton("Submit Quiz");

        previousButton.setFont(new Font("Arial", Font.BOLD, 15));
        nextButton.setFont(new Font("Arial", Font.BOLD, 15));
        submitButton.setFont(new Font("Arial", Font.BOLD, 15));

        previousButton.setPreferredSize(new Dimension(150, 45));
        nextButton.setPreferredSize(new Dimension(150, 45));
        submitButton.setPreferredSize(new Dimension(150, 45));

        buttonPanel.add(previousButton);
        buttonPanel.add(nextButton);
        buttonPanel.add(submitButton);

        bottomPanel.add(countLabel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS

        previousButton.addActionListener(e -> {

            if (currentQuestion > 0) {

                currentQuestion--;

                displayQuestion();
            }
        });

        nextButton.addActionListener(e -> {

            if (currentQuestion < quiz.getQuestionCount() - 1) {

                currentQuestion++;

                displayQuestion();
            }
        });

        submitButton.addActionListener(e -> submitQuiz(false));

        // ADD ALL PANELS

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        displayQuestion();

        revalidate();
        repaint();
    }

    // ---------------- DISPLAY QUESTION ----------------

    private void displayQuestion() {

        Question q = quiz.getQuestion(currentQuestion);

        questionLabel.setText(
                "<html>Q" + (currentQuestion + 1)
                        + ". " + q.getQuestion() + "</html>"
        );

        optionGroup.clearSelection();

        for (int i = 0; i < 4; i++) {

            options[i].setText(q.getOption(i));

            options[i].setSelected(
                    selectedAnswers[currentQuestion] == i
            );
        }

        previousButton.setEnabled(currentQuestion > 0);

        nextButton.setEnabled(
                currentQuestion < quiz.getQuestionCount() - 1
        );

        // Submit button remains visible on every question
        submitButton.setEnabled(true);

        updateCount();
    }

    // ---------------- UPDATE QUESTION COUNT ----------------

    private void updateCount() {

        int answered = 0;

        for (int answer : selectedAnswers) {

            if (answer != -1) {
                answered++;
            }
        }

        countLabel.setText(
                "Question " + (currentQuestion + 1)
                        + " of " + quiz.getQuestionCount()
                        + "     |     Answered: " + answered
        );
    }

    // ---------------- TIMER ----------------

    private void startTimer() {

        timer = new Timer(1000, e -> {

            timeLeft--;

            int minutes = timeLeft / 60;
            int seconds = timeLeft % 60;

            timerLabel.setText(
                    String.format("Time: %02d:%02d", minutes, seconds)
            );

            if (timeLeft <= 0) {

                timer.stop();

                JOptionPane.showMessageDialog(
                        this,
                        "Time is over! Your quiz will be submitted."
                );

                submitQuiz(true);
            }
        });

        timer.start();
    }

    // ---------------- SUBMIT QUIZ ----------------

    private void submitQuiz(boolean automatic) {

        if (!automatic) {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to submit the quiz?",
                    "Confirm Submission",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        if (timer != null) {
            timer.stop();
        }

        int score = quiz.calculateScore(selectedAnswers);

        int unanswered = 0;

        for (int answer : selectedAnswers) {

            if (answer == -1) {
                unanswered++;
            }
        }

        QuizResult result = new QuizResult(
                student,
                score,
                quiz.getQuestionCount(),
                unanswered
        );

        saveResult(result);

        showResultScreen(result);
    }

    // ---------------- SAVE RESULT ----------------

    private void saveResult(QuizResult result) {

        try {

            File folder = new File("results");

            folder.mkdirs();

            FileWriter writer = new FileWriter(
                    "results/quiz_results.txt",
                    true
            );

            writer.write(
                    "Date: " + LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "dd-MM-yyyy HH:mm:ss"
                            )
                    ) + "\n"
            );

            writer.write(
                    "Name: " + result.getStudent().getName() + "\n"
            );

            writer.write(
                    "Roll Number: "
                            + result.getStudent().getRollNumber() + "\n"
            );

            writer.write(
                    "Score: " + result.getScore()
                            + "/" + result.getTotal() + "\n"
            );

            writer.write(
                    "Percentage: " + result.getPercentage() + "%\n"
            );

            writer.write(
                    "Unanswered: " + result.getUnanswered() + "\n"
            );

            writer.write("--------------------------------\n");

            writer.close();

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save result: " + ex.getMessage()
            );
        }
    }

    // ---------------- RESULT SCREEN ----------------

    private void showResultScreen(QuizResult result) {

        getContentPane().removeAll();

        JPanel resultPanel = new JPanel(
                new GridLayout(7, 1, 10, 10)
        );

        resultPanel.setBorder(
                BorderFactory.createEmptyBorder(35, 100, 35, 100)
        );

        JLabel heading = new JLabel(
                "QUIZ RESULT",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel name = new JLabel(
                "Student Name: " + result.getStudent().getName(),
                SwingConstants.CENTER
        );

        JLabel roll = new JLabel(
                "Roll Number: " + result.getStudent().getRollNumber(),
                SwingConstants.CENTER
        );

        JLabel score = new JLabel(
                "Score: " + result.getScore() + "/" + result.getTotal(),
                SwingConstants.CENTER
        );

        JLabel percentage = new JLabel(
                "Percentage: " + result.getPercentage() + "%",
                SwingConstants.CENTER
        );

        JLabel status = new JLabel(
                result.getScore() >= 4 ? "Result: PASS" : "Result: FAIL",
                SwingConstants.CENTER
        );

        status.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel unanswered = new JLabel(
                "Unanswered Questions: " + result.getUnanswered(),
                SwingConstants.CENTER
        );

        JButton homeButton = new JButton("Return to Home");

        homeButton.addActionListener(e -> showWelcomeScreen());

        resultPanel.add(heading);
        resultPanel.add(name);
        resultPanel.add(roll);
        resultPanel.add(score);
        resultPanel.add(percentage);
        resultPanel.add(unanswered);
        resultPanel.add(status);

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.add(resultPanel, BorderLayout.CENTER);
        wrapper.add(homeButton, BorderLayout.SOUTH);

        add(wrapper);

        revalidate();
        repaint();
    }

    // ---------------- MAIN METHOD ----------------

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            SmartQuizApplication app = new SmartQuizApplication();

            app.setVisible(true);
        });
    }
}

// ---------------- STUDENT CLASS ----------------

class Student {

    private String name;
    private String rollNumber;

    public Student(String name, String rollNumber) {

        this.name = name;
        this.rollNumber = rollNumber;
    }

    public String getName() {
        return name;
    }

    public String getRollNumber() {
        return rollNumber;
    }
}

// ---------------- QUESTION CLASS ----------------

class Question {

    private String question;
    private String[] options;
    private int correctAnswer;

    public Question(
            String question,
            String[] options,
            int correctAnswer
    ) {

        this.question = question;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getQuestion() {
        return question;
    }

    public String getOption(int index) {
        return options[index];
    }

    public boolean isCorrect(int answer) {
        return answer == correctAnswer;
    }
}

// ---------------- QUIZ CLASS ----------------

class Quiz {

    private Question[] questions;

    public Quiz() {

        questions = new Question[] {

            new Question(
                    "Which keyword is used to create a class?",
                    new String[]{"class", "object", "new", "static"},
                    0
            ),

            new Question(
                    "Which concept hides data from direct access?",
                    new String[]{"Inheritance", "Encapsulation", "Polymorphism", "Loop"},
                    1
            ),

            new Question(
                    "Which keyword creates an object?",
                    new String[]{"class", "void", "new", "this"},
                    2
            ),

            new Question(
                    "Which keyword is used for inheritance?",
                    new String[]{"extends", "implements", "import", "package"},
                    0
            ),

            new Question(
                    "Which method is the entry point of Java?",
                    new String[]{"start()", "run()", "main()", "print()"},
                    2
            ),

            new Question(
                    "Which feature allows many forms?",
                    new String[]{"Abstraction", "Polymorphism", "Encapsulation", "Compilation"},
                    1
            ),

            new Question(
                    "Which access modifier is most restrictive?",
                    new String[]{"public", "protected", "private", "default"},
                    2
            ),

            new Question(
                    "Which keyword refers to the current object?",
                    new String[]{"super", "this", "static", "final"},
                    1
            ),

            new Question(
                    "Which keyword is used to implement an interface?",
                    new String[]{"extends", "implements", "interface", "import"},
                    1
            ),

            new Question(
                    "Which block handles exceptions?",
                    new String[]{"if-else", "for", "try-catch", "switch"},
                    2
            )
        };
    }

    public int getQuestionCount() {
        return questions.length;
    }

    public Question getQuestion(int index) {
        return questions[index];
    }

    public int calculateScore(int[] answers) {

        int score = 0;

        for (int i = 0; i < questions.length; i++) {

            if (questions[i].isCorrect(answers[i])) {
                score++;
            }
        }

        return score;
    }
}

// ---------------- QUIZ RESULT CLASS ----------------

class QuizResult {

    private Student student;
    private int score;
    private int total;
    private int unanswered;

    public QuizResult(
            Student student,
            int score,
            int total,
            int unanswered
    ) {

        this.student = student;
        this.score = score;
        this.total = total;
        this.unanswered = unanswered;
    }

    public Student getStudent() {
        return student;
    }

    public int getScore() {
        return score;
    }

    public int getTotal() {
        return total;
    }

    public int getUnanswered() {
        return unanswered;
    }

    public double getPercentage() {
        return (score * 100.0) / total;
    }
}
