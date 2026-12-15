/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Sondos
 */
package	src.project;
import java.util.ArrayList;
public class  Employee extends User
{

    public Employee(String userId, String name, String email, String password) {
        super(userId, name, email, password);
    }
    
    @Override
    public String getRole()
    {
        return "EMPLOYEE";
    }
    @Override
    public String toFileLine()
    {
        return getRole() + "," + userId + "," + name + "," + email + "," + getPassword();
    }
    
    @Override 
    public void openDashboard()
    {
        new DashboardFrame(this).setVisible(true);
    }
    
    public ArrayList<Order> listOrders()
    {
        return  FileManager.loadOrders();
    }

    public Order searchOrderByCode(String orderCode)
    {
        for(Order x: FileManager.loadOrders())
        {
            if(x.getOrderCode().equals(orderCode))
                return x;
        }
        return null;
    }
    
    public ArrayList<Order> getOrderByStatus(String status)
    {
        ArrayList<Order> Ord=new ArrayList<>();
        for(Order x: FileManager.loadOrders())
        {
            if(x.getStatus().equals(status))
                Ord.add(x);
        }
        return Ord;
    }
    
    private boolean changeStatus(String orderCode,String newStatus)
    {
        ArrayList<Order> orders=FileManager.loadOrders();
        for(Order ord:orders)
        {
            if(ord.getOrderCode().equals(orderCode))
            {
                ord.setStatus(newStatus);
                FileManager.saveOrders(orders);
                return true;
            }
        }
        return false;
    }
    public boolean confirmOrder(String orderCode)
    {
        return changeStatus(orderCode,Order.CONFIRMED);
    }

    public boolean setOrderpending(String orderCode)
    {
        return changeStatus(orderCode,Order.PENDING);        
    }
    
    public boolean markOrderDelivered(String orderCode)
    {
        return changeStatus(orderCode,Order.DELIVERED);        
    }
    
    public boolean cancelOrder(String orderCode)
    {
        ArrayList<Order> orders=FileManager.loadOrders();
        for(Order ord:orders)
        {
            if(ord.getOrderCode().equals(orderCode))
            {
                //a delivered order cannot be cancelled any more
                if(!ord.isCancellable())
                    return false;
                //the quantity left the stock when the order was placed, so put it back
                ArrayList<Product> products=FileManager.loadProducts();
                for(OrderItem item:ord.getItems())
                {
                    for(Product p:products)
                    {
                        if(p.getProductCode().equals(item.getProductCode()))
                        {
                            p.increaseQuantity(item.getQuantity());
                            break;
                        }
                    }
                }
                FileManager.saveProducts(products);
                ord.setStatus(Order.CANCELED);
                FileManager.saveOrders(orders);
                return true;
            }
        }
        return false;
    }
    
 
 
 
}
