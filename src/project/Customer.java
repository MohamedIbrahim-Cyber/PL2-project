package src.project;
import java.util.ArrayList;
import java.time.LocalDate;
/**
 *
 * @author user
 */
public class Customer extends User {
 private String phone;
 private String address;
//cart of each customer
 private Cart cart;
//methods
//constructor
public Customer(String userId, String name, String email, String password, String phone, String address){
super(userId,name,email,password);
this.address=address;
this.phone=phone;
 // load the cart saved for this customer, an empty one if there is none
 cart=FileManager.loadCart(userId);
}
//======================================
//setters and getters
public String getPhone() {return phone;}
public void setPhone(String phone){this.phone=phone;}
public String getAddress() {return address;}
public void setAddress(String address){this.address=address;}
public Cart getCart(){return cart;}
//========================================
@Override 
public String getRole(){return  "CUSTOMER";}
//=============================================
//return data in string
@Override
public String toFileLine() {
    return "CUSTOMER," + getUserId() + "," + getName() + "," + getEmail()
           + "," + getPassword() + "," + phone + "," + address;
}
//==================================================
//fun loadProduct it return products
public ArrayList<Product> viewProducts() {
    return FileManager.loadProducts();
}
//==============================================
//search for item by code then return it
public Product viewProductDetails(String productCode) {
    ArrayList<Product> products = FileManager.loadProducts();
    for (Product p : products) {
        if (p.getProductCode().equals(productCode)) {
            return p;
        }
    }
    return null;
}
//==========================================
//3 overlode method for Search
public ArrayList<Product> searchProduct(String name){
    ArrayList<Product> found=new ArrayList<Product>();
    ArrayList<Product> products = FileManager.loadProducts();
    for (Product p : products) {
        if (p.getName().toLowerCase().contains(name.toLowerCase())) {
           found.add(p);
        }
    }
    return found;
}
//=============================
public ArrayList<Product> searchProduct(double minPrice, double maxPrice){
    ArrayList<Product> found=new ArrayList<Product>();
    ArrayList<Product> products = FileManager.loadProducts();
    for (Product p : products) {
        if ((p.getPrice()>=minPrice)&&(p.getPrice()<=maxPrice)) {
           found.add(p);
        }
    }
    return found;
}
//=====================
public ArrayList<Product> searchProductByCategory(String categoryId){
ArrayList<Product> found=new ArrayList<Product>();
    ArrayList<Product> products = FileManager.loadProducts();
    for (Product p : products) {
        if (p.getCategoryId().equals(categoryId)) {
           found.add(p);
        }
    }
    return found;
}
//==================================================
public boolean addToCart(String productCode, int quantity) {
    //check on quantity if user write it in 0 or negtive value
    if (quantity <= 0) return false;
//fun (viewProductDetails) return product based on product code
    Product p = viewProductDetails(productCode);
    if (p == null) return false;
//====================================
    // logic to maintain no of this product in this customer cart
    int alreadyInCart = 0;
    //getItems=>return array of cartitems in this customer cart
    for (CartItem item : cart.getItems()) {
        if (item.getProductCode().equals(productCode)) {
            alreadyInCart = item.getQuantity();
            break;
        }
    }
//========================================
    // الفحص على الكمية الكلية
    if (!p.hasEnoughStock(quantity + alreadyInCart)) return false;
//add and حته انها لو مش موجود هتعمل ةاحد جديد لو موجود هتزود الكميه=>logic in cart
    cart.addItem(productCode, quantity);
    //this to update cart file by customer id and cart
    FileManager.saveCart(getUserId(), cart);
    return true;
}
//================================================
//function dont add or inc quantity but it update 
// so its important that this cartitem exist
public boolean updateCartQuantity(String productCode, int newQuantity) {
    Product p = viewProductDetails(productCode);
    if (p == null) return false;
//check if  we have enough quantity in stock
    if (!p.hasEnoughStock(newQuantity)) return false;
//check that if product exist or not is updateQuantity in cart
    if (!cart.updateQuantity(productCode, newQuantity)) return false;
//===========================================
//save
    FileManager.saveCart(getUserId(), cart);
    return true;
}
//===============================================
public boolean removeFromCart(String productCode) {
    //cart is check if exist or not  and if not exist return true;
    if (cart.removeItem(productCode)) {
        FileManager.saveCart(getUserId(), cart);
        return true;
    }
    return false;
}
//=========================================
public ArrayList<CartItem> viewCart(){
return cart.getItems();
}
//==============================================
//order
//we should convert each cartitem into order item
public Order placeOrder() {
//check if cart empty return null
    if (cart.isEmpty()) {return null;}
//======================================
//convert
//order item list
    ArrayList<OrderItem> orderItems = new ArrayList<>();
    
    for (CartItem ci : cart.getItems()) {
        //cartitem has product code and quantity
        //need have product
        Product p = viewProductDetails(ci.getProductCode());
        //check on it if is null or no of stock <  quantity in cart =>error
        if (p == null || !p.hasEnoughStock(ci.getQuantity())) {
            return null;   // منتج اتمسح أو الكمية مش كفاية
        }
        //=========================
        //add in orderitem =>new order item
        orderItems.add(new OrderItem(ci.getProductCode(), ci.getQuantity(), p.getPrice()));
    }
//=================================================
//list of order item use it in constract order
    Order order = new Order(FileManager.generateOrderCode(),
                            getUserId(),
                            orderItems,
                            LocalDate.now(),
                            Order.PENDING);
//==========================================
//need add order to order file 
    ArrayList<Order> orders = FileManager.loadOrders();
    orders.add(order);
    //save it
    FileManager.saveOrders(orders);
//take the ordered quantity out of the stock, the order owns it now
    ArrayList<Product> products = FileManager.loadProducts();
    for (OrderItem item : orderItems) {
        for (Product p : products) {
            if (p.getProductCode().equals(item.getProductCode())) {
                p.decreaseQuantity(item.getQuantity());
                break;
            }
        }
    }
    FileManager.saveProducts(products);
    // clear cart
    cart.clear();
    //save it
    FileManager.saveCart(getUserId(), cart);

    return order;
}
//========================================
//cancel_order
public boolean cancelOrder(String orderCode) {
 //get order list
    ArrayList<Order> orders = FileManager.loadOrders();
    //------------------------------------------------
//get order order
    for (Order order : orders) {
        
//if ordercode==ordercode it exit
      if (order.getOrderCode().equals(orderCode)) {
//make sure that this order of that customer
      if (!order.getCustomerId().equals(getUserId())) return false;
// then  i need also check if  it can be cancelled
      if (!order.isCancellable()) return false;
//=================================================
  //if it is confirmed by employee
            // the quantity left the stock when the order was placed, so put it back
            // for a pending order as well as a confirmed one
            {
                // getarray of products=> to inc quantity of item in stock that has been removed from customer order 
                ArrayList<Product> products = FileManager.loadProducts();
 //=======================================================               
                //nestedloop on orderitem and product
                //
                for (OrderItem item : order.getItems()) {
                    for (Product p : products) {
                        //
                        if (p.getProductCode().equals(item.getProductCode())) {
                            p.increaseQuantity(item.getQuantity());
                            break;
                        }
                    }
                }
 //==============================================     end of nested loop          //
 //save product
                FileManager.saveProducts(products);
            }
//update state and save order
            order.setStatus(Order.CANCELED);
            FileManager.saveOrders(orders);
            return true;
        }
    }
    //لو خلصت اللفه ومفيش حد مطابق
    return false;   // الأوردر مش موجود
}
//============================================
public ArrayList<Order> viewMyOrders() {
    //get orders
    ArrayList<Order> all = FileManager.loadOrders();
    //mine orders array of
    ArrayList<Order> mine = new ArrayList<>();
//if orders belong to customer but in mine list
    for (Order order : all) {
        if (order.getCustomerId().equals(getUserId())) {
            mine.add(order);
        }
    }
    return mine;
}
//===============================================
@Override
     public  void openDashboard(){
     // the customer dashboard: products, cart and this customer's orders
     new DashboardFrame(this).setVisible(true);
     }
     
     
     
     
     
     
}
