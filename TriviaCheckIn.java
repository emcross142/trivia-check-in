
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

public class TriviaCheckIn {

    public static void main(String[] args) throws Exception {
        Scanner input = new Scanner(System.in);

        System.out.println("Welcome to Trivia!");

        int category = chooseCategory(input);
        String difficulty = chooseDifficulty(input);

        String response = requestTrivia(category, difficulty);
        ArrayList<String[]> questions = parseTrivia(response);

        if (questions.isEmpty()) {
            System.out.println("No questions available. Try again later.");
        } else {
            int score = playTrivia(input, questions);
            displayResults(score, questions.size());
        }

        input.close();
    }

    public static int chooseCategory(Scanner input) {
        System.out.println("\nChoose a category:");
        System.out.println("1. Sports");
        System.out.println("2. General Knowledge");
        System.out.println("3. Film");
        System.out.println("4. Music");
        System.out.println("5. Science");

        int[] categories = {21, 9, 11, 12, 17};

        int choice = getChoice(input, 5);
        return categories[choice - 1];
    }

    public static String chooseDifficulty(Scanner input) {
        System.out.println("\nChoose a difficulty:");
        System.out.println("1. Easy");
        System.out.println("2. Medium");
        System.out.println("3. Hard");

        String[] difficulties = {"easy", "medium", "hard"};

        int choice = getChoice(input, 3);
        return difficulties[choice - 1];
    }

    public static int getChoice(Scanner input, int max) {
        while (true) {
            System.out.print("Enter your choice: ");

            if (input.hasNextInt()) {
                int choice = input.nextInt();

                if (choice >= 1 && choice <= max) {
                    return choice;
                }
            } else {
                input.next();
            }

            System.out.println("Invalid choice. Try again.");
        }
    }

    public static String requestTrivia(int category, String difficulty)
            throws Exception {

        String url = "https://opentdb.com/api.php?amount=5"
                + "&category=" + category
                + "&difficulty=" + difficulty
                + "&type=multiple&encode=base64";

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return response.body();
        }

        System.out.println("Error: " + response.statusCode());
        return "";
    }

    public static ArrayList<String[]> parseTrivia(String json) {
        ArrayList<String[]> questions = new ArrayList<>();

        Pattern pattern = Pattern.compile(
                "\\{[^{}]*\"question\"[^{}]*\\}");

        Matcher matcher = pattern.matcher(json);

        while (matcher.find()) {
            String object = matcher.group();

            String question = getField(object, "question");
            String correct = getField(object, "correct_answer");

            Pattern answerPattern = Pattern.compile(
                    "\"incorrect_answers\"\\s*:\\s*\\[([^\\]]*)\\]");

            Matcher answerMatcher = answerPattern.matcher(object);

            if (answerMatcher.find()) {
                String[] incorrect = answerMatcher.group(1).split(",");

                if (incorrect.length == 3) {
                    String[] data = new String[5];

                    data[0] = decode(question);
                    data[1] = decode(correct);

                    for (int i = 0; i < 3; i++) {
                        data[i + 2] = decode(
                                incorrect[i].replace("\"", "").trim());
                    }

                    questions.add(data);
                }
            }
        }

        return questions;
    }

    public static String getField(String json, String field) {
        Pattern pattern = Pattern.compile(
                "\"" + field + "\"\\s*:\\s*\"([^\"]*)\"");

        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }

    public static String decode(String text) {
        text = text.replace("\\/", "/");

        return new String(
                Base64.getDecoder().decode(text),
                StandardCharsets.UTF_8);
    }

    public static int playTrivia(Scanner input,
            ArrayList<String[]> questions) {

        int score = 0;

        for (int i = 0; i < questions.size(); i++) {
            String[] question = questions.get(i);

            System.out.println("\nQuestion " + (i + 1)
                    + " of " + questions.size());

            System.out.println(question[0]);

            ArrayList<String> answers = new ArrayList<>();

            for (int j = 1; j < question.length; j++) {
                answers.add(question[j]);
            }

            Collections.shuffle(answers);

            for (int j = 0; j < answers.size(); j++) {
                System.out.println((j + 1) + ". " + answers.get(j));
            }

            int choice = getChoice(input, answers.size());

            if (answers.get(choice - 1).equals(question[1])) {
                System.out.println("Correct!");
                score++;
            } else {
                System.out.println("Incorrect!");
                System.out.println("Correct answer: " + question[1]);
            }
        }

        return score;
    }

    public static void displayResults(int score, int total) {
        double percentage = (double) score / total * 100;

        System.out.println("\nGame Over!");
        System.out.println("Final score: " + score + "/" + total);
        System.out.printf("Percentage: %.1f%%%n", percentage);

        if (percentage == 100) {
            System.out.println("Perfect score!");
        } else if (percentage >= 60) {
            System.out.println("Good job!");
        } else {
            System.out.println("Keep practicing!");
        }
    }
}
