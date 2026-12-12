import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.JCheckBox;

public class AppGui extends JFrame {
    private final SkincareQueries queries = new SkincareQueries();
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Products"}, 0);
    private final JTextArea output = new JTextArea(14, 65);
    private int currentUserId = -1;

    public AppGui() {
        setTitle("Skincare Database App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("My Profile", makeProfileTab());
        tabs.add("My Product Shelf", makeShelfTab());
        tabs.add("Discover Products", makeProductsTab());
        tabs.add("My Routines", makeRoutinesTab());
        
        add(tabs);

        loadProducts();
    }

    private void showError(Exception ex) {
        if (ex instanceof SQLException) {
            JOptionPane.showMessageDialog(this, SkincareQueries.friendlyError((SQLException) ex));
        } 
        else {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private int parsePositiveInt(String raw, String fieldName) {
        int val = Integer.parseInt(raw.trim());
        if (val <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0.");
        }
        return val;
    }

    private double parsePositiveDouble(String raw, String fieldName) {
        double val = Double.parseDouble(raw.trim());
        if (val <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than 0.");
        }
        return val;
    }

    void loadProducts() {
        tableModel.setRowCount(0);
        try {
            for (String item : queries.listProducts()) {
                tableModel.addRow(new Object[]{item});
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    //user profile:
    JPanel makeProfileTab() {
        JPanel tab = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        //if existing user
        JComboBox<String> userBox = new JComboBox<>();
        JButton selectBtn = new JButton("Select Profile");
        
        tab.add(new JLabel("Existing User:"));
        tab.add(userBox);
        tab.add(selectBtn);

        //user name and email for acct making
        JTextField nameField = new JTextField(15);
        JTextField emailField = new JTextField(20);
    
        JButton createBtn = new JButton("Create Account");
        JButton saveBtn = new JButton("Save Skin Concerns");
    
        tab.add(new JLabel("Name:"));
        tab.add(nameField);
    
        tab.add(new JLabel("Email:"));
        tab.add(emailField);
    
        tab.add(createBtn);
    
        //checking off user skin concerns
        tab.add(new JLabel("Select Your Skin Concerns:"));
    
        JCheckBox acne = new JCheckBox("Acne");
        JCheckBox dryness = new JCheckBox("Dryness");
        JCheckBox oiliness = new JCheckBox("Oiliness");
        JCheckBox sensitivity = new JCheckBox("Sensitivity");
        JCheckBox redness = new JCheckBox("Redness");
        JCheckBox darkSpots = new JCheckBox("Dark Spots");
        JCheckBox wrinkles = new JCheckBox("Wrinkles");
        JCheckBox texture = new JCheckBox("Uneven Texture");
    
        tab.add(acne);
        tab.add(dryness);
        tab.add(oiliness);
        tab.add(sensitivity);
        tab.add(redness);
        tab.add(darkSpots);
        tab.add(wrinkles);
        tab.add(texture);
    
        tab.add(saveBtn);
    
        return tab;
    }

    JPanel makeShelfTab() {
        JPanel tab = new JPanel(new FlowLayout(FlowLayout.LEFT));
    
        tab.add(new JLabel("My Product Shelf"));
    
        //select a product from existing database
        JComboBox<String> productBox = new JComboBox<>();
    
        JTextField quantityField = new JTextField("1", 4);
    
        JButton addBtn = new JButton("Add to Shelf");
        JButton removeBtn = new JButton("Remove Product");
        JButton updateBtn = new JButton("Update Quantity");
        JButton refreshBtn = new JButton("Refresh");
    
        tab.add(new JLabel("Product:"));
        tab.add(productBox);
    
        tab.add(new JLabel("Quantity:"));
        tab.add(quantityField);
    
        tab.add(addBtn);
        tab.add(removeBtn);
        tab.add(updateBtn);
        tab.add(refreshBtn);
    
        String[] columns = {
            "Product ID",
            "Product Name",
            "Brand",
            "Category",
            "Price",
            "Quantity",
            "Ingredients",
            "Cruelty Free"
        };
    
        DefaultTableModel shelfModel = new DefaultTableModel(columns, 0);
        JTable shelfTable = new JTable(shelfModel);
    
        tab.add(new JScrollPane(shelfTable));
    
        return tab;
    }

    JPanel makeProductsTab() {
        JPanel tab = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField brandField = new JTextField("1", 4);
        JTextField catField = new JTextField("1", 4);
        JTextField nameField = new JTextField(12);
        JTextField priceField = new JTextField("20.00", 6);
        JButton addBtn = new JButton("Add Product");

        JTextField searchField = new JTextField(12);
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");

        JTextField idField = new JTextField(4);
        JTextField newPriceField = new JTextField("25.00", 6);
        JButton updateBtn = new JButton("Update Price");
        JButton deleteBtn = new JButton("Delete Product");

        tab.add(new JLabel("Brand ID:")); tab.add(brandField);
        tab.add(new JLabel("Category ID:")); tab.add(catField);
        tab.add(new JLabel("Name:")); tab.add(nameField);
        tab.add(new JLabel("Price:")); tab.add(priceField);
        tab.add(addBtn);

        tab.add(new JLabel("Search:")); tab.add(searchField);
        tab.add(searchBtn);
        tab.add(refreshBtn);

        tab.add(new JLabel("Product ID:")); tab.add(idField);
        tab.add(new JLabel("New Price:")); tab.add(newPriceField);
        tab.add(updateBtn);
        tab.add(deleteBtn);

        tab.add(new JScrollPane(new JTable(tableModel)));

        addBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Product name is required.");
                }
                int id = queries.insertProduct(
                        parsePositiveInt(brandField.getText(), "Brand ID"),
                        parsePositiveInt(catField.getText(), "Category ID"),
                        name,
                        parsePositiveDouble(priceField.getText(), "Price")
                );
                loadProducts();
                JOptionPane.showMessageDialog(this, "Added product #" + id);
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for IDs and price.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        searchBtn.addActionListener(e -> {
            tableModel.setRowCount(0);
            try {
                List<String> matches = queries.searchProductsDetailed(searchField.getText().trim());
                for (String row : matches) {
                    tableModel.addRow(new Object[]{row});
                }
                if (matches.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No matching products found.");
                }
            } catch (Exception ex) {
                showError(ex);
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                boolean ok = queries.updatePrice(
                        parsePositiveInt(idField.getText(), "Product ID"),
                        parsePositiveDouble(newPriceField.getText(), "New Price")
                );
                loadProducts();
                JOptionPane.showMessageDialog(this, ok ? "Updated!" : "Product ID not found.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Product ID and price.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                boolean ok = queries.deleteProduct(parsePositiveInt(idField.getText(), "Product ID"));
                loadProducts();
                JOptionPane.showMessageDialog(this, ok ? "Deleted!" : "Product ID not found.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Product ID.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        refreshBtn.addActionListener(e -> loadProducts());
        return tab;
    }

    JPanel makeRoutinesTab() {
        JPanel tab = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JTextField concernField = new JTextField("dryness", 10);
        JButton concernBtn = new JButton("Find by Concern");
        JButton summaryBtn = new JButton("Routine Totals");

        JTextField routineField = new JTextField("1", 4);
        JTextField prodField = new JTextField("1", 4);
        JTextField stepField = new JTextField("1", 4);
        JTextField freqField = new JTextField("daily", 8);
        JButton addStepBtn = new JButton("Add Step");
        JButton updateStepBtn = new JButton("Update Step");
        JButton removeStepBtn = new JButton("Remove Step");

        String[] reportOptions = {
            "1. Above-Avg Price Products (Subquery)",
            "2. Safe-Only Ingredients for Concern (Complex)",
            "3. Top Priced Products (Ranking)",
            "4. User Inventory & Expiration Report"
        };
        JComboBox<String> reportBox = new JComboBox<>(reportOptions);
        JButton runReportBtn = new JButton("Run Report");

        tab.add(new JLabel("Concern:")); tab.add(concernField);
        tab.add(concernBtn);
        tab.add(summaryBtn);

        tab.add(new JLabel("Routine ID:")); tab.add(routineField);
        tab.add(new JLabel("Product ID:")); tab.add(prodField);
        tab.add(new JLabel("Step:")); tab.add(stepField);
        tab.add(new JLabel("Freq:")); tab.add(freqField);
        tab.add(addStepBtn);
        tab.add(updateStepBtn);
        tab.add(removeStepBtn);

        tab.add(reportBox);
        tab.add(runReportBtn);
        tab.add(new JScrollPane(output));

        concernBtn.addActionListener(e -> {
            try {
                List<String> list = queries.findProductsByConcern(concernField.getText().trim());
                output.setText(list.isEmpty() ? "No matches." : String.join("\n", list));
            } catch (Exception ex) {
                showError(ex);
            }
        });

        summaryBtn.addActionListener(e -> {
            try {
                output.setText(String.join("\n", queries.summarizeRoutines()));
            } catch (Exception ex) {
                showError(ex);
            }
        });

        addStepBtn.addActionListener(e -> {
            try {
                String freq = freqField.getText().trim();
                if (freq.isEmpty()) {
                    throw new IllegalArgumentException("Frequency is required.");
                }
                boolean ok = queries.addProductToRoutine(
                        parsePositiveInt(routineField.getText(), "Routine ID"),
                        parsePositiveInt(prodField.getText(), "Product ID"),
                        parsePositiveInt(stepField.getText(), "Step"),
                        freq
                );
                output.setText(ok ? "Step added." : "Not added.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Routine ID, Product ID, and Step must be whole numbers.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        updateStepBtn.addActionListener(e -> {
            try {
                boolean ok = queries.updateRoutineStepNumber(
                        parsePositiveInt(routineField.getText(), "Routine ID"),
                        parsePositiveInt(prodField.getText(), "Product ID"),
                        parsePositiveInt(stepField.getText(), "New Step")
                );
                output.setText(ok ? "Step updated." : "Step not found.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Routine ID, Product ID, and Step must be whole numbers.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        removeStepBtn.addActionListener(e -> {
            try {
                boolean ok = queries.removeProductFromRoutine(
                        parsePositiveInt(routineField.getText(), "Routine ID"),
                        parsePositiveInt(prodField.getText(), "Product ID")
                );
                output.setText(ok ? "Step removed." : "Step not found.");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Routine ID and Product ID must be whole numbers.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        runReportBtn.addActionListener(e -> {
            try {
                int idx = reportBox.getSelectedIndex();
                List<String> rows;
                if (idx == 0) {
                    rows = queries.productsAboveCategoryAverage();
                } else if (idx == 1) {
                    rows = queries.ingredientsNeverHarmingConcern(concernField.getText().trim());
                } else if (idx == 2) {
                    rows = queries.topPricedProducts(5);
                } else {
                    rows = queries.userInventoryExpirationReport();
                }
                output.setText(rows.isEmpty() ? "No report rows." : String.join("\n", rows));
            } catch (Exception ex) {
                showError(ex);
            }
        });

        return tab;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppGui().setVisible(true));
    }
}
