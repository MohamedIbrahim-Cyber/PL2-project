/*
 FileManager shrouk
*/
package	src.project;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileManager {

    // File names
    private static final String USERS_FILE = "users.txt";
    private static final String PRODUCTS_FILE = "products.txt";
    private static final String CATEGORIES_FILE = "categories.txt";
    private static final String ORDERS_FILE = "orders.txt";
    private static final String CARTS_FILE = "carts.txt";

    //  Where the data files live
    // All five files sit in one folder, so the program finds them whatever folder
    // it is started from. The folder is "data" next to the compiled classes
    // (build/ -> repository root -> data/), and can be moved with
    // -Dpl2.data.dir=/some/folder when the program has to use another one.
    private static final String DATA_DIR_PROPERTY = "pl2.data.dir";
    private static File dataDir;

    public static File getDataDir() {
        if (dataDir == null) {
            dataDir = resolveDataDir();
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
        }
        return dataDir;
    }

    private static File resolveDataDir() {
        String override = System.getProperty(DATA_DIR_PROPERTY);
        if (override != null && !override.trim().isEmpty()) {
            return new File(override.trim());
        }
        try {
         // The folder the .class files were loaded from: build/ when the project
         // is compiled with -d build, the jar's folder when it is packed in a jar.
            File code = new File(FileManager.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File classesDir = code.isFile() ? code.getParentFile() : code;
            File projectRoot = classesDir == null ? null : classesDir.getParentFile();
            if (projectRoot != null && projectRoot.isDirectory() && projectRoot.canWrite()) {
                return new File(projectRoot, "data");
            }
        } catch (Exception e) {
         // no readable code location (some app servers); use the folder we were started in
        }
        return new File("data");
    }

    private static File file(String name) {
        return new File(getDataDir(), name);
    }

 // Every file is read and written as UTF-8, so a product name written in Arabic stays readable
 // on a Windows machine whose default charset is not UTF-8
    private static BufferedReader openReader(String name) throws IOException {
        return new BufferedReader(new InputStreamReader(
                new FileInputStream(file(name)), StandardCharsets.UTF_8));
    }

    private static PrintWriter openWriter(String name) throws IOException {
        return new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file(name)), StandardCharsets.UTF_8));
    }

    //  Users

    // Load all users from the file
    // The first word decide which user type to create
    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
     // Read the file line by line
        try (BufferedReader reader = openReader(USERS_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
             // Split the line into separate values
                String[] p = line.split(",", -1);
              // A short line cannot be read, so skip it instead of crashing
                if (p.length < 5) {
                    System.out.println("Skipping bad line in " + file(USERS_FILE) + ": " + line);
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
        try (PrintWriter writer = openWriter(USERS_FILE)) {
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
        try (BufferedReader reader = openReader(PRODUCTS_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
              // Split product data
                String[] p = line.split(",", -1);
              // A short line cannot be read, so skip it instead of crashing
                if (p.length < 6) {
                    System.out.println("Skipping bad line in " + file(PRODUCTS_FILE) + ": " + line);
                    continue;
                }
              // Convert String values to their correct data types
                try {
                    products.add(new Product(p[0], p[1], p[2],
                            Double.parseDouble(p[3]),
                            Integer.parseInt(p[4]),
                            p[5]));
                } catch (RuntimeException ex) {
                    System.out.println("Skipping bad line in " + file(PRODUCTS_FILE) + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading products");
        }
        return products;
    }
    // Save all products to the file
    public static void saveProducts(ArrayList<Product> products) {
        try (PrintWriter writer = openWriter(PRODUCTS_FILE)) {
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
        try (BufferedReader reader = openReader(CATEGORIES_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
             // Separate category information
                String[] p = line.split(",", -1);
             // A short line cannot be read, so skip it instead of crashing
                if (p.length < 3) {
                    System.out.println("Skipping bad line in " + file(CATEGORIES_FILE) + ": " + line);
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
        try (PrintWriter writer = openWriter(CATEGORIES_FILE)) {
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
        try (BufferedReader reader = openReader(ORDERS_FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
              // Split the order information
                String[] p = line.split(",", -1);
             // A short line cannot be read, so skip it instead of crashing
                if (p.length < 6) {
                    System.out.println("Skipping bad line in " + file(ORDERS_FILE) + ": " + line);
                    continue;
                }
                ArrayList<OrderItem> items = new ArrayList<>();
                try {
                 // Read each item inside the order
                    for (String text : p[5].split(";")) {
                        if (text.trim().isEmpty()) continue;
                        String[] f = text.split(":", -1);
                        if (f.length < 3) {
                            System.out.println("Skipping bad item in " + file(ORDERS_FILE) + ": " + text);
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
                    System.out.println("Skipping bad line in " + file(ORDERS_FILE) + ": " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading orders");
        }
        return orders;
    }
 // Save all orders to the file
    public static void saveOrders(ArrayList<Order> orders) {
        try (PrintWriter writer = openWriter(ORDERS_FILE)) {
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
        try (BufferedReader reader = openReader(CARTS_FILE)) {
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
        try (BufferedReader reader = openReader(CARTS_FILE)) {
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
        try (PrintWriter writer = openWriter(CARTS_FILE)) {
            for (String l : lines) {
                writer.println(l);
            }
        } catch (IOException e) {
            System.out.println("Error saving carts");
        }
    }

    //  Helper methods
    // Create the data folder and the five files, and put the demo data in them
    // The demo data is written only when a file is missing or empty, so the
    // program never overwrites what the user already saved
    public static void initFiles() {
        getDataDir();
        seedIfEmpty(USERS_FILE, SEED_USERS);
        seedIfEmpty(CATEGORIES_FILE, SEED_CATEGORIES);
        seedIfEmpty(PRODUCTS_FILE, SEED_PRODUCTS);
        seedIfEmpty(ORDERS_FILE, SEED_ORDERS);
        seedIfEmpty(CARTS_FILE, "");
    }

    private static void seedIfEmpty(String name, String content) {
        File f = file(name);
        try {
            if (!f.exists()) {
                f.createNewFile();
            }
            if (f.length() == 0 && !content.isEmpty()) {
                try (PrintWriter writer = openWriter(name)) {
                    writer.print(content);
                }
            }
        } catch (IOException e) {
            System.out.println("Error creating " + f);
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

    //  Demo data written on the first run
    // Same content as the files in sample-data/, so the screens have something
    // to show before anybody adds a product or places an order
    private static final String SEED_USERS =
            "ADMIN,U001,Admin,admin@mail.com,admin123\n"
            + "EMPLOYEE,U002,Yassin Faramawi,yassin@mail.com,emp123\n"
            + "CUSTOMER,U100,Sara Ahmed,sara@mail.com,pass123,01001234567,Giza\n"
            + "CUSTOMER,U101,Omar Khaled,omar@mail.com,pass123,01112345678,Cairo\n";

    private static final String SEED_CATEGORIES =
            "C1,Electronics,Electronic products\n"
            + "C2,Books,Printed books and notes\n"
            + "C3,Home,Home and kitchen items\n";

    private static final String SEED_PRODUCTS =
            "P1,Laptop,Gaming laptop 15 inch,15000.0,10,C1\n"
            + "P2,Headphones,Wireless over ear headphones,1200.0,25,C1\n"
            + "P3,Java Book,Programming 2 reference book,350.0,4,C2\n"
            + "P4,Desk Lamp,LED lamp for study desk,220.0,18,C3\n"
            + "P5,Mouse,Wireless mouse,300.0,3,C1\n";

    private static final String SEED_ORDERS =
            "O001,U100,2026-12-10,30000.0,DELIVERED,P1:2:15000.0\n"
            + "O002,U100,2026-12-14,1200.0,PENDING,P2:1:1200.0\n"
            + "O003,U101,2026-12-15,570.0,CONFIRMED,P4:1:220.0;P3:1:350.0\n";
}
