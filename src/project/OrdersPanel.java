package src.project;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
 * Orders tab.
 * Employee: sees every order and moves it through PENDING -> CONFIRMED -> DELIVERED,
 *           or cancels it (confirmOrder, setOrderpending, markOrderDelivered, cancelOrder).
 * Admin:    read-only list, filtered with getOrdersByStatus.
 * Customer: only their own orders (viewMyOrders).
 */
public class OrdersPanel extends JPanel implements Reloadable {

    private static final long serialVersionUID = 1L;

    private final User user;
    private final boolean canChangeStatus;

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField codeField = new JTextField(10);
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"ALL", Order.PENDING, Order.CONFIRMED, Order.DELIVERED, Order.CANCELED});

    public OrdersPanel(User user) {
        this.user = user;
        this.canChangeStatus = Authorization.can("UPDATE_ORDER_STATUS");
        setLayout(new BorderLayout());

        model = new DefaultTableModel(
                new Object[]{"Order", "Customer", "Date", "Total", "Status", "Items"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setWidths(90, 120, 110, 100, 110, 320);

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        if (canChangeStatus) {
            add(buildActions(), BorderLayout.SOUTH);
        } else if (user instanceof Customer && Authorization.can("CANCEL_ORDER")) {
            add(buildCustomerActions(), BorderLayout.SOUTH);
        }
        refresh();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(new JLabel("Status:"));
        bar.add(statusBox);
        statusBox.addActionListener(e -> refresh());
        bar.add(new JLabel("Order code:"));
        bar.add(codeField);
        JButton findButton = new JButton("Find");
        findButton.addActionListener(e -> findByCode());
        bar.add(findButton);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            codeField.setText("");
            refresh();
        });
        bar.add(refreshButton);
        codeField.addActionListener(e -> findByCode());
        return bar;
    }

    private JPanel buildActions() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(javax.swing.BorderFactory.createTitledBorder("Change status of the selected order"));
        JButton confirmButton = new JButton("Confirm");
        confirmButton.addActionListener(e -> changeStatus(Order.CONFIRMED));
        JButton pendingButton = new JButton("Set pending");
        pendingButton.addActionListener(e -> changeStatus(Order.PENDING));
        JButton deliveredButton = new JButton("Mark delivered");
        deliveredButton.addActionListener(e -> changeStatus(Order.DELIVERED));
        JButton cancelButton = new JButton("Cancel order");
        cancelButton.addActionListener(e -> changeStatus(Order.CANCELED));
        bar.add(confirmButton);
        bar.add(pendingButton);
        bar.add(deliveredButton);
        bar.add(cancelButton);
        return bar;
    }

    /** The bar a customer gets: cancel one of their own orders (Customer.cancelOrder). */
    private JPanel buildCustomerActions() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(javax.swing.BorderFactory.createTitledBorder("Your order"));
        JButton cancelButton = new JButton("Cancel my order");
        cancelButton.addActionListener(e -> cancelMyOrder());
        bar.add(cancelButton);
        bar.add(new JLabel("A delivered order cannot be cancelled."));
        return bar;
    }

    private void cancelMyOrder() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick an order from the table first.",
                    "Orders", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = String.valueOf(model.getValueAt(row, 0));
        int answer = JOptionPane.showConfirmDialog(this,
                "Cancel order " + code + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        if (!((Customer) user).cancelOrder(code)) {
            JOptionPane.showMessageDialog(this,
                    "Order " + code + " was not cancelled: it is already delivered or cancelled.",
                    "Orders", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    /** Called when the user switches to this tab, so an order placed in the Cart tab shows up. */
    @Override
    public void reload() {
        refresh();
    }

    private String selectedStatus() {
        return String.valueOf(statusBox.getSelectedItem());
    }

    /** Asks the right class for the list, so every button calls a real project method. */
    private ArrayList<Order> loadOrders() {
        String status = selectedStatus();
        if (user instanceof Employee) {
            Employee employee = (Employee) user;
            return "ALL".equals(status) ? employee.listOrders() : employee.getOrderByStatus(status);
        }
        if (user instanceof Admin) {
            Admin admin = (Admin) user;
            return "ALL".equals(status) ? FileManager.loadOrders() : admin.getOrdersByStatus(status);
        }
        if (user instanceof Customer) {
            ArrayList<Order> mine = ((Customer) user).viewMyOrders();
            if ("ALL".equals(status)) {
                return mine;
            }
            ArrayList<Order> filtered = new ArrayList<>();
            for (Order o : mine) {
                if (o.getStatus().equals(status)) {
                    filtered.add(o);
                }
            }
            return filtered;
        }
        return new ArrayList<>();
    }

    private void refresh() {
        fillTable(loadOrders());
    }

    private void findByCode() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) {
            refresh();
            return;
        }
        if (user instanceof Employee) {
            Order found = ((Employee) user).searchOrderByCode(code);
            ArrayList<Order> list = new ArrayList<>();
            if (found != null) {
                list.add(found);
            }
            fillTable(list);
            return;
        }
        ArrayList<Order> matches = new ArrayList<>();
        for (Order o : loadOrders()) {
            if (o.getOrderCode().equalsIgnoreCase(code)) {
                matches.add(o);
            }
        }
        fillTable(matches);
    }

    private void fillTable(ArrayList<Order> orders) {
        model.setRowCount(0);
        for (Order o : orders) {
            StringBuilder items = new StringBuilder();
            for (OrderItem item : o.getItems()) {
                if (items.length() > 0) {
                    items.append(", ");
                }
                items.append(item.getProductCode()).append(" x").append(item.getQuantity());
            }
            model.addRow(new Object[]{o.getOrderCode(), o.getCustomerId(), o.getOrderDate(),
                o.getTotalAmount(), o.getStatus(), items.toString()});
        }
    }

    private void changeStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick an order from the table first.",
                    "Orders", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = String.valueOf(model.getValueAt(row, 0));
        String current = String.valueOf(model.getValueAt(row, 4));

        if (newStatus.equals(Order.CANCELED)) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Cancel order " + code + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        if (newStatus.equals(current)) {
            JOptionPane.showMessageDialog(this, "Order " + code + " is already " + current + ".",
                    "Orders", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Employee employee = (Employee) user;
        boolean done;
        if (newStatus.equals(Order.CONFIRMED)) {
            done = employee.confirmOrder(code);
        } else if (newStatus.equals(Order.PENDING)) {
            done = employee.setOrderpending(code);
        } else if (newStatus.equals(Order.DELIVERED)) {
            done = employee.markOrderDelivered(code);
        } else {
            done = employee.cancelOrder(code);
        }

        if (!done) {
            JOptionPane.showMessageDialog(this,
                    "Order " + code + " was not changed: it was not found, or it is already delivered.",
                    "Orders", JOptionPane.WARNING_MESSAGE);
        }
        refresh();
    }

    /** Gives the columns readable widths instead of one wide column each. */
    private void setWidths(int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
