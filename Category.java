/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject1;

public class Category {

    private String categoryId;
    private String name;
    private String description;

 
    public Category(String cat, String n, String des) {
        categoryId = cat;
        name = n;
        description = des;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }


    public void setName(String name) {
        if (name != null && !name.isEmpty()
                && !name.contains(",")) {
            this.name = name;
        }
    }

    public void setDescription(String description) {
        if (description != null && !description.isEmpty()
                && !description.contains(",")) {
            this.description = description;
        }
    }


    public String toFileLine() {
       return categoryId + "," + name + "," + description;
    }
public String toString()
{
    return name ;
}
}