
package project;
/*
@author rawda
*/
import java.util.*;
public class Authorization {
private static User  current;
//=================================================
//to set that the currunt one who is use this program is say customer
public static void setCurrentUser(User  user) {
current = user;
}
//=================================================
//to return the user
public static User getCurrentUser() {
return current;
}
//=================================================
//check what the user  can make (authorize)
public static boolean can(String action) {
    //if no current اصلا
if (current == null) return false;
String r = current.getRole();
//get role fun in user
switch (action) {
case "MANAGE_USERS":
case "MANAGE_PRODUCTS":
case "MANAGE_CATEGORIES":
case "VIEW_REPORTS":
    //return true if you an admin ok:
return r.equals("ADMIN");
//==================================
case "UPDATE_ORDER_STATUS":
return r.equals("EMPLOYEE");
//==================================
case "PLACE_ORDER":
case "USE_CART":
return r.equals("CUSTOMER");
//==================================
case "CANCEL_ORDER":
return r.equals("CUSTOMER") || r.equals("EMPLOYEE");
//=================================
case "VIEW_MY_ORDERS":
return r.equals("CUSTOMER");
//=================================
case "VIEW_ORDERS":
return r.equals("EMPLOYEE") || r.equals("ADMIN");
//=================================
case "BROWSE":
case "EDIT_PROFILE":
return true;
//====================================
default:
return false;
}
}
}
