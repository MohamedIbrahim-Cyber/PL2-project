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
 * Users tab, admin only. It calls addUser, updateUser, deleteUser, listUsers,
 * searchUserById and searchUserByName from the Admin class.
 */
public class UsersPanel extends JPanel implements Reloadable {

    private static final long serialVersionUID = 1L;

    private final Admin admin;

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = new JTextField(14);

    private final JTextField idField = new JTextField(8);
    private final JTextField nameField = new JTextField(12);
    private final JTextField emailField = new JTextField(14);
    private final JTextField passwordField = new JTextField(10);
    private final JTextField phoneField = new JTextField(10);
    private final JTextField addressField = new JTextField(14);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"CUSTOMER", "EMPLOYEE", "ADMIN"});

    public UsersPanel(Admin admin) {
        this.admin = admin;
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new Object[]{"Id", "Name", "Email", "Role"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
        setWidths(90, 200, 240, 110);

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(new JLabel("Search by name:"));
        bar.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchByName());
        bar.add(searchButton);
        JButton byIdButton = new JButton("Find by id");
        byIdButton.addActionListener(e -> searchById());
        bar.add(byIdButton);
        JButton showAllButton = new JButton("Show all");
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        bar.add(showAllButton);
        searchField.addActionListener(e -> searchByName());
        return bar;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createTitledBorder("User"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0;
        g.gridx = 0;
        form.add(new JLabel("Id:"), g);
        g.gridx = 1;
        form.add(idField, g);
        g.gridx = 2;
        form.add(new JLabel("Name:"), g);
        g.gridx = 3;
        form.add(nameField, g);
        g.gridx = 4;
        form.add(new JLabel("Role:"), g);
        g.gridx = 5;
        form.add(roleBox, g);

        g.gridy = 1;
        g.gridx = 0;
        form.add(new JLabel("Email:"), g);
        g.gridx = 1;
        form.add(emailField, g);
        g.gridx = 2;
        form.add(new JLabel("Password:"), g);
        g.gridx = 3;
        form.add(passwordField, g);

        g.gridy = 2;
        g.gridx = 0;
        form.add(new JLabel("Phone:"), g);
        g.gridx = 1;
        form.add(phoneField, g);
        g.gridx = 2;
        form.add(new JLabel("Address:"), g);
        g.gridx = 3;
        form.add(addressField, g);

        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addUser());
        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> updateUser());
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteUser());
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());

        g.gridx = 4;
        form.add(addButton, g);
        g.gridx = 5;
        form.add(updateButton, g);
        g.gridy = 3;
        g.gridx = 4;
        form.add(deleteButton, g);
        g.gridx = 5;
        form.add(clearButton, g);
        return form;
    }

    /** Called when the user switches to this tab, so a new user shows up. */
    @Override
    public void reload() {
        refresh();
    }

    private void refresh() {
        fillTable(admin.listUsers());
    }

    private void searchByName() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            refresh();
            return;
        }
        fillTable(admin.searchUserByName(text));
    }

    private void searchById() {
        String id = searchField.getText().trim();
        if (id.isEmpty()) {
            warn("Type an id in the search box first.");
            return;
        }
        User found = admin.searchUserById(id);
        ArrayList<User> list = new ArrayList<>();
        if (found != null) {
            list.add(found);
        }
        fillTable(list);
    }

    private void fillTable(ArrayList<User> users) {
        model.setRowCount(0);
        for (User u : users) {
            model.addRow(new Object[]{u.getUserId(), u.getName(), u.getEmail(), u.getRole()});
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText(String.valueOf(model.getValueAt(row, 0)));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        emailField.setText(String.valueOf(model.getValueAt(row, 2)));
        String role = String.valueOf(model.getValueAt(row, 3));
        roleBox.setSelectedItem(role);
        passwordField.setText("");
        phoneField.setText("");
        addressField.setText("");
        User full = admin.searchUserById(idField.getText().trim());
        if (full instanceof Customer) {
            phoneField.setText(((Customer) full).getPhone());
            addressField.setText(((Customer) full).getAddress());
        }
    }

    private void addUser() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String role = String.valueOf(roleBox.getSelectedItem());

        if (id.isEmpty() || name.isEmpty() || email.isEmpty()) {
            warn("Id, name and email are required.");
            return;
        }
        // The password must not be empty: FileManager.loadUsers() splits a saved line on
        // "," and Java drops a trailing empty field, so a line ending with an empty
        // password comes back with one field too few and the next load fails.
        if (password.trim().isEmpty()) {
            warn("The password must not be empty.");
            return;
        }
        if (name.contains(",") || email.contains(",")) {
            warn("Name and email must not contain a comma, because the users file is comma separated.");
            return;
        }

        User newUser;
        if ("ADMIN".equals(role)) {
            newUser = new Admin(id, name, email, password);
        } else if ("EMPLOYEE".equals(role)) {
            newUser = new Employee(id, name, email, password);
        } else {
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            if (phone.isEmpty() || address.isEmpty()) {
                warn("A customer needs a phone and an address.");
                return;
            }
            newUser = new Customer(id, name, email, password, phone, address);
        }

        if (admin.addUser(newUser)) {
            refresh();
            clearForm();
        } else {
            warn("User not added: that id is already used.");
        }
    }

    private void updateUser() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            warn("Pick a user from the table first.");
            return;
        }
        if (passwordField.getText().trim().isEmpty()) {
            warn("Type the password to save. The users file always stores a password.");
            return;
        }
        boolean ok = admin.updateUser(id, nameField.getText().trim(),
                emailField.getText().trim(), passwordField.getText());
        if (ok) {
            refresh();
        } else {
            warn("User not updated. Check the id, name, email and password.");
        }
    }

    private void deleteUser() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            warn("Pick a user from the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete user " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION && admin.deleteUser(id)) {
            refresh();
            clearForm();
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        phoneField.setText("");
        addressField.setText("");
        table.clearSelection();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Users", JOptionPane.WARNING_MESSAGE);
    }

    /** Gives the columns readable widths instead of one wide column each. */
    private void setWidths(int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
