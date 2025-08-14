import java.sql.*;
import java.util.*;

public class User {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/FoodOrderingSystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Scanner scanner = new Scanner(System.in);
    private Connection connection;
    private DoublyLinkedList<CartItem> cartItems = new DoublyLinkedList<>();
    private double totalAmount = 0.0;

    public User() {
        connectToDatabase();
    }

    private void connectToDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to the database successfully!");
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

    public void showUserMenu() {
        int choice;
        do {
            System.out.println("\n--- User Menu ---");
            System.out.println("1. Browse Restaurants");
            System.out.println("2. Add Items to Cart");
            System.out.println("3. Update Cart");
            System.out.println("4. View Cart");
            System.out.println("5. Checkout");
            System.out.println("6. Order book");
            System.out.println("7.Logout");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    browseRestaurants();
                    break;
                case 2:
                    addItemsToCart();
                    break;
                case 3:
                    updateCart();
                    break;
                case 4:
                    viewCart();
                    break;
                case 5:
                    checkout();
                    break;
                case 6:orderBook();
                break;
                case 7:
                    System.out.println("Logging out...");
                    closeDatabaseConnection();
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        } while (choice != 6);
    }

    private void browseRestaurants() {
        try {
            String sql = "SELECT * FROM Restaurant";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.isBeforeFirst()) {
                    System.out.println("No restaurants available.");
                    return;
                }

                System.out.println("\nList of Restaurants:");
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    System.out.println(id + ". " + name);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addItemsToCart() {
        int restaurantId = -1;
        boolean validRestaurant = false;
        int attempts = 0;
    
        while (!validRestaurant && attempts < 2) {
            System.out.print("Enter the ID of the restaurant to add items from: ");
            restaurantId = scanner.nextInt();
            scanner.nextLine();
    
            if (isRestaurantValid(restaurantId)) {
                validRestaurant = true;
            } else {
                System.out.println("Invalid restaurant ID. Please try again.");
                attempts++;
            }
        }
    
        if (!validRestaurant) {
            System.out.println("Invalid restaurant ID entered multiple times. Showing available restaurants.");
            showAvailableRestaurants();
            return; 
        }
    
        String menuType = "";
        boolean validMenuType = false;
    
        while (!validMenuType) {
            System.out.print("Do you want to see Veg or Non-Veg menu? (veg/non-veg): ");
            menuType = scanner.nextLine().toLowerCase();
    
            if (menuType.equals("veg") || menuType.equals("non-veg")) {
                validMenuType = true;
            } else {
                System.out.println("Category not found. Please enter 'veg' or 'non-veg'.");
            }
        }
    
        System.out.println("Menu for Restaurant ID: " + restaurantId);
        viewMenu(restaurantId, menuType);
    
        int foodItemId = -1;
        boolean validFoodItem = false;
        attempts = 0;
    
        while (!validFoodItem && attempts < 2) {
            System.out.print("Enter the ID of the food item to add to the cart: ");
            foodItemId = scanner.nextInt();
            scanner.nextLine();
    
            if (isFoodItemValid(restaurantId, foodItemId)) {
                validFoodItem = true;
            } else {
                System.out.println("Invalid food item ID. Please try again.");
                attempts++;
            }
        }
    
        if (!validFoodItem) {
            System.out.println("Invalid food item ID entered multiple times. Showing menu again.");
            viewMenu(restaurantId, menuType);
            return; 
        }
    
        System.out.print("Enter the quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();
        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }
    
        // Fetch item name and price
        String itemName = getItemName(foodItemId);
        double itemPrice = getItemPrice(restaurantId, foodItemId);
    
        if (itemName.isEmpty() || itemPrice <= 0) {
            System.out.println("Error retrieving item details.");
            return;
        }
    
        System.out.println("Adding item to cart: " + itemName + ", Quantity: " + quantity + ", Price: $" + itemPrice);
        cartItems.add(new CartItem(itemName, quantity, itemPrice));
        totalAmount += itemPrice * quantity;
        System.out.println("Cart total amount: $" + totalAmount);
    }
    
    
    
    private boolean isRestaurantValid(int restaurantId) {
        try {
            String sql = "SELECT * FROM Restaurant WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, restaurantId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private void showAvailableRestaurants() {
        try {
            String sql = "SELECT * FROM Restaurant";
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {
    
                if (!resultSet.isBeforeFirst()) {
                    System.out.println("No restaurants available.");
                    return;
                }
    
                System.out.println("\nList of Restaurants:");
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    System.out.println(id + ". " + name);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

    private void viewMenu(int restaurantId, String menuType) {
        try {
            String sql = "SELECT * FROM FoodItem WHERE restaurant_id = ? AND type = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, restaurantId);
                statement.setString(2, menuType.toLowerCase());
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.isBeforeFirst()) {
                        System.out.println("No food items available.");
                        return;
                    }

                    System.out.println("\nMenu:");
                    while (resultSet.next()) {
                        int id = resultSet.getInt("id");
                        String name = resultSet.getString("name");
                        double price = resultSet.getDouble("price");
                        System.out.println(id + ". " + name + " - $" + price);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean isFoodItemValid(int restaurantId, int foodItemId) {
        try {
            String sql = "SELECT * FROM FoodItem WHERE id = ? AND restaurant_id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, foodItemId);
                statement.setInt(2, restaurantId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private double getItemPrice(int restaurantId, int foodItemId) {
        double itemPrice = 0.0;
        try {
            String sql = "SELECT price FROM FoodItem WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, foodItemId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        itemPrice = resultSet.getDouble("price");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return itemPrice;
    }

    private String getItemName(int foodItemId) {
        String itemName = "";
        try {
            String sql = "SELECT name FROM FoodItem WHERE id = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, foodItemId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        itemName = resultSet.getString("name");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return itemName;
    }
    

    private void viewCart() {
        System.out.println("\n--- Your Cart ---");
        if (cartItems.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
    
        System.out.println("Items in your cart:");
        Iterator<CartItem> iterator = cartItems.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            System.out.println(item.getItemName() + " - Quantity: " + item.getQuantity() + ", Total Price: $" + item.getTotalPrice());
        }
        System.out.println("Total Amount: $" + totalAmount);
    }
    
    private String address;
    private String phone;
    private void checkout() {
        
        System.out.print("Enter your delivery address: ");
        address = scanner.nextLine();

        System.out.println("Enter your phone number:");
        while (true) {
            phone = scanner.nextLine();
            if (isValidPhoneNumber(phone)) {
                    break;
            } else {
                System.out.println("Please enter a valid phone number.");
            }
         }

        System.out.println("\n--- Payment Options ---");
        System.out.println("1. Credit Card");
        System.out.println("2. Debit Card");
        System.out.println("3. Cash on Delivery");
        System.out.print("Choose your payment method: ");
        int paymentChoice = scanner.nextInt();
        scanner.nextLine();  // Consume newline

        switch (paymentChoice) {
            case 1:
                CardPayment("Credit Card");
                break;
            case 2:
                CardPayment("Debit Card");
                break;
            case 3:
                System.out.println("Cash on Delivery selected.");
                break;
            default:
                System.out.println("Invalid payment method. Please try again.");
                return;
        }

        //saveCartItemsToDatabase();

        System.out.println("Order placed successfully! It will be delivered to " + address + ".");
       
        cartItems.clear();
        totalAmount = 0.0;
    }
    private void CardPayment(String cardType) {
        System.out.println("Enter your " + cardType + " Number:");
        String cardNumber;
        while (true) {
            cardNumber = scanner.nextLine();
            if (cardNumber.length() == 16 && cardNumber.matches("\\d+")) {
                break;
            } else {
                System.out.println("Please enter a valid 16-digit " + cardType + " number.");
            }
        }
    
        System.out.println("Enter Card Expiry Date (MM/YY):");
        String expiryDate = scanner.nextLine();
        if (!isValidExpiryDate(expiryDate)) {
            System.out.println("Invalid Expiry Date.");
            return;
        }
    
        String generatedCVV = generateCVV();
        System.out.println("Generated CVV: " + generatedCVV);
    
        int attempts = 0;
        boolean isCVVValid = false;
    
        while (attempts < 2) {
            System.out.print("Re-enter the CVV to confirm: ");
            String enteredCVV = scanner.nextLine();
    
            if (enteredCVV.equals(generatedCVV)) {
                isCVVValid = true;
                System.out.println("CVV matched successfully!");
                break;
            } else {
                attempts++;
                System.out.println("Incorrect CVV. Please try again.");
            }
        }
    
        if (!isCVVValid) {
            System.out.println("Failed to confirm CVV after 2 attempts.");
            System.out.println("The correct CVV is: " + generatedCVV);
            // Optionally, you can decide whether to proceed or cancel the payment here
            System.out.print("Do you want to retry entering the CVV? (yes/no): ");
            String retryChoice = scanner.nextLine().toLowerCase();
            if (retryChoice.equals("yes")) {
                System.out.print("Enter the CVV: ");
                String enteredCVV = scanner.nextLine();
                if (enteredCVV.equals(generatedCVV)) {
                    System.out.println("CVV matched successfully!");
                    isCVVValid = true;
                } else {
                    System.out.println("Incorrect CVV. Payment cannot be processed.");
                    return;
                }
            } else {
                System.out.println("Payment cancelled.");
                return;
            }
        }
    
        System.out.println("Processing " + cardType + " Payment...");
        System.out.println("Payment of $" + totalAmount + " was successful!");
        // Add any additional payment processing logic here
    }
    private String generateCVV() {
        Random random = new Random();
        int cvv = 100 + random.nextInt(900); // Generates a number between 100 and 999
        return String.format("%03d", cvv);   // Ensures it's 3 digits
    }
    public static boolean isValidExpiryDate(String expiryDate) {
        // Simple validation for MM/YY format
        return expiryDate.matches("(0[1-9]|1[0-2])/[0-9]{2}");
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber.length() != 10) {
            return false;
        }

        if (phoneNumber.charAt(0) == '8' || phoneNumber.charAt(0) == '9') {
            for (char c : phoneNumber.toCharArray()) {
                if (!Character.isDigit(c)) {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    // private void saveCartItemsToDatabase() {
    //     try {
    //         for (CartItem item : cartItems) {
    //             String sql = "INSERT INTO Cart (item_name, quantity, price) VALUES (?, ?, ?)";
    //             try (PreparedStatement statement = connection.prepareStatement(sql)) {
    //                 statement.setString(1, item.getItemName());
    //                 statement.setInt(2, item.getQuantity());
    //                 statement.setDouble(3, item.getTotalPrice());
    
    //                 int rowsAffected = statement.executeUpdate();
    //                 if (rowsAffected > 0) {
    //                     System.out.println("Item " + item.getItemName() + " saved to database successfully.");
    //                 } else {
    //                     System.out.println("Failed to save item " + item.getItemName() + " to database.");
    //                 }
    //             }
    //         }
    //     } catch (SQLException e) {
    //         System.out.println("Error saving cart items to database.");
    //         e.printStackTrace();
    //     }
    // }
    
    

    private void updateCart() {
        System.out.println("\n--- Update Cart ---");
        viewCart();
        System.out.print("Enter the name of the item you want to update: ");
        String itemName = scanner.nextLine();
    
        CartItem itemToUpdate = null;
        Iterator<CartItem> iterator = cartItems.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getItemName().equalsIgnoreCase(itemName)) {
                itemToUpdate = item;
                break;
            }
        }
    
        if (itemToUpdate == null) {
            System.out.println("Item not found in the cart.");
            return;
        }
    
        System.out.println("1. Update Quantity");
        System.out.println("2. Remove Item");
        System.out.print(" :Choose an option: ");
        int updateChoice = scanner.nextInt();
        scanner.nextLine();  // Consume newline
    
        switch (updateChoice) {
            case 1:
                System.out.print("Enter the new quantity: ");
                int newQuantity = scanner.nextInt();
                scanner.nextLine();
                if (newQuantity > 0) {
                    totalAmount -= itemToUpdate.getTotalPrice();
                    itemToUpdate.setQuantity(newQuantity);
                    totalAmount += itemToUpdate.getTotalPrice();
                    System.out.println("Updated quantity of " + itemName + " to " + newQuantity + ".");
                } else {
                    System.out.println("Quantity must be greater than zero.");
                }
                break;
            case 2:
                cartItems.remove(itemToUpdate);
                totalAmount -= itemToUpdate.getTotalPrice();
                System.out.println("Removed " + itemName + " from the cart.");
                break;
            default:
                System.out.println("Invalid option.");
        }
    }
    
    public void orderBook() {
        System.out.println("\n--- Order Book ---");
        if (cartItems.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        if (address == null || address.trim().isEmpty()) {
            System.out.print("Enter your delivery address: ");
            address = scanner.nextLine();
        }
    
        if (phone == null || phone.trim().isEmpty()) {
            System.out.println("Enter your phone number:");
            while (true) {
                phone = scanner.nextLine();
                if (isValidPhoneNumber(phone)) {
                    break;
                } else {
                    System.out.println("Please enter a valid phone number.");
                }
            }
        }
    
        // DoublyLinkedList<CartItem> orderBook = new DoublyLinkedList<>();
        // for (CartItem item : cartItems) {
        //     orderBook.add(item);
        // }
    
        //     System.out.println("============= Order Booked successfully ==============");
        // Iterator<CartItem> iterator = orderBook.iterator();
        // while (iterator.hasNext()) {
        //     CartItem item = iterator.next();
        //     System.out.println(" -> Item name : "+item.getItemName());
        //     System.out.println(" -> Quantity of "+item.getItemName()+" :"+item.quantity);
        //     System.out.println(" -> Total Price of "+item.getItemName()+" : "+item.price);
           
        // }
        //     System.out.println(" -> Your Address is : "+address);
        //     System.out.println(" -> Your Phone Number is : "+phone);
        //     System.out.println(" -> Total Amount: $" + totalAmount);
        //     System.out.println("======================================================");
        
    }

    public class CartItem {
        private String itemName;
        private int quantity;
        private double price;
    

        public CartItem(String itemName, int quantity, double price) {
            this.itemName = itemName;
            this.quantity = quantity;
            this.price = price;
        }
    
        public String getItemName() {
            return itemName;
        }
    
        public void setItemName(String itemName) {
            this.itemName = itemName;
        }
    
        public int getQuantity() {
            return quantity;
        }
    
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    
        public double getPrice() {
            return price;
        }
    
        public void setPrice(double price) {
            this.price = price;
        }
    
        public double getTotalPrice() {
            return quantity * price;
        }
    
        public String toString() {
            return "CartItem{" +
                   "itemName='" + itemName + '\'' +
                   ", quantity=" + quantity +
                   ", price=" + price +
                   ", totalPrice=" + getTotalPrice() +
                   '}';
        }
    }
    
    private static class DoublyLinkedList<T> {
        private Node<T> head;
        private Node<T> tail;
        private int size;
    
        public void add(T element) {
            Node<T> node = new Node<>(element);
            if (head == null) {
                head = node;
                tail = node;
            } else {
                tail.next = node;
                node.prev = tail;
                tail = node;
            }
            size++;
            System.out.println("Added element to list: " + element);
        }
    
        public void clear() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'clear'");
        }

        public void remove(T element) {
            Node<T> current = head;
            while (current != null) {
                if (current.element.equals(element)) {
                    if (current.prev != null) {
                        current.prev.next = current.next;
                    } else {
                        head = current.next;
                    }
                    if (current.next != null) {
                        current.next.prev = current.prev;
                    } else {
                        tail = current.prev;
                    }
                    size--;
                    System.out.println("Removed element from list: " + element);
                    return;
                }
                current = current.next;
            }
        }
    
        public boolean isEmpty() {
            return size == 0;
        }
    
        // public int size() {
        //     return size;
        // }
    
        public Iterator<T> iterator() {
            return new Iterator<T>() {
                private Node<T> current = head;
    
                @Override
                public boolean hasNext() {
                    return current != null;
                }
    
                public T next() {
                    T element = current.element;
                    current = current.next;
                    return element;
                }
            };
        }
    
        private static class Node<T> {
            T element;
            Node<T> prev;
            Node<T> next;
    
            public Node(T element) {
                this.element = element;
            }
        }
    }
    
}
