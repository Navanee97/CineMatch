
import java.sql.*;
import java.util.*;

// ABSTRACTION
abstract class User {
    protected int userId;
    protected String username;

    User(int userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    abstract void displayMenu();
}

// INHERITANCE
class Customer extends User {

    Customer(int id, String name) {
        super(id, name);
    }

    @Override
    void displayMenu() {
        System.out.println("\n===== CINEMATCH MENU =====");
        System.out.println("1. View Movies");
        System.out.println("2. Search Movie");
        System.out.println("3. Set Favourite Genre");
        System.out.println("4. Get Recommendations");
        System.out.println("5. Rate Movie");
        System.out.println("6. Logout");
    }
}

// POLYMORPHISM
class Recommendation {

    void recommend(String genre) {
        System.out.println("Recommended Movies:");
        System.out.println("No recommendations available.");
    }
}

class GenreRecommendation extends Recommendation {

    @Override
    void recommend(String genre) {

        String sql =
            "SELECT * FROM movies WHERE genre=? ORDER BY rating DESC";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, genre);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== YOUR RECOMMENDATIONS =====");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getInt("id") + ". " +
                    rs.getString("title") +
                    " | " + rs.getString("language") +
                    " | Rating: " + rs.getDouble("rating")
                );
            }

            if (!found) {
                System.out.println("No movies found for this genre.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}

// JDBC CONNECTIVITY
class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/cinematch_db";

    private static final String USER = "root";
    private static final String PASSWORD = "YOUR_PASSWORD";

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }
}

// MAIN APPLICATION
public class CineMatch {

    static Scanner sc = new Scanner(System.in);

    static void viewMovies() {

        String sql = "SELECT * FROM movies";

        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\n===== AVAILABLE MOVIES =====");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + ". " +
                    rs.getString("title") +
                    " | Genre: " + rs.getString("genre") +
                    " | Language: " + rs.getString("language") +
                    " | Rating: " + rs.getDouble("rating")
                );
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void searchMovie() {

        System.out.print("Enter movie name: ");
        String name = sc.nextLine();

        String sql = "SELECT * FROM movies WHERE title LIKE ?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                    rs.getString("title") +
                    " | " + rs.getString("genre") +
                    " | Rating: " + rs.getDouble("rating")
                );
            }

            if (!found) {
                System.out.println("Movie not found.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    static void setPreference(int userId) {

        System.out.println(
            "Available genres: Action, Romance, Thriller, Sci-Fi, Drama, Horror"
        );

        System.out.print("Enter your favourite genre: ");
        String genre = sc.nextLine();

        String sql = """
            INSERT INTO preferences(user_id, genre)
            VALUES(?, ?)
            ON DUPLICATE KEY UPDATE genre=VALUES(genre)
            """;

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, genre);

            ps.executeUpdate();

            System.out.println("Preference saved successfully!");

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    static void rateMovie(int userId) {

        viewMovies();

        try {
            System.out.print("Enter movie ID: ");
            int movieId = Integer.parseInt(sc.nextLine());

            System.out.print("Enter rating (1-5): ");
            int rating = Integer.parseInt(sc.nextLine());

            if (rating < 1 || rating > 5) {
                System.out.println("Rating must be between 1 and 5.");
                return;
            }

            String sql = """
                INSERT INTO ratings(user_id, movie_id, rating)
                VALUES(?, ?, ?)
                ON DUPLICATE KEY UPDATE rating=VALUES(rating)
                """;

            try (Connection con = DBConnection.connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setInt(2, movieId);
                ps.setInt(3, rating);

                ps.executeUpdate();

                System.out.println("Thank you for rating the movie!");

            }

        } catch (NumberFormatException e) {
            System.out.println("Enter valid numbers.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    static void customerMenu(int userId, String username) {

        Customer customer = new Customer(userId, username);
        Recommendation recommendation = new GenreRecommendation();

        while (true) {

            customer.displayMenu();

            System.out.print("Enter choice: ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice.");
                continue;
            }

            switch (choice) {

                case 1:
                    viewMovies();
                    break;

                case 2:
                    searchMovie();
                    break;

                case 3:
                    setPreference(userId);
                    break;

                case 4:
                    String genre = getPreference(userId);

                    if (genre != null) {
                        recommendation.recommend(genre);
                    } else {
                        System.out.println("Set your favourite genre first.");
                    }
                    break;

                case 5:
                    rateMovie(userId);
                    break;

                case 6:
                    System.out.println("Logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    static String getPreference(int userId) {

        String sql = "SELECT genre FROM preferences WHERE user_id=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("genre");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    static void register() {

        System.out.print("Enter username: ");
        String username = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Fields cannot be empty.");
            return;
        }

        String sql =
            "INSERT INTO users(username,password) VALUES(?,?)";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("Registration successful!");
                    customerMenu(rs.getInt(1), username);
                }
            }

        } catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    static void login() {

        System.out.print("Username: ");
        String username = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        String sql =
            "SELECT * FROM users WHERE username=? AND password=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Welcome " + username + "!");
                customerMenu(rs.getInt("id"), username);
            } else {
                System.out.println("Invalid username or password.");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       WELCOME TO CINEMATCH");
            System.out.println("  YOUR PERSONAL MOVIE DISCOVERY");
            System.out.println("================================");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    register();
                    break;

                case "2":
                    login();
                    break;

                case "3":
                    System.out.println("Thank you for using CineMatch!");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
