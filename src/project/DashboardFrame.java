package src.project;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Main window after login. The tabs a user gets depend on Authorization.can(),
 * which reads the role of the current user:
 *   admin    -> Products, Orders, Users, Reports
 *   employee -> Products (view only), Orders (can change status)
 *   customer -> Products (add to cart), Cart, Orders (own orders only)
 */
public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public DashboardFrame(User user) {
        setTitle("PL2 Store - " + user.getName() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        final JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", new ProductsPanel(user));
        if (Authorization.can("USE_CART")) {
            tabs.addTab("Cart", new CartPanel((Customer) user));
        }
        if (Authorization.can("VIEW_ORDERS") || Authorization.can("VIEW_MY_ORDERS")) {
            tabs.addTab("Orders", new OrdersPanel(user));
        }
        if (Authorization.can("MANAGE_USERS")) {
            tabs.addTab("Users", new UsersPanel((Admin) user));
        }
        if (Authorization.can("VIEW_REPORTS")) {
            tabs.addTab("Reports", new ReportsPanel((Admin) user));
        }
        // refresh the tab that is opened, so a change made in one tab shows up in the others
        tabs.addChangeListener(e -> {
            Component open = tabs.getSelectedComponent();
            if (open instanceof Reloadable) {
                ((Reloadable) open).reload();
            }
        });
        add(tabs, BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        top.add(new JLabel("Signed in as " + user.getName() + "  |  role: " + user.getRole()));
        JButton logout = new JButton("Log out");
        logout.addActionListener(e -> {
            user.logout();
            Authorization.setCurrentUser(null);
            new LoginFrame().setVisible(true);
            dispose();
        });
        top.add(logout);
        add(top, BorderLayout.NORTH);
    }
}
