package src.project;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Reports tab, admin only. It calls calculateTotalSales, getOrdersByDate,
 * getLowStockProducts and getMostOrderedProducts from the Admin class.
 */
public class ReportsPanel extends JPanel implements Reloadable {

    private static final long serialVersionUID = 1L;

    private final Admin admin;

    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel summary = new JLabel(" ");

    private final JTextField fromField = new JTextField(9);
    private final JTextField toField = new JTextField(9);
    private final JTextField thresholdField = new JTextField(4);
    private final JTextField topField = new JTextField(4);

    public ReportsPanel(Admin admin) {
        this.admin = admin;
        setLayout(new BorderLayout());

        LocalDate today = LocalDate.now();
        fromField.setText(today.withDayOfMonth(1).toString());
        toField.setText(today.toString());
        thresholdField.setText("5");
        topField.setText("3");

        model = new DefaultTableModel(new Object[]{""}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(22);

        add(buildControls(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        summary.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 8, 8));
        add(summary, BorderLayout.SOUTH);

        // show a number as soon as the tab opens instead of an empty table
        showSalesTotal();
    }

    /** Called when the user switches to this tab, so the totals follow the latest orders. */
    @Override
    public void reload() {
        showSalesTotal();
    }

    private JPanel buildControls() {
        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        firstRow.add(new JLabel("From (yyyy-mm-dd):"));
        firstRow.add(fromField);
        firstRow.add(new JLabel("To:"));
        firstRow.add(toField);
        JButton salesButton = new JButton("Sales total");
        salesButton.addActionListener(e -> showSalesTotal());
        firstRow.add(salesButton);
        JButton ordersButton = new JButton("Orders in range");
        ordersButton.addActionListener(e -> showOrdersInRange());
        firstRow.add(ordersButton);

        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        secondRow.add(new JLabel("Low stock at or below:"));
        secondRow.add(thresholdField);
        JButton lowStockButton = new JButton("Low stock");
        lowStockButton.addActionListener(e -> showLowStock());
        secondRow.add(lowStockButton);
        secondRow.add(new JLabel("   Top N products:"));
        secondRow.add(topField);
        JButton topButton = new JButton("Most ordered");
        topButton.addActionListener(e -> showMostOrdered());
        secondRow.add(topButton);

        JPanel controls = new JPanel(new GridLayout(2, 1));
        controls.add(firstRow);
        controls.add(secondRow);
        return controls;
    }

    private LocalDate readDate(JTextField field, String label) {
        try {
            return LocalDate.parse(field.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(label + " must look like 2026-12-01.");
        }
    }

    private void showSalesTotal() {
        try {
            LocalDate from = readDate(fromField, "From");
            LocalDate to = readDate(toField, "To");
            double total = admin.calculateTotalSales(from, to);
            model.setColumnIdentifiers(new Object[]{"Report"});
            model.setRowCount(0);
            model.addRow(new Object[]{"Delivered sales from " + from + " to " + to});
            summary.setText("Total delivered sales: " + total);
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        }
    }

    private void showOrdersInRange() {
        try {
            LocalDate from = readDate(fromField, "From");
            LocalDate to = readDate(toField, "To");
            ArrayList<Order> orders = admin.getOrdersByDate(from, to);
            model.setColumnIdentifiers(new Object[]{"Order", "Customer", "Date", "Total", "Status"});
            model.setRowCount(0);
            double total = 0;
            for (Order o : orders) {
                model.addRow(new Object[]{o.getOrderCode(), o.getCustomerId(), o.getOrderDate(),
                    o.getTotalAmount(), o.getStatus()});
                total += o.getTotalAmount();
            }
            summary.setText(orders.size() + " order(s) in range, value " + total);
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        }
    }

    private void showLowStock() {
        try {
            int threshold = Integer.parseInt(thresholdField.getText().trim());
            ArrayList<Product> products = admin.getLowStockProducts(threshold);
            model.setColumnIdentifiers(new Object[]{"Code", "Name", "Quantity left", "Price"});
            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{p.getProductCode(), p.getName(),
                    p.getAvailableQuantity(), p.getPrice()});
            }
            summary.setText(products.size() + " product(s) with quantity <= " + threshold);
        } catch (NumberFormatException ex) {
            warn("The low stock threshold must be a whole number.");
        }
    }

    private void showMostOrdered() {
        try {
            int top = Integer.parseInt(topField.getText().trim());
            ArrayList<Product> products = admin.getMostOrderedProducts(top);
            model.setColumnIdentifiers(new Object[]{"Code", "Name", "Price", "Quantity left"});
            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{p.getProductCode(), p.getName(),
                    p.getPrice(), p.getAvailableQuantity()});
            }
            summary.setText(products.size() + " most ordered product(s), cancelled orders not counted");
        } catch (NumberFormatException ex) {
            warn("Top N must be a whole number.");
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Reports", JOptionPane.WARNING_MESSAGE);
    }
}
