# PL2-project

E-commerce and order management system (Java Swing + text files).

## Run the GUI

From the repository root:

```
javac -encoding UTF-8 -d build src/project/*.java
java -cp build src.project.Main
```

`-encoding UTF-8` is needed because some source files contain Arabic comments.

The program reads and writes `users.txt`, `products.txt`, `categories.txt`, `orders.txt`
and `carts.txt` in the folder you start it from. `FileManager.initFiles()` creates them
on the first run and adds the default admin (`admin@mail.com` / `admin123`).

To start with demo data, copy the files from `sample-data/` into that folder first.

`Mavenproject1` is the old console demo; `Main` starts the GUI.

## Screens

- Login: email + password, checked with `User.login()`, then the role decides the dashboard.
- Dashboard tabs (decided by `Authorization.can()`):
  - Products: list and search for everyone; add / update / delete / set stock for the admin.
  - Orders: employees change the status, admins read, customers see their own orders.
  - Users: admin only (`addUser`, `updateUser`, `deleteUser`, `searchUserById`, `searchUserByName`).
  - Reports: admin only (`calculateTotalSales`, `getOrdersByDate`, `getLowStockProducts`, `getMostOrderedProducts`).
