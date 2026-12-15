package src.project;
    import java.time.LocalDate;
    import java.util.ArrayList;
//Author: Yassin, or Yasso, or the best programmer to have ever graced god's earth with his phenomenal code, whichever works really
    public class Admin extends User{
        //first stage, baby! the bare bones of things
    public Admin (String userId,String name,String email, String password){
        super(userId, name,email, password);
    }
    @Override
    public String getRole(){
        return "ADMIN";
    }
    @Override
    public String toFileLine() {
        return "ADMIN," + userId + "," + name + "," + email + "," + getPassword();
    }
    @Override
    public void openDashboard(){//This gui is not my job btw I dont care who makes it this shit is NOT gonna be me haha

        new DashboardFrame(this).setVisible(true);
        }
        //Wow time flies by so quickly, gotta say I'm so proud of me
    public boolean addUser(User user){
        ArrayList<User> users = FileManager.loadUsers();
        if (user == null ) {return false;}
        for(User u : users)
        {
            if (user.getUserId().equals(u.getUserId()))
            {
                return false;
            }
        }
        users.add(user);
        FileManager.saveUsers(users);
        return true;
    } //it feels so horrible to use FileManager when the class hasnt been made yet, you better make it quick people, these error messages are obnoxious to read
    public boolean updateUser(String userId, String name, String email, String password)
    {
        ArrayList<User> users = FileManager.loadUsers();
        if(name != null && email != null && password != null)
        {
            for(User u : users)
            {
                if(u.getUserId().equals(userId)){
                    u.updatePersonalInfo( name, email, password);
                    FileManager.saveUsers(users);
                    return true;
                }
            }    
        }
        return false;
    }
    public boolean deleteUser(String userId){
    ArrayList<User> users = FileManager.loadUsers();
        if (userId == null) {return false;}
        for(int i = 0; i < users.size(); i++)
        {
            if ((users.get(i).getUserId().equals(userId)))
            {
                users.remove(i);
                FileManager.saveUsers(users);
                return true;
            }
        }
        return false;
    }

    public ArrayList<User> listUsers() {
        return FileManager.loadUsers();
    }

    public User searchUserById(String userId){
        if (userId == null) {return null;}
        ArrayList<User> users = FileManager.loadUsers();
        for(User u : users){
            if (u.getUserId().equals(userId))
            {
                return u;
            }
        }
        return null;
    }

    public ArrayList<User> searchUserByName(String name){
        if (name == null) {return new ArrayList<>();}
        ArrayList<User> users = FileManager.loadUsers();
        ArrayList<User> returnedUsers = new ArrayList<>();
        for(User u : users){
            if (u.getName().toLowerCase().contains(name.toLowerCase()))
            {
                returnedUsers.add(u);
            }
        }
        return returnedUsers;
    }
    //Ya know, the more I look at it the more I go "damn yasso, your code is so goregous"
    //If this mess ever gets put on a CV I better get paid by the SECOND
    public boolean addCategory(Category c){
        if(c == null){return false;}
        ArrayList<Category> Categories = FileManager.loadCategories();
        for (Category cat : Categories ){
            if(c.getCategoryId().equals(cat.getCategoryId())){return false;}
        }
        Categories.add(c);
        FileManager.saveCategories(Categories);
        return true;
    }

    public boolean updateCategory(String categoryId, String name, String description){
        if (categoryId == null || name == null || description == null) {return false;}
        ArrayList<Category> Categories = FileManager.loadCategories();
        for (Category cat : Categories ){
            if(cat.getCategoryId().equals(categoryId)){
                cat.setDescription(description);
                cat.setName(name);
                FileManager.saveCategories(Categories);
                return true;
            }
        }
        return false;
    }

    public boolean deleteCategory(String categoryId){
        if(categoryId == null){return false;}
        ArrayList<Product> products = FileManager.loadProducts();
        for(Product p : products)
        {
            if(p.getCategoryId().equals(categoryId))
            {
                return false; //cant delete a category if it has 1 or more items inside of it
            }
        }
        ArrayList<Category> Categories = FileManager.loadCategories();
        for(int i = 0; i < Categories.size(); i++)
        {
            if (Categories.get(i).getCategoryId().equals(categoryId)){
                Categories.remove(i);
                FileManager.saveCategories(Categories);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Category> listCategories(){
        return FileManager.loadCategories();
    }

    public ArrayList<Category> searchCategory(String name){
        if(name == null) {return new ArrayList<>();}
        ArrayList<Category> Categories = FileManager.loadCategories();
        ArrayList<Category> ReturnedCats = new ArrayList<>();
        for (Category cat : Categories)
        {
            if(cat.getName().toLowerCase().contains(name.toLowerCase()))
            {
                ReturnedCats.add(cat);
            }
        }
        return ReturnedCats;
    }
    //product management because I'm so goated, its currently 3:24 AM btw you guys better appreciate my effort
    public boolean addProduct(Product p){
        if (p == null){return false;}
        ArrayList<Category> Cats = FileManager.loadCategories();
        boolean catExists = false;
        for(Category c : Cats)
        {
            if(p.getCategoryId().equals(c.getCategoryId())) {catExists = true;}
        }
        if (!catExists){return false;}
        ArrayList<Product> products = FileManager.loadProducts();
        for (Product CurrentProd : products)
        {
            if (CurrentProd.getProductCode().equals(p.getProductCode()))
            {
                return false;
            }
        }
        products.add(p);
        FileManager.saveProducts(products);
        return true;
    }


    public boolean updateProduct(String productCode, String name, String description, double price, int quantity, String categoryId){
        if (name == null || description == null || price <= 0.00 || quantity < 0 || categoryId == null || productCode == null) {return false;}
        ArrayList<Product> products = FileManager.loadProducts();
        ArrayList<Category> Cats = FileManager.loadCategories();
        boolean catExists = false;
        for(Category c : Cats)
        {
            if(categoryId.equals(c.getCategoryId())) {catExists = true;}
        }
        if (!catExists){return false;}
        for (Product p : products)
        {
            if (p.getProductCode().equals(productCode))
            {
                p.setAvailableQuantity(quantity);
                p.setCategoryId(categoryId);
                p.setDescription(description);
                p.setName(name);
                p.setPrice(price);
                FileManager.saveProducts(products);
                return true;
            }
        }
        return false;
    }

    public boolean deleteProduct(String productCode){
        if (productCode == null){return false;}
        ArrayList<Product> products = FileManager.loadProducts();
        for (int i = 0; i < products.size(); i++)
        {
            if (products.get(i).getProductCode().equals(productCode))
            {
                products.remove(i);
                FileManager.saveProducts(products);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Product> listProducts(){
        return FileManager.loadProducts();
    }

    public ArrayList<Product> searchProduct(String name){
        if (name == null){return new ArrayList<>();}
        ArrayList<Product> products = FileManager.loadProducts();
        ArrayList<Product> ListedProducts = new ArrayList<>();
        for(Product p : products)
        {
            if(p.getName().toLowerCase().contains(name.toLowerCase()))
            {
                ListedProducts.add(p);
            }
        }
        return ListedProducts;
    }

    public ArrayList<Product> searchProduct(double minPrice, double maxPrice){
        if (maxPrice <= 0 || minPrice > maxPrice){return new ArrayList<>();}
        ArrayList<Product> products = FileManager.loadProducts();
        ArrayList<Product> ListedProducts = new ArrayList<>();
        for (Product p : products)
        {
            if(p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
            {
                ListedProducts.add(p);
            }
        }
        return ListedProducts;
    }

    public ArrayList<Product> searchProductByCategory(String categoryId){
        if (categoryId == null) {return new ArrayList<>();}
        ArrayList<Product> products = FileManager.loadProducts();
        ArrayList<Product> ListedProducts = new ArrayList<>();
        for (Product p : products)
        {
            if(p.getCategoryId().equals(categoryId))
            {
                ListedProducts.add(p);
            }
        }
        return ListedProducts;
    }
    //stonks
    public boolean updateStock(String productCode, int newQuantity){
        if(productCode == null || newQuantity < 0){return false;}
        ArrayList<Product> products = FileManager.loadProducts();
        for(Product p : products)
        {
            if(p.getProductCode().equals(productCode))
            {
                p.setAvailableQuantity(newQuantity);
                FileManager.saveProducts(products);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Product> getLowStockProducts(int threshold){
        if(threshold < 0){return new ArrayList<>();}
        ArrayList<Product> products = FileManager.loadProducts();
        ArrayList<Product> lowStock = new ArrayList<>();
        for(Product p : products)
        {
            if(p.getAvailableQuantity() <= threshold){
                lowStock.add(p);
            }
        }
        return lowStock;
    }
    //Reports and stuff, oh my god you guys actually made me carry the HEAVIEST burden alone AGFAIN? YOU GUYS GOTTA DIE I SWEAR
    public ArrayList<Order> getOrdersByDate(LocalDate from, LocalDate to){
        if(from == null || to == null  || from.isAfter(to)){return new ArrayList<>();}
        ArrayList<Order> orders = FileManager.loadOrders();
        ArrayList<Order> ordersFromTo= new ArrayList<>();
        for(Order o : orders)
        {
            if(!o.getOrderDate().isBefore(from) && !o.getOrderDate().isAfter(to))
            {
                ordersFromTo.add(o);
            }
        }
        return ordersFromTo;
    }

    public ArrayList<Order> getOrdersByCustomer(String customerId){
        if (customerId == null) {return new ArrayList<>();}
        ArrayList<Order> orders = FileManager.loadOrders();
        ArrayList<Order> ListedOrders = new ArrayList<>();
        {
            for(Order o : orders){
                if (o.getCustomerId().equals(customerId))
                {
                    ListedOrders.add(o);
                }
            }
        }
        return ListedOrders;

    }

    public ArrayList<Order> getOrdersByStatus(String status){
        if(status == null) {return new ArrayList<>();}
        ArrayList<Order> orders = FileManager.loadOrders();
        ArrayList<Order> ListedOrders = new ArrayList<>();
        for(Order o : orders)
        {
            if(o.getStatus().equals(status))
            {
                ListedOrders.add(o);
            }
        }
        return ListedOrders;
    }

    public double calculateTotalSales(LocalDate from, LocalDate to){
        double total = 0.00;
         if(from == null || to == null || from.isAfter(to) ){return 0.00;}
         ArrayList<Order> orders = FileManager.loadOrders();
         for(Order o : orders)
         {
            if(!o.getOrderDate().isAfter(to) && !o.getOrderDate().isBefore(from) && o.getStatus().equals(Order.DELIVERED))
            {
                total += o.getTotalAmount();
            }
         }
         return total;
    }

    public ArrayList<Product> getMostOrderedProducts(int topN){
        ArrayList<Product> products = FileManager.loadProducts();
        ArrayList<Order> orders = FileManager.loadOrders();
        ArrayList<Product> listedProducts = new ArrayList<>();
        if (topN <= 0 || products.isEmpty()){
            return listedProducts;
        }

        int[] counts = new int[products.size()];
        for (Order o : orders)
        {
            if (o.getStatus().equals(Order.CANCELED))
            {
                continue;
            }
            for(OrderItem item : o.getItems())
            {
                for(int i = 0; i < products.size(); i++)
                        if(products.get(i).getProductCode().equals(item.getProductCode()))
                        {
                            counts[i]++;
                            break;
                        }
            }
        }
        int limit = Math.min(topN, products.size());
        for (int i = 0; i < limit; i++){
            int maxIndex = 0;
            for (int a = 1; a < counts.length; a++){
                if (counts[a] > counts[maxIndex])
                {
                    maxIndex = a;
                }
            }
            if (counts[maxIndex] <= 0)
            {break;}
            listedProducts.add(products.get(maxIndex));
            counts[maxIndex] = -1;
        }
        return listedProducts;
    }
    }
