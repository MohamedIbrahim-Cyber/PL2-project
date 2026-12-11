import java.util.ArrayList;
import java.time.LocalDate;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Sondos
 */ 

public class Order {
    private String orderCode;
    private String customerId;
    private ArrayList<OrderItem> items;
    private LocalDate orderDate;
    private double totalAmount;
    private String status;
    public static final String PENDING="PENDING" ;
    public static final String CONFIRMED="CONFIRMED";
    public static final String DELIVERED="DELIVERED";
    public static final String CANCELED="CANCELED";

    public Order(String orderCode, String customerId, ArrayList<OrderItem> items, LocalDate orderDate, String status) {
        this.orderCode = orderCode;
        this.customerId = customerId;
        this.items = items;
        this.orderDate = orderDate;
        this.status = status;
    }

    public String getOrderCode()
    {
        return orderCode;
    }

    public String getCustomerId()
    {
        return customerId;
    }

    public ArrayList<OrderItem> getItems() 
    {
        return items;
    }

    public LocalDate getOrderDate()
    {
        return orderDate;
    }

    public double getTotalAmount()
    {
        return calculateTotal();
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public double calculateTotal()
{
    double total = 0;

    for(OrderItem item : items)
        total += item.getSubtotal();

    return total;
}
    
    public boolean isCancelable()
    {
        return((status.equals(PENDING))||(status.equals(CONFIRMED)));
    }
    
    public String toFileLine()
    {
        String itemsLine="";
        for(int i=0;i<items.size();i++)
        {
            itemsLine+=items.get(i).toFileLine();
            if(i<items.size()-1)
                itemsLine+=";";
        }
        return "OrderCode :"+orderCode+
                "| CustomerId"+customerId+
                "| OrderDate"+orderDate+
                "| TotalAmount"+calculateTotal()+
                "| Status"+status+"|"+
                itemsLine;
        
                
    }
}
