# PL2 - what changed

## Round 2 (2026-12-15): works from a clean clone

What was wrong after the GUI was pushed:

1. The data files had to be copied from `sample-data/` by hand, so a fresh clone showed
   empty tables everywhere and only one account (the admin).
2. The five data files were written to whatever folder the program was started from, so the
   GUI and a terminal in another folder saw two different shops.
3. `Mavenproject1` still had its own `main`, so it was not clear which class starts the app.
4. `Customer.openDashboard()` was an empty TODO: a customer logged in and nothing opened.
5. There was no cart screen at all, so a customer could not place an order.
6. Compiling by hand needed `-encoding UTF-8` because three files carry Arabic comments.

### New files

| File | What it does |
|---|---|
| `run.sh`, `run.bat` | build and run with one command (they pass `-encoding UTF-8`) |
| `src/project/CartPanel.java` | the Cart tab: the cart, quantity, remove, place order. Calls `viewCart`, `updateCartQuantity`, `removeFromCart`, `placeOrder` from `Customer` |
| `src/project/Reloadable.java` | one-method interface so a tab refreshes when the user switches to it |

### Changed files (with the owner of the class)

| File | Owner | Change |
|---|---|---|
| `FileManager.java` | Shrouk | The five files now live in one `data/` folder next to `build/`, found from the compiled class location, and can be moved with `-Dpl2.data.dir`. Files are read and written as UTF-8. `initFiles()` creates the folder and writes the demo data (admin, employee, two customers, three categories, five products, three orders) when a file is missing or empty. The parsing and the `split(",", -1)` fixes from round 1 are untouched. |
| `Customer.java` | Sondos | `openDashboard()` opens the dashboard (it was an empty `//todo`). Nothing else changed. |
| `Mavenproject1.java` | - | `main()` became `runDemo()`: one entry point only. Run it with `java -cp build src.project.Main --demo`. |
| `Main.java` | - | single entry point, prints the data folder, `--demo` runs the console demo, and a clear message instead of a stack trace when there is no screen. |
| `DashboardFrame.java` | - | adds the Cart tab for a customer, and refreshes the tab that is opened. |
| `LoginFrame.java` | - | lists the three demo accounts under the Login button. |
| `ProductsPanel.java` | - | customers get an "Add to cart" bar (`Customer.addToCart`). |
| `OrdersPanel.java` | - | customers get "Cancel my order" (`Customer.cancelOrder`); a refused status change says why. |
| `UsersPanel.java`, `ReportsPanel.java` | - | refresh when the tab is opened; Reports shows the sales total straight away instead of an empty table. |
| `README.md` | - | one-command run, the accounts, where the data lives, how to open the project in an IDE. |
| `.gitignore` | - | ignores `data/` and `build/` instead of the files at the repository root. |
| `src/project/README.md` | - | deleted: it repeated the root README. |

`sample-data/` stays as the same demo data, for resetting a `data/` folder by hand.

### What was checked

Compiled with `javac -encoding UTF-8 -Xlint:all`: no errors, no warnings. Then the GUI was
driven under a virtual display with a small harness that logs in as each role, opens every
tab, clicks every button and screenshots the result:

- admin: 4 tabs, 5 demo products and 3 demo orders on the first run, added product P9 through
  the form, set its stock, searched, added customer U200, and every Reports button returned
  numbers;
- employee: 2 tabs, O002 PENDING -> CONFIRMED -> DELIVERED, a delivered order refused to be
  cancelled, cancelling O003 put P3 back in stock (4 -> 5);
- customer: 3 tabs, added 2 headphones to the cart, changed it to 3, placed order O004
  (P2 stock 25 -> 22), saw it in Orders, cancelled it (stock back to 25).

24 checks passed, no exceptions, no error dialogs. The data folder was created next to the
repository root even when the program was started from another folder.

### Still open (left alone on purpose)

1. Passwords are plain text in `users.txt`. Fine for the course, worth one line in the discussion.
2. `Authorization.java`, `Customer.java` and `Product.java` keep their Arabic comments, so a
   compiler that does not use UTF-8 stops with "unmappable character". `run.sh` and `run.bat`
   pass `-encoding UTF-8`; IntelliJ, NetBeans and JDK 18+ are UTF-8 by default.
3. `Admin.openDashboard()` still carries the joke comment its author left in it.
4. An admin can delete their own account or the last admin; nothing stops it.
