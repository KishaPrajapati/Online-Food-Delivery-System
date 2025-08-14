import java.sql.*;
import java.util.Scanner;

public class Admin {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/FoodOrderingSystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Scanner scanner = new Scanner(System.in);

    public void showAdminMenu() {
        int choice;
        do {
            System.out.println("----------- Admin Menu -------------");
            System.out.println("       1. Add Restaurant            ");
            System.out.println("       2. View Restaurants          ");
            System.out.println("       3. Remove Restaurant         ");
            System.out.println("       4. Manage Restaurant Menu    ");
            System.out.println("       5. Exit                      ");
            System.out.println("------------------------------------");
            System.out.println("       | Enter your choice: |");
            choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    addRestaurant();
                    break;
                case 2:
                    viewRestaurants();
                    break;
                case 3:
                    removeRestaurant();
                    break;
                case 4:
                    manageRestaurantMenu();
                    break;
                case 5:
                    System.out.println("Exiting Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 5);
    }

    private void addRestaurant() {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.print("Enter restaurant name: ");
            String name = scanner.nextLine();

            System.out.print("Enter restaurant address: ");
            String address = scanner.nextLine();

            String sql = "INSERT INTO Restaurant (name, address) VALUES (?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, name);
                statement.setString(2, address);
                statement.executeUpdate();
                System.out.println("---> Restaurant added successfully.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void viewRestaurants() {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT * FROM Restaurant";
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery(sql)) {

                if (!resultSet.isBeforeFirst()) {
                    System.out.println("No restaurants available.");
                    return;
                }

                System.out.println("List of Restaurants:");
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    System.out.println(" -> "+id + ". " + name);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void removeRestaurant() {
        viewRestaurants();
        System.out.print("Enter the ID of the restaurant to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (!isValidRestaurantId(id)) {
            System.out.println("Please enter a valid restaurant ID.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "DELETE FROM Restaurant WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted > 0) {
                    System.out.println("---> Restaurant removed successfully.");
                } else {
                    System.out.println("Restaurant not found.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void manageRestaurantMenu() {
        viewRestaurants();
        System.out.print("Enter the ID of the restaurant to manage: ");
        int restaurantId = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (!isValidRestaurantId(restaurantId)) {
            System.out.println("Please enter a valid restaurant ID.");
            return;
        }

        int choice;
        do {
            System.out.println("<<<--- Manage Menu for Restaurant ID: " + restaurantId + " --->>>");
            System.out.println("1. Add Food Item");
            System.out.println("2. View Menu");
            System.out.println("3. Remove Food Item");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    addFoodItem(restaurantId);
                    break;
                case 2:
                    viewMenu(restaurantId);
                    break;
                case 3:
                    removeFoodItem(restaurantId);
                    break;
                case 4:
                    System.out.println("Returning to Admin Menu...");
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 4);
    }

    private void addFoodItem(int restaurantId) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.print("Enter food item name: ");
            String name = scanner.nextLine();
            System.out.println();
            System.out.print("Is this item veg or non-veg? (veg/non-veg): ");
            String type = scanner.nextLine().toLowerCase();
            if (!type.equals("veg") && !type.equals("non-veg")) {
                System.out.println("Invalid type. Must be 'veg' or 'non-veg'.");
                return;
            }
            System.out.println();
            System.out.print("Enter food item price: ");
            double price = scanner.nextDouble();
            scanner.nextLine(); // Consume newline

            String sql = "INSERT INTO FoodItem (name, type, price, restaurant_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, name);
                statement.setString(2, type);
                statement.setDouble(3, price);
                statement.setInt(4, restaurantId);
                statement.executeUpdate();
                System.out.println("---> Food item added successfully.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void viewMenu(int restaurantId) {
        System.out.print("Do you want to see 'veg' or 'non-veg' menu? ");
        String type = scanner.nextLine().toLowerCase();

        if (!type.equals("veg") && !type.equals("non-veg")) {
            System.out.println("Invalid type. Must be 'veg' or 'non-veg'.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT * FROM FoodItem WHERE restaurant_id = ? AND type = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, restaurantId);
                statement.setString(2, type);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.isBeforeFirst()) {
                        System.out.println("No " + type + " food items available.");
                        return;
                    }

                    System.out.println("\n" + type.substring(0, 1).toUpperCase() + type.substring(1) + " Menu:");
                    while (resultSet.next()) {
                        int id = resultSet.getInt("id");
                        String name = resultSet.getString("name");
                        double price = resultSet.getDouble("price");
                        System.out.println(" --> "+id + ". " + name + " - $" + price);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void removeFoodItem(int restaurantId) {
        viewMenu(restaurantId);
        System.out.print("Enter the ID of the food item to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        if (!isValidFoodItemId(id, restaurantId)) {
            System.out.println("Please enter a valid food item ID.");
            return;
        }

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "DELETE FROM FoodItem WHERE id = ? AND restaurant_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                statement.setInt(2, restaurantId);
                int rowsDeleted = statement.executeUpdate();
                if (rowsDeleted > 0) {
                    System.out.println("---> Food item removed successfully.");
                } else {
                    System.out.println("Food item not found.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper method to validate restaurant ID
    private boolean isValidRestaurantId(int id) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT id FROM Restaurant WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next(); // Return true if ID exists
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to validate food item ID
    private boolean isValidFoodItemId(int id, int restaurantId) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT id FROM FoodItem WHERE id = ? AND restaurant_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                statement.setInt(2, restaurantId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next(); // Return true if ID exists
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

