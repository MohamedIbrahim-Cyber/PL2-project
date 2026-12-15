# PL2 - what changed

Base commit: `b27ce76` ("reallocated files to src/project directory").

The GUI files are new and touch nothing that existed. The fixes change four existing
files, and each one is listed with the owner who has to explain it.

## The GUI (new files)

New files, no existing class rewritten:

| File | What it does |
|---|---|
| `src/project/Main.java` | Entry point. `FileManager.initFiles()`, then the login screen. `Mavenproject1` stays as the old console demo. |
| `src/project/LoginFrame.java` | Email + password, checked with `User.login()`, then `Authorization.setCurrentUser()` and `openDashboard()`. |
| `src/project/DashboardFrame.java` | Main window. Tabs come from `Authorization.can(...)`: admin gets Products, Orders, Users, Reports; employee gets Products (view) and Orders (status buttons); customer gets Products (view) and their own orders. |
| `src/project/ProductsPanel.java` | Products: list and search for everybody, add / update / delete / set stock for the admin. |
| `src/project/OrdersPanel.java` | Orders: employee changes the status, admin reads, customer sees `viewMyOrders()`. |
| `src/project/UsersPanel.java` | Users, admin only. |
| `src/project/ReportsPanel.java` | Reports, admin only: sales total, orders in a date range, low stock, most ordered. |

Also added: `src/project/README.md` (build and run steps), `.gitignore` (the data files
the program writes at the repo root, plus `build/`), and `sample-data/` (a few users, categories,
products and orders so the screens are not empty in a demo).

Every button calls an existing method by name, so each owner can explain their own class.

## The fixes (existing files)

| File | Owner | Change |
|---|---|---|
| `FileManager.java` | Shrouk | `line.split(",")` became `line.split(",", -1)` in `loadUsers`, `loadProducts`, `loadCategories` and `loadOrders`, so a trailing empty field is kept instead of dropped. Each loader now skips a short line with a message instead of throwing `ArrayIndexOutOfBoundsException`, `loadProducts` and `loadOrders` also skip a line with a bad number or date, and `loadOrders` / `loadCart` check an item before splitting it. |
| `Customer.java` | Sondos | The constructor loads the saved cart with `FileManager.loadCart(userId)` instead of always starting empty, so carts survive a restart. `placeOrder()` now takes the ordered quantity out of the stock. `cancelOrder()` puts it back for a pending order as well as a confirmed one, because the stock now leaves at placement. `searchProduct(String)` uses `contains` like `Admin.searchProduct`. |
| `Employee.java` | Sondos | `cancelOrder()` now checks `isCancellable()` (a delivered order cannot be cancelled) and puts the items back in stock, the same way `Customer.cancelOrder()` does. `openDashboard()` opens the shared `DashboardFrame`. |
| `Admin.java` | Yassin / Mohamed | `openDashboard()` opens the shared `DashboardFrame`. Nothing else changed. |
| `LoginFrame.java` | new file | Calls `user.openDashboard()` instead of building the window itself, so the three `openDashboard()` methods are what actually open the dashboard. |

No `Employee_Dashboard` class was created: `DashboardFrame` already takes any `User` and builds
the tabs from the role, so the three `openDashboard()` bodies are one line each instead of a
fourth window class.

## Build and run

From the repository root:

```
javac -encoding UTF-8 -d build src/project/*.java
java -cp build src.project.Main
```

`-encoding UTF-8` is required: `Authorization.java` and `Customer.java` contain Arabic comments,
and javac on a non-UTF-8 locale stops with "unmappable character".

The program reads and writes `users.txt`, `products.txt`, `categories.txt`, `orders.txt` and
`carts.txt` in the folder it is started from. `FileManager.initFiles()` creates them on the first
run and adds the default admin (`admin@mail.com` / `admin123`). Copy `sample-data/*.txt` into that
folder to start with demo data.

## What was checked

Compiled with `-Xlint:all`: no errors, only the `serialVersionUID` lint notes on the Swing
classes. Ran the GUI under a virtual display and logged in as admin, employee and customer:
all four tabs open, the reports show values, an employee changed O002 from PENDING to CONFIRMED
and `orders.txt` was rewritten. A separate test program checked that: an admin saved with an
empty password loads again without crashing, a short line in each data file is skipped instead of
throwing, stock goes 10 -> 8 when 2 are ordered, a customer cancel of a pending order and an
employee cancel of a confirmed order both put the stock back, a delivered order cannot be
cancelled, the cart comes back after a reload, and `Customer.searchProduct("lap")` finds "Laptop".

## Still open (left alone on purpose)

1. Passwords are plain text in `users.txt`. Fine for the course, worth one line in the discussion.
2. `Mavenproject1` still has its own `main` (the old console demo). `Main` starts the GUI.
3. `Admin.openDashboard()` still carries the joke comment its author left in it. Clean it up before
   handing the project in if the doctor reads the code.
