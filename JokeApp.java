import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import javax.swing.*;

public class JokeApp {
    private static final String JOKE_API_URL = "https://official-joke-api.appspot.com/random_joke";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static JLabel setupLabel;
    private static JLabel punchlineLabel;
    private static JFrame frame;

    public static void main(String[] args) {
        // Create the main window
        frame = new JFrame("Random Joke Generator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);
        frame.setLayout(new BorderLayout(10, 10));

        // Create components
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        setupLabel = new JLabel("Click the button to get a joke!");
        setupLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        punchlineLabel = new JLabel(" ");
        punchlineLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton newJokeButton = new JButton("Get New Joke");
        newJokeButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add components to panel
        mainPanel.add(setupLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(punchlineLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainPanel.add(newJokeButton);

        // Add panel to frame
        frame.add(mainPanel, BorderLayout.CENTER);

        // Add button action
        newJokeButton.addActionListener(e -> fetchAndDisplayJoke());

        // Center the frame on screen
        frame.setLocationRelativeTo(null);
        
        // Show the window
        frame.setVisible(true);
        
        // Get first joke
        fetchAndDisplayJoke();
    }

    private static void fetchAndDisplayJoke() {
        try {
            String joke = getRandomJoke();
            String setup = joke.split("\"setup\":\"")[1].split("\"")[0];
            String punchline = joke.split("\"punchline\":\"")[1].split("\"")[0];
            
            setupLabel.setText("Q: " + setup);
            
            // Show punchline after a short delay
            Timer timer = new Timer(2000, e -> {
                punchlineLabel.setText("A: " + punchline);
            });
            timer.setRepeats(false);
            timer.start();
            
            // Clear punchline immediately
            punchlineLabel.setText("...");
            
        } catch (Exception e) {
            setupLabel.setText("Error fetching joke!");
            punchlineLabel.setText(e.getMessage());
        }
    }

    private static String getRandomJoke() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(JOKE_API_URL))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}