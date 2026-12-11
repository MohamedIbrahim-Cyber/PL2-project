package project;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Sondos
 */
public abstract class User {
    protected String userId;
    protected String name;
    protected String email;
    private String password;
    
    private boolean loggedIn;
    
    public User(String userId,String name,String email,String password)
    {
        this.userId=userId;
        this.name=name;
        this.email=email;
        this.password=password;
    }
    
     public String getUserId()
    {
        return userId;   
    }
     
     public String getName()
    {
        return name;
    }
     public void setName(String name)
    {
        this.name=name;
    }
     
     public String getEmail()
    {
        return email;
    }
     
     public void setEmail(String email)
    {
       this.email=email;
    }
     
     public void setPassword(String password)
    {
         this.password=password;
    }
     public String getpassword()
    {
         return password;
    }
     
      public boolean login(String email ,String password)
     {
         if(((this.email.equals(email))&&(this.password.equals(password))))
         {
             loggedIn=true;
             return true;             
         }
         else
             return false;
     }
      
     public void logout()
     {
         loggedIn=false;
         System.out.println("Logged out successfully");
     }
      
    public void updatePersonalInfo(String name,String email,String password)
    {
        this.name=name;
        this.email=email;
        this.password=password;
    }
     public abstract String getRole();
     
     public abstract String toFileLine();
     
     public abstract void openDashboard();
    
     @Override
    public String toString()
    {
        return "Id:"+userId+
                "  Name:"+name+
                ",  Email:"+email+
                ",  Role:"+getRole();
    }
     
}