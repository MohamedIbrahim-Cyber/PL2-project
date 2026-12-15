package src.project;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Products tab.
 * Everyone can look at the products. Only an admin gets the form that adds,
 * updates and deletes them, because those methods (addProduct, updateProduct,
 * deleteProduct, updateStock) live in the Admin class.
 */
public class ProductsPanel extends JPanel implements Reloadable {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final boolean editable;

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = new JTextField(16);

    // Form fields, used only when editable is true.
    private final JTextField codeField = new JTextField(8);
    private final JTextField nameField = new JTextField(12);
    private final JTextField descField = new JTextField(14);
    private final JTextField priceField = new JTextField(7);
    private final JTextField qtyField = new JTextField(5);
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private ArrayList<Category> categories = new ArrayList<>();

    // Used only for a customer: how many of the selected product to put in the cart.
    private final JTextField cartQuantityField = new JTextField(4);

    public ProductsPanel(User user) {
        this.user = user;
        this.editable = Authorization.can("MANAGE_PRODUCTS");
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new Object[]{"Code", "Name", "Description", "Price", "Quantity", "Category"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
        setWidths(70, 150, 280, 90, 90, 90);

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        if (editable) {
            add(buildForm(), BorderLayout.SOUTH);
        } else if (user instanceof Customer) {
            add(buildCustomerBar(), BorderLayout.SOUTH);
        }
        refresh();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(new JLabel("Search by name:"));
        bar.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> search());
        bar.add(searchButton);
        JButton showAllButton = new JButton("Show all");
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        bar.add(showAllButton);
        searchField.addActionListener(e -> search());
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createTitledBorder("Product (admin only)"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0;
        g.gridx = 0;
        form.add(new JLabel("Code:"), g);
        g.gridx = 1;
        form.add(codeField, g);
        g.gridx = 2;
        form.add(new JLabel("Name:"), g);
        g.gridx = 3;
        form.add(nameField, g);
        g.gridx = 4;
        form.add(new JLabel("Price:"), g);
        g.gridx = 5;
        form.add(priceField, g);

        g.gridy = 1;
        g.gridx = 0;
        form.add(new JLabel("Description:"), g);
        g.gridx = 1;
        g.gridwidth = 3;
        form.add(descField, g);
        g.gridwidth = 1;
        g.gridx = 4;
        form.add(new JLabel("Quantity:"), g);
        g.gridx = 5;
        form.add(qtyField, g);

        g.gridy = 2;
        g.gridx = 0;
        form.add(new JLabel("Category:"), g);
        g.gridx = 1;
        form.add(categoryBox, g);

        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addProduct());
        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> updateProduct());
        JButton stockButton = new JButton("Set stock");
        stockButton.addActionListener(e -> updateStock());
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteProduct());
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());

        g.gridx = 2;
        form.add(addButton, g);
        g.gridx = 3;
        form.add(updateButton, g);
        g.gridx = 4;
        form.add(stockButton, g);
        g.gridx = 5;
        form.add(deleteButton, g);
        g.gridx = 6;
        form.add(clearButton, g);
        return form;
    }

    /** The bar a customer gets: pick a product in the table, say how many, add it to the cart. */
    private JPanel buildCustomerBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(javax.swing.BorderFactory.createTitledBorder("Add to cart"));
        bar.add(new JLabel("Quantity:"));
        bar.add(cartQuantityField);
        JButton addButton = new JButton("Add to cart");
        addButton.addActionListener(e -> addToCart());
        bar.add(addButton);
        bar.add(new JLabel("Pick a product in the table first."));
        return bar;
    }

    private void addToCart() {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Pick a product in the table first.");
            return;
        }
        String code = String.valueOf(model.getValueAt(row, 0));
        try {
            int quantity = Integer.parseInt(cartQuantityField.getText().trim());
            if (((Customer) user).addToCart(code, quantity)) {
                cartQuantityField.setText("");
                JOptionPane.showMessageDialog(this,
                        quantity + " x " + code + " added to the cart. Open the Cart tab to order.",
                        "Add to cart", JOptionPane.INFORMATION_MESSAGE);
            } else {
                warn("Not added. The quantity must be more than 0 and the stock must cover "
                        + "what is already in the cart.");
            }
        } catch (NumberFormatException ex) {
            warn("Quantity must be a whole number.");
        }
    }

    /** Called when the user switches to this tab, so a stock change from an order shows up. */
    @Override
    public void reload() {
        refresh();
    }

    /** Loads the categories into the combo box (admin only) and shows every product. */
    private void refresh() {
        if (editable) {
            categories = ((Admin) user).listCategories();
            categoryBox.removeAllItems();
            for (Category c : categories) {
                categoryBox.addItem(c.getCategoryId() + " - " + c.getName());
            }
        }
        fillTable(allProducts());
    }

    /** The admin has listProducts(); everybody else reads the file directly. */
    private ArrayList<Product> allProducts() {
        if (user instanceof Admin) {
            return ((Admin) user).listProducts();
        }
        return FileManager.loadProducts();
    }

    private void search() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            refresh();
            return;
        }
        if (user instanceof Admin) {
            fillTable(((Admin) user).searchProduct(text));
            return;
        }
        ArrayList<Product> found = new ArrayList<>();
        for (Product p : FileManager.loadProducts()) {
            if (p.getName().toLowerCase().contains(text.toLowerCase())) {
                found.add(p);
            }
        }
        fillTable(found);
    }

    private void fillTable(ArrayList<Product> products) {
        model.setRowCount(0);
        for (Product p : products) {
            model.addRow(new Object[]{p.getProductCode(), p.getName(), p.getDescription(),
                p.getPrice(), p.getAvailableQuantity(), p.getCategoryId()});
        }
    }

    private void fillFormFromTable() {
        if (!editable) {
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        codeField.setText(String.valueOf(model.getValueAt(row, 0)));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        descField.setText(String.valueOf(model.getValueAt(row, 2)));
        priceField.setText(String.valueOf(model.getValueAt(row, 3)));
        qtyField.setText(String.valueOf(model.getValueAt(row, 4)));
        String categoryId = String.valueOf(model.getValueAt(row, 5));
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getCategoryId().equals(categoryId)) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private String selectedCategoryId() {
        int index = categoryBox.getSelectedIndex();
        if (index < 0 || index >= categories.size()) {
            return null;
        }
        return categories.get(index).getCategoryId();
    }

    private void addProduct() {
        try {
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();
            String description = descField.getText().trim();
            String categoryId = selectedCategoryId();
            if (code.isEmpty() || name.isEmpty() || description.isEmpty() || categoryId == null) {
                warn("Code, name, description and category are required.");
                return;
            }
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(qtyField.getText().trim());

            Product p = new Product(code, name, description, price, quantity, categoryId);
            if (((Admin) user).addProduct(p)) {
                refresh();
                clearForm();
            } else {
                warn("Product not added: the code is already used or the category does not exist.");
            }
        } catch (NumberFormatException ex) {
            warn("Price and quantity must be numbers.");
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        }
    }

    private void updateProduct() {
        try {
            String code = codeField.getText().trim();
            if (code.isEmpty()) {
                warn("Pick a product from the table first.");
                return;
            }
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(qtyField.getText().trim());
            boolean ok = ((Admin) user).updateProduct(code, nameField.getText().trim(),
                    descField.getText().trim(), price, quantity, selectedCategoryId());
            if (ok) {
                refresh();
            } else {
                warn("Product not updated. Check the price, quantity and category.");
            }
        } catch (NumberFormatException ex) {
            warn("Price and quantity must be numbers.");
        }
    }

    private void updateStock() {
        try {
            String code = codeField.getText().trim();
            int quantity = Integer.parseInt(qtyField.getText().trim());
            if (((Admin) user).updateStock(code, quantity)) {
                refresh();
            } else {
                warn("Stock not updated. Check the code and the quantity.");
            }
        } catch (NumberFormatException ex) {
            warn("Quantity must be a number.");
        }
    }

    private void deleteProduct() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) {
            warn("Pick a product from the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete product " + code + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION && ((Admin) user).deleteProduct(code)) {
            refresh();
            clearForm();
        }
    }

    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        descField.setText("");
        priceField.setText("");
        qtyField.setText("");
        table.clearSelection();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Products", JOptionPane.WARNING_MESSAGE);
    }

    /** Gives the columns readable widths instead of one wide column each. */
    private void setWidths(int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
