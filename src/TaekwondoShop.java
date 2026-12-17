import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class TaekwondoShop extends JFrame {

    private static final String URL =
            "jdbc:sqlserver://localhost:" + System.getProperty("sql.port", "61247") + ";"
            + "databaseName=taekwondoshop;"
            + "integratedSecurity=true;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Brand", "Price", "Qty"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel("Ready");

    public TaekwondoShop() {
        setTitle("Taekwondo Equipment Shop");
        setSize(820, 470);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(main);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        JLabel title = new JLabel("Taekwondo Equipment Shop", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel author = new JLabel("Огнян Начев | Факултетен номер: 24180076",
                SwingConstants.CENTER);
        heading.add(title);
        heading.add(author);
        main.add(heading, BorderLayout.NORTH);

        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton add = new JButton("Create new");
        JButton edit = new JButton("Edit row");
        JButton delete = new JButton("Delete row");
        JButton refresh = new JButton("Refresh table");

        add.addActionListener(e -> changeProduct(false));
        edit.addActionListener(e -> changeProduct(true));
        delete.addActionListener(e -> deleteProduct());
        refresh.addActionListener(e -> refreshTable());

        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        main.add(bottom, BorderLayout.SOUTH);

        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(exit);
        JMenu data = new JMenu("Data");
        JMenuItem reload = new JMenuItem("Refresh");
        reload.addActionListener(e -> refreshTable());
        data.add(reload);
        menuBar.add(file);
        menuBar.add(data);
        setJMenuBar(menuBar);

        refreshTable();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    private void refreshTable() {
        String sql = "SELECT id, name, brand, price, qty FROM dbo.equipment ORDER BY id";

        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            model.setRowCount(0);

            while (result.next()) {
                model.addRow(new Object[]{
                        result.getInt("id"),
                        result.getString("name"),
                        result.getString("brand"),
                        result.getBigDecimal("price"),
                        result.getInt("qty")
                });
            }

            status.setText("Products: " + model.getRowCount());
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void changeProduct(boolean editing) {
        int row = table.getSelectedRow();

        if (editing && row == -1) {
            showError("Select a product first.");
            return;
        }

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField brand = new JTextField();
        JTextField price = new JTextField();
        JTextField qty = new JTextField();

        if (editing) {
            id.setText(model.getValueAt(row, 0).toString());
            id.setEditable(false);
            name.setText(model.getValueAt(row, 1).toString());
            brand.setText(model.getValueAt(row, 2).toString());
            price.setText(model.getValueAt(row, 3).toString());
            qty.setText(model.getValueAt(row, 4).toString());
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("ID:"));
        form.add(id);
        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(new JLabel("Brand:"));
        form.add(brand);
        form.add(new JLabel("Price:"));
        form.add(price);
        form.add(new JLabel("Quantity:"));
        form.add(qty);

        int answer = JOptionPane.showConfirmDialog(this, form,
                editing ? "Edit product" : "Create new product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int productId = Integer.parseInt(id.getText().trim());
            String productName = name.getText().trim();
            String productBrand = brand.getText().trim();
            BigDecimal productPrice = new BigDecimal(price.getText().trim().replace(',', '.'));
            int productQty = Integer.parseInt(qty.getText().trim());

            if (productId <= 0 || productName.isEmpty() || productBrand.isEmpty()
                    || productName.length() > 100 || productBrand.length() > 100
                    || productPrice.signum() < 0 || productPrice.stripTrailingZeros().scale() > 2
                    || productPrice.compareTo(new BigDecimal("99999999.99")) > 0
                    || productQty < 0) {
                showError("Enter valid product details. Price must have up to 2 decimal places.");
                return;
            }

            String sql;

            if (editing) {
                sql = "UPDATE dbo.equipment SET name=?, brand=?, price=?, qty=? WHERE id=?";
            } else {
                sql = "INSERT INTO dbo.equipment (name, brand, price, qty, id) VALUES (?, ?, ?, ?, ?)";
            }

            try (Connection connection = connect();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, productName);
                statement.setString(2, productBrand);
                statement.setBigDecimal(3, productPrice);
                statement.setInt(4, productQty);
                statement.setInt(5, productId);

                int changed = statement.executeUpdate();
                if (changed == 0) {
                    showError("Product not found.");
                }

                refreshTable();
            }
        } catch (NumberFormatException e) {
            showError("ID and quantity must be whole numbers. Price must be a number.");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();

        if (row == -1) {
            showError("Select a product first.");
            return;
        }

        int id = (Integer) model.getValueAt(row, 0);

        int answer = JOptionPane.showConfirmDialog(this,
                "Delete the selected product?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM dbo.equipment WHERE id=?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
            refreshTable();

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaekwondoShop().setVisible(true));
    }
}
