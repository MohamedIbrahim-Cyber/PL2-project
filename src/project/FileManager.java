/*
 FileManager shrouk
*/
package	src.project;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileManager {

    // File names
    private static final String USERS_FILE = "users.txt";
    private static final String PRODUCTS_FILE = "products.txt";
    private static final String CATEGORIES_FILE = "categories.txt";
    private static final String ORDERS_FILE = "orders.txt";
    private static final String CARTS_FILE = "carts.txt";

    //  Users

    // Load all users from the file
    // The first word decide which user type to create
    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
     // Read the file line by line
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
             // Split the line into separate values
                String[] p = line.split(",", -1);
              // A short line cannot be read, so skip it instead of crashing
                if (p.length < 5) {
                    System.out.println("Skipping bad line in " + USERS_FILE + ": " + line);
                    continue;
                }
              // Check the user type and create the correct object
                if (p[0].equals("ADMIN")) {
                    users.add(new Admin(p[1], p[2], p[3], p[4]));
                } else if (p[0].equals("EMPLOYEE")) {
                    users.add(new Employee(p[1], p[2], p[3], p[4]));
                } else if (p[0].equals("CUSTOMER") && p.length >= 7) {
                    users.add(new Customer(p[1], p[2], p[3], p[4], p[5], p[6]));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading users");
        }
        return users;
    }

    // Save all users to the file
    // Each user uses its own toFileLine() method
    public static void saveUsers(ArrayList<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) {
                writer.println(u.toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Error saving users");
        }
    }

    //  Products
    // Load all products from the file
    public static ArrayList<Product> loadProducts() {
        ArrayList<Product> products = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
              // Split product data
                String[] p = line.split(",", -1);
              // A short line cannot be read, so skip it instead of crashing
                if (p.length < 6) {
                    System.out.println("Skipping bad line in " + PRODUCTS_FILE + ": " + line);
                    continue;
                }
              // Convert String values to their correct data types
                try {
                    products.add(new Product(p[0], p[1], p[2],
                            Double.parseDouble(p[3]),
                            Integer.parseInt(p[4]),
                            p[5]));
                } catch (RuntimeException ex) {
                    System.out.println("Skipping bad line in " + PRODUCTS_FILE + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading products");
        }
        return products;
    }
    // Save all products to the file
    public static void saveProducts(ArrayList<Product> products) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PRODUCTS_FILE))) {
            for (Product p : products) {
                writer.println(p.toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Error saving products");
        }
    }

    //  Categories
// Load categories from the file
    public static ArrayList<Category> loadCategories() {
        ArrayList<Category> categories = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(CATEGORIES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
             // Separate category information
                String[] p = line.split(",", -1);
             // A short line cannot be read, so skip it instead of crashing
                if (p.length < 3) {
                    System.out.println("Skipping bad line in " + CATEGORIES_FILE + ": " + line);
                    continue;
                }
                categories.add(new Category(p[0], p[1], p[2]));
            }
        } catch (IOException e) {
            System.out.println("Error loading categories");
        }
        return categories;
    }
// Save all categories to the file
    public static void saveCategories(ArrayList<Category> categories) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CATEGORIES_FILE))) {
            for (Category c : categories) {
                writer.println(c.toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Error saving categories");
        }
    }

    //  Orders
    // Load all orders and their items from the file
    public static ArrayList<Order> loadOrders() {
        ArrayList<Order> orders = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ORDERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
              // Split the order information
                String[] p = line.split(",", -1);
             // A short line cannot be read, so skip it instead of crashing
                if (p.length < 6) {
                    System.out.println("Skipping bad line in " + ORDERS_FILE + ": " + line);
                    continue;
                }
                ArrayList<OrderItem> items = new ArrayList<>();
                try {
                 // Read each item inside the order
                    for (String text : p[5].split(";")) {
                        if (text.trim().isEmpty()) continue;
                        String[] f = text.split(":", -1);
                        if (f.length < 3) {
                            System.out.println("Skipping bad item in " + ORDERS_FILE + ": " + text);
                            continue;
                        }
                     // Create an OrderItem object for each item
                        items.add(new OrderItem(f[0],
                                Integer.parseInt(f[1]),
                                Double.parseDouble(f[2])));
                    }
                 // Create the order and add it to the list
                    orders.add(new Order(p[0], p[1], items, LocalDate.parse(p[2]), p[4]));
                } catch (RuntimeException ex) {
                    System.out.println("Skipping bad line in " + ORDERS_FILE + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders");
        }
        return orders;
    }
 // Save all orders to the file
    public static void saveOrders(ArrayList<Order> orders) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ORDERS_FILE))) {
            for (Order o : orders) {
                writer.println(o.toFileLine());
            }
        } catch (IOException e) {
            System.out.println("Error saving orders");
        }
    }

    //  Cart (per customer)
// Load the cart of a specific customer

    public static Cart loadCart(String customerId) {
        Cart cart = new Cart();
        try (BufferedReader reader = new BufferedReader(new FileReader(CARTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
             // Split only at the first comma
                String[] p = line.split(",", 2);
             // Check if this cart belongs to the requested customer
                if (p[0].equals(customerId) && p.length == 2 && !p[1].isEmpty()) {
                 // Read all items in the customer's cart
                    for (String text : p[1].split(";")) {
                        if (text.trim().isEmpty()) continue;
                        String[] f = text.split(":", -1);
                        if (f.length < 2) continue;
                        cart.addItem(f[0], Integer.parseInt(f[1]));
                    }
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading cart");
        }
        return cart;
    }

 // Save or update a customer's cart
    public static void saveCart(String customerId, Cart cart) {
        ArrayList<String> lines = new ArrayList<>();
        // Keep carts of other customers
        try (BufferedReader reader = new BufferedReader(new FileReader(CARTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty() && !line.startsWith(customerId + ",")) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading carts");
        }
        // Add the updated cart if it is not empty
        if (!cart.isEmpty()) {
            lines.add(customerId + "," + cart.toFileLine());
        }
        // Write all carts back to the file
        try (PrintWriter writer = new PrintWriter(new FileWriter(CARTS_FILE))) {
            for (String l : lines) {
                writer.println(l);
            }
        } catch (IOException e) {
            System.out.println("Error saving carts");
        }
    }

    //  Helper methods
    // Create the files if they do not exist
    // Add a default admin if the users file is empty
    public static void initFiles() {
        String[] names = {USERS_FILE, PRODUCTS_FILE, CATEGORIES_FILE,
                ORDERS_FILE, CARTS_FILE};
        try {
          // Save or update a customer's cart
            for (String name : names) {
                File f = new File(name);
                if (!f.exists()) {
                    f.createNewFile();
                }
            }
         // Add the default admin only if the file is empty
            if (new File(USERS_FILE).length() == 0) {
                ArrayList<User> users = new ArrayList<>();
                users.add(new Admin("U001", "Admin", "admin@mail.com", "admin123"));
                saveUsers(users);
            }
        } catch (IOException e) {
            System.out.println("Error creating files");
        }
    }

    // Find the highest order number, add one, and return a code like O008
    public static String generateOrderCode() {
        ArrayList<Order> orders = loadOrders();
        int max = 0;
     // Find the largest existing order number
        for (Order o : orders) {
            int number = Integer.parseInt(o.getOrderCode().substring(1));
            if (number > max) {
                max = number;
            }
        }
     // Return the next order code with 3 digits
        return String.format("O%03d", max + 1);
    }
}
