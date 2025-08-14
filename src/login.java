import java.sql.*;
import java.util.Scanner;

public class login {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/FoodOrderingSystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Scanner scanner = new Scanner(System.in);
    private Connection connection;
    private Admin admin;
    private User user;

    public static void main(String[] args) {
        login system = new login();
        system.start();
    }

    public login() {
        connectToDatabase();
        admin = new Admin();
        user = new User();
    }

    public void start() {
        int choice;
        System.out.println();
        System.out.println("               ---||  WELCOME TO THE ONLINE FOOD ORDERING SYSTEM  ||---   ");
        System.out.println();
        do {
            System.out.print("[ 1. Admin Login ]");
            System.out.print(" [ 2. User Options ]");
            System.out.println(" [ 3. Exit ] ");
            System.out.println("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    if (adminLogin()) {
                        admin.showAdminMenu();
                    } else {
                        System.out.println("Invalid credentials for admin!");
                    }
                    break;
                case 2:
                    userOptions();
                    break;
                case 3:
                    System.out.println("Exiting the system...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 3);

        closeDatabaseConnection();
    }

    private void connectToDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to the database successfully!(LOGIN)");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to the database.");
        }
    }

    private void closeDatabaseConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean adminLogin() {
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine();
        System.out.print("Enter admin password: ");
        String password = scanner.nextLine();

        return username.equals("admin") && password.equals("admin123");
    }

    private boolean userLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try {
            String sql = "SELECT * FROM UserLogin WHERE username = ? AND password = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                statement.setString(2, password);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean isUsernameExists(String username) {
        try {
            String sql = "SELECT * FROM UserLogin WHERE username = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, username);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void userSignUp() {
        System.out.print("Enter new username: ");
        String username = scanner.nextLine();
        System.out.print("Enter new password: ");
        String password = scanner.nextLine();

        if (isUsernameExists(username)) {
            System.out.println("Username already exists. Please choose a different username.");
        } else {
            try {
                String sql = "INSERT INTO UserLogin (username, password) VALUES (?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, username);
                    statement.setString(2, password);
                    statement.executeUpdate();
                    System.out.println("---> User signed up successfully!");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void userOptions() {
        int choice;
        do {
            System.out.println("------ User Options -------");
            System.out.println("| 1. Login                |");
            System.out.println("| 2. Sign Up              |");
            System.out.println("| 3. Skip Login           |");
            System.out.println("| 4. Back to Main Menu    |");
            System.out.println("---------------------------");
            System.out.println("| Enter your choice:      |");
            choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    if (userLogin()) {
                        user.showUserMenu();
                    } else {
                        System.out.println("Invalid credentials for user!");
                    }
                    break;
                case 2:
                    userSignUp();
                    break;
                case 3:
                    user.showUserMenu();
                    break;
                case 4:
                    System.out.println("Returning to Main Menu...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 4);
    }
}
