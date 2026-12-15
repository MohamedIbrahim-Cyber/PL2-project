# PL2 project - E-commerce and Order Management System

Java Swing program with three roles (admin, employee, customer), built with OOP and
text files instead of a database. Programming 2 course project.

## What you need

A JDK, version 8 or newer (17 was used to test this). Check it in a terminal:

```
javac -version
```

If that prints nothing, install a JDK first (for example Adoptium Temurin 17 or 21).

## Run it (one command)

Windows:

```
run.bat
```

Linux or macOS:

```
./run.sh
```

The script compiles everything into `build/` and opens the login window. On the first
run the program creates a `data` folder with the demo data, so every screen has
something to show straight away. The login screen lists the accounts.

To build and run by hand instead:

```
javac -encoding UTF-8 -d build src/project/*.java
java -cp build src.project.Main
```

`-encoding UTF-8` is needed when you compile by hand: a few comments in the sources are
written in Arabic, and a compiler that assumes a Windows code page stops with
"unmappable character". `run.sh` and `run.bat` already pass the flag.

## Accounts written on the first run

| Role | Email | Password |
|---|---|---|
| Admin | admin@mail.com | admin123 |
| Employee | yassin@mail.com | emp123 |
| Customer | sara@mail.com | pass123 |
| Customer | omar@mail.com | pass123 |

## Where the data lives

All five files (`users.txt`, `categories.txt`, `products.txt`, `orders.txt`, `carts.txt`)
sit in `data/`, next to `build/`, so the program finds the same files whatever folder you
start it from. `data/` is not in git: it is created on the first run and it is the file
storage the project is graded on.

- To start over with the demo data, delete the `data` folder and run again.
- To keep the files somewhere else, start with `-Dpl2.data.dir=/some/folder`.
- `sample-data/` holds the same demo files, if you want to copy them in by hand.

Each file is one record per line, fields separated by commas:

```
ADMIN,U001,Admin,admin@mail.com,admin123
CUSTOMER,U100,Sara Ahmed,sara@mail.com,pass123,01001234567,Giza
C1,Electronics,Electronic products
P1,Laptop,Gaming laptop 15 inch,15000.0,10,C1
O002,U100,2026-12-14,1200.0,PENDING,P2:1:1200.0
U100,P2:1;P5:2
```

Orders store their items as `code:quantity:unitPrice`, separated by `;`. Carts are one line
per customer, the same item format.

## The screens

| Role | Tabs | What can be done |
|---|---|---|
| Admin | Products, Orders, Users, Reports | add / update / delete products, set stock; read every order; manage users; sales total, orders in a date range, low stock, most ordered |
| Employee | Products, Orders | read products; move an order PENDING -> CONFIRMED -> DELIVERED, or cancel it (stock goes back) |
| Customer | Products, Cart, Orders | search products, add to cart, change quantities, place an order, cancel an order that is not delivered yet |

The tabs are built from `Authorization.can(action)`, so the role of the logged-in user
decides what appears.

## Where things are

```
src/project/
  Main.java                 the one entry point: data files, then the login window
  Mavenproject1.java        old console demo, run it with: java -cp build src.project.Main --demo
  User.java                 abstract parent: Admin, Employee, Customer
  Admin.java  Employee.java  Customer.java
  Product.java  Category.java  Cart.java  CartItem.java  Order.java  OrderItem.java
  FileManager.java          reads and writes the five files (UTF-8, one folder)
  Authorization.java        which role may do which action
  LoginFrame.java  DashboardFrame.java
  ProductsPanel.java  CartPanel.java  OrdersPanel.java  UsersPanel.java  ReportsPanel.java
```

## Opening it in an IDE

The sources live in `src/project/` and their package is `src.project`, so the **repository
root** is the source root.

- IntelliJ IDEA: open the repository folder as a project, then run `src.project.Main`.
- Eclipse / NetBeans: create a Java project whose location is this folder, and make sure the
  project encoding is UTF-8 (Window > Preferences > General > Workspace > Text file encoding).
- Run configuration: main class `src.project.Main`, working directory anywhere.

If the IDE shows "package src.project does not correspond to the file path", it is treating
`src/` as the source root; point it at the repository root instead.
