package src.project;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Cart tab, customer only. It shows the cart the Customer object keeps for this
 * customer and calls its methods: addToCart() from the Products tab,
 * updateCartQuantity(), removeFromCart(), viewCart() and placeOrder() here.
 */
public class CartPanel extends JPanel implements Reloadable {

    private static final long serialVersionUID = 1L;

    private final Customer customer;

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField quantityField = new JTextField(4);
    private final JLabel totalLabel = new JLabel(" ");

    public CartPanel(Customer customer) {
        this.customer = customer;
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new Object[]{"Code", "Name", "Unit price", "Quantity", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillQuantityFromTable());
        setWidths(90, 220, 110, 90, 110);

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
        reload();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(new JLabel("Add a product from the Products tab, then come back here to order."));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> reload());
        bar.add(refreshButton);
        return bar;
    }

    private JPanel buildActions() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(javax.swing.BorderFactory.createTitledBorder("Selected item"));
        bar.add(new JLabel("Quantity:"));
        bar.add(quantityField);

        JButton updateButton = new JButton("Update quantity");
        updateButton.addActionListener(e -> updateQuantity());
        bar.add(updateButton);
        JButton removeButton = new JButton("Remove");
        removeButton.addActionListener(e -> removeItem());
        bar.add(removeButton);
        JButton clearButton = new JButton("Clear cart");
        clearButton.addActionListener(e -> clearCart());
        bar.add(clearButton);
        JButton orderButton = new JButton("Place order");
        orderButton.addActionListener(e -> placeOrder());
        bar.add(orderButton);

        totalLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 8, 8));
        panel.add(bar, BorderLayout.NORTH);
        panel.add(totalLabel, BorderLayout.SOUTH);
        return panel;
    }

    /** Fills the table from Customer.viewCart() and asks the products file for the prices. */
    @Override
    public void reload() {
        model.setRowCount(0);
        double total = 0;
        for (CartItem item : customer.viewCart()) {
            Product p = customer.viewProductDetails(item.getProductCode());
            String name = p == null ? "(product no longer exists)" : p.getName();
            double price = p == null ? 0 : p.getPrice();
            double subtotal = price * item.getQuantity();
            total += subtotal;
            model.addRow(new Object[]{item.getProductCode(), name, price, item.getQuantity(), subtotal});
        }
        totalLabel.setText("Total: " + total);
    }

    private void fillQuantityFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        quantityField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private String selectedCode() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return String.valueOf(model.getValueAt(row, 0));
    }

    private void updateQuantity() {
        String code = selectedCode();
        if (code == null) {
            warn("Pick an item from the cart first.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            if (customer.updateCartQuantity(code, quantity)) {
                reload();
            } else {
                warn("Quantity not changed. The product must still exist and the stock must cover the new quantity.");
            }
        } catch (NumberFormatException ex) {
            warn("Quantity must be a whole number.");
        }
    }

    private void removeItem() {
        String code = selectedCode();
        if (code == null) {
            warn("Pick an item from the cart first.");
            return;
        }
        if (customer.removeFromCart(code)) {
            reload();
        } else {
            warn("The item was not in the cart.");
        }
    }

    private void clearCart() {
        if (customer.viewCart().isEmpty()) {
            warn("The cart is already empty.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Remove every item from the cart?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        ArrayList<String> codes = new ArrayList<>();
        for (CartItem item : customer.viewCart()) {
            codes.add(item.getProductCode());
        }
        for (String code : codes) {
            customer.removeFromCart(code);
        }
        reload();
    }

    private void placeOrder() {
        Order order = customer.placeOrder();
        if (order == null) {
            JOptionPane.showMessageDialog(this,
                    "Nothing was ordered. The cart is empty, or a product was deleted or does not have enough stock.",
                    "Place order", JOptionPane.WARNING_MESSAGE);
            reload();
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Order " + order.getOrderCode() + " placed, total " + order.getTotalAmount()
                + ".\nYou can follow it in the Orders tab.",
                "Place order", JOptionPane.INFORMATION_MESSAGE);
        reload();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Cart", JOptionPane.WARNING_MESSAGE);
    }

    /** Gives the columns readable widths instead of one wide column each. */
    private void setWidths(int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
