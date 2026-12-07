import java.util.*;
import java.io.*;
import java.nio.file.*;

class Question {
    String question;
    String[] options;
    int answer;

    Question(String question, String[] options, int answer) {
        this.question = question;
        this.options = options;
        this.answer = answer;
    }
}

public class QuizGame {

    static ArrayList<Question> questions = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    // These files are read from the folder where the program is run.
    static final String QUESTION_FILE = "questions.txt";
    static final String SCORE_FILE = "highscore.txt";

    // Load questions from questions.txt
    static boolean loadQuestions() {
        Path path = Paths.get(QUESTION_FILE);

        try {
            if (!Files.exists(path)) {
                System.out.println("Questions file not found!");
                System.out.println("Expected location: " + path.toAbsolutePath());
                return false;
            }

            List<String> lines = Files.readAllLines(path);

            for (String line : lines) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != 6) {
                    System.out.println("Skipping invalid question: " + line);
                    continue;
                }

                String question = data[0].trim();
                String[] options = {
                    data[1].trim(),
                    data[2].trim(),
                    data[3].trim(),
                    data[4].trim()
                };

                int answer = Integer.parseInt(data[5].trim());

                if (question.isEmpty() || answer < 1 || answer > 4) {
                    System.out.println("Skipping invalid question: " + line);
                    continue;
                }

                questions.add(new Question(question, options, answer));
            }

            return !questions.isEmpty();

        } catch (IOException e) {
            System.out.println("Error reading questions file: " + e.getMessage());
            return false;
        } catch (NumberFormatException e) {
            System.out.println("An answer number in questions.txt is invalid.");
            return false;
        }
    }

    // Load the saved high score. Return 0 if the file does not exist yet.
    static int loadHighScore() {
        Path path = Paths.get(SCORE_FILE);

        try {
            if (!Files.exists(path)) {
                return 0;
            }

            String savedScore = Files.readString(path).trim();

            if (savedScore.isEmpty()) {
                return 0;
            }

            return Integer.parseInt(savedScore);

        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read highscore.txt. Starting with 0.");
            return 0;
        }
    }

    // Save a new high score to highscore.txt
    static void saveHighScore(int score) {
        try {
            Files.writeString(Paths.get(SCORE_FILE), String.valueOf(score));
        } catch (IOException e) {
            System.out.println("Unable to save high score: " + e.getMessage());
        }
    }

    // Ask one question at a time and calculate the score.
    static void startQuiz() {
        Collections.shuffle(questions);

        int score = 0;
        int questionNumber = 1;

        System.out.println("\n========== QUIZ STARTED ==========");

        for (Question q : questions) {
            System.out.println("\n----------------------------------");
            System.out.println("Question " + questionNumber + ": " + q.question);

            for (int i = 0; i < q.options.length; i++) {
                System.out.println((i + 1) + ". " + q.options[i]);
            }

            int choice = 0;

            while (choice < 1 || choice > 4) {
                System.out.print("Enter your answer (1-4): ");
                String input = sc.nextLine().trim();

                try {
                    choice = Integer.parseInt(input);

                    if (choice < 1 || choice > 4) {
                        System.out.println("Please enter a number between 1 and 4.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number.");
                }
            }

            if (choice == q.answer) {
                System.out.println("Correct Answer!");
                score++;
            } else {
                System.out.println("Wrong Answer!");
                System.out.println("Correct Answer: " + q.options[q.answer - 1]);
            }

            questionNumber++;
        }

        int totalQuestions = questions.size();
        double percentage = (score * 100.0) / totalQuestions;

        System.out.println("\n========== QUIZ RESULTS ==========");
        System.out.println("Total Questions: " + totalQuestions);
        System.out.println("Correct Answers: " + score);
        System.out.println("Wrong Answers: " + (totalQuestions - score));
        System.out.println("Your Score: " + score + "/" + totalQuestions);
        System.out.printf("Percentage: %.2f%%%n", percentage);

        if (percentage == 100) {
            System.out.println("Excellent! Perfect Score!");
        } else if (percentage >= 70) {
            System.out.println("Great Job! Keep it up!");
        } else if (percentage >= 40) {
            System.out.println("Good Attempt! Keep Practicing!");
        } else {
            System.out.println("Don't Give Up! Try Again!");
        }

        int highScore = loadHighScore();
        System.out.println("\nPrevious High Score: " + highScore + "/" + totalQuestions);

        if (score > highScore) {
            System.out.println("Congratulations! New High Score!");
            saveHighScore(score);
        } else {
            System.out.println("High Score Not Beaten!");
        }

        System.out.println("==================================");
    }

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("          JAVA QUIZ GAME");
        System.out.println("==================================");

        if (!loadQuestions()) {
            System.out.println("No valid questions found!");
            System.out.println("Make sure questions.txt is in the QuizGame folder.");
            return;
        }

        int highScore = loadHighScore();
        System.out.println("\nPrevious High Score: " + highScore + "/" + questions.size());
        System.out.println("\nWelcome to the Quiz Game!");
        System.out.println("Test your knowledge and enjoy!");

        startQuiz();
        sc.close();
    }
}
