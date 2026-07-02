import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;


class Food implements Serializable {
    int itemno;
    int quantity;
    float price;

    Food(int itemno, int quantity) {
        this.itemno = itemno;
        this.quantity = quantity;
        switch (itemno) {
            case 1: price = quantity * 50; break;
            case 2: price = quantity * 60; break;
            case 3: price = quantity * 70; break;
            case 4: price = quantity * 30; break;
        }
    }
}

class Singleroom implements Serializable {
    String name;
    String contact;
    String gender;
    ArrayList<Food> food = new ArrayList<>();

    Singleroom() {
        this.name = "";
    }

    Singleroom(String name, String contact, String gender) {
        this.name = name;
        this.contact = contact;
        this.gender = gender;
    }
}

class Doubleroom extends Singleroom implements Serializable {
    String name2;
    String contact2;
    String gender2;

    Doubleroom() {
        this.name = "";
        this.name2 = "";
    }

    Doubleroom(String name, String contact, String gender, String name2, String contact2, String gender2) {
        this.name = name;
        this.contact = contact;
        this.gender = gender;
        this.name2 = name2;
        this.contact2 = contact2;
        this.gender2 = gender2;
    }
}

class NotAvailable extends Exception {
    @Override
    public String toString() {
        return "This room is already booked!";
    }
}

class holder implements Serializable {
    Doubleroom luxury_doublerrom[] = new Doubleroom[10]; // Luxury Double
    Doubleroom deluxe_doublerrom[] = new Doubleroom[20]; // Deluxe Double
    Singleroom luxury_singleerrom[] = new Singleroom[10]; // Luxury Single
    Singleroom deluxe_singleerrom[] = new Singleroom[20]; // Deluxe Single
}

class write implements Runnable {
    holder hotel_ob;

    write(holder hotel_ob) {
        this.hotel_ob = hotel_ob;
    }

    @Override
    public void run() {
        try {
            FileOutputStream fout = new FileOutputStream("backup");
            ObjectOutputStream oos = new ObjectOutputStream(fout);
            oos.writeObject(hotel_ob);
            oos.close();
        } catch (Exception e) {
            System.out.println("Error in writing " + e);
        }
    }
}

// ===================== Swing GUI =====================

public class Main extends JFrame {

    holder hotel_ob;

    static final String[] TYPE_NAMES = {
            "Luxury Double Room", "Deluxe Double Room", "Luxury Single Room", "Deluxe Single Room"
    };
    static final int[] TYPE_PRICE = {0, 4000, 3000, 2200, 1200}; // index by type 1-4
    static final String[] FOOD_ITEMS = {
            "Sandwich - Rs.50", "Pasta - Rs.60", "Noodles - Rs.70", "Coke - Rs.30"
    };
    static final String[] FOOD_NAMES = {"Sandwich", "Pasta", "Noodles", "Coke"};

    // Booking tab
    JComboBox<String> bookTypeCombo;
    JComboBox<Integer> bookRoomCombo;
    JTextField name1Field, contact1Field;
    JComboBox<String> gender1Combo;
    JPanel guest2Panel;
    JTextField name2Field, contact2Field;
    JComboBox<String> gender2Combo;

    // Order food tab
    JComboBox<String> orderTypeCombo;
    JComboBox<Integer> orderRoomCombo;
    JComboBox<String> foodItemCombo;
    JSpinner qtySpinner;
    DefaultTableModel orderTableModel;
    JTable orderTable;

    // Checkout tab
    JComboBox<String> coTypeCombo;
    JComboBox<Integer> coRoomCombo;
    JTextArea billArea;

    Main(holder hotel_ob) {
        super("Hotel Management System");
        this.hotel_ob = hotel_ob;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(740, 580);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book Room", buildBookPanel());
        tabs.addTab("Order Food", buildOrderPanel());
        tabs.addTab("Checkout & Bill", buildCheckoutPanel());
        add(tabs);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitAndSave();
            }
        });
    }

    // ---------------- shared helpers ----------------

    private Singleroom[] getRoomArray(int type) {
        switch (type) {
            case 1: return hotel_ob.luxury_doublerrom;
            case 2: return hotel_ob.deluxe_doublerrom;
            case 3: return hotel_ob.luxury_singleerrom;
            case 4: return hotel_ob.deluxe_singleerrom;
        }
        return null;
    }

    private boolean isDouble(int type) {
        return type == 1 || type == 2;
    }

    private void exitAndSave() {
        int choice = JOptionPane.showConfirmDialog(this, "Save and exit?", "Exit",
                JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        Thread t = new Thread(new write(hotel_ob));
        t.start();
        try {
            t.join(); // wait for the background save to finish before closing
        } catch (InterruptedException ignored) {
        }
        dispose();
        System.exit(0);
    }

    // ---------------- BOOK ROOM tab ----------------

    private JPanel buildBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Room Type:"), c);
        bookTypeCombo = new JComboBox<>(TYPE_NAMES);
        c.gridx = 1; c.gridy = row++; panel.add(bookTypeCombo, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Room Number:"), c);
        bookRoomCombo = new JComboBox<>();
        c.gridx = 1; c.gridy = row++; panel.add(bookRoomCombo, c);

        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        panel.add(new JLabel("Guest 1"), c);
        c.gridwidth = 1; row++;

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Name:"), c);
        name1Field = new JTextField(15);
        c.gridx = 1; c.gridy = row++; panel.add(name1Field, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Contact:"), c);
        contact1Field = new JTextField(15);
        c.gridx = 1; c.gridy = row++; panel.add(contact1Field, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Gender:"), c);
        gender1Combo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        c.gridx = 1; c.gridy = row++; panel.add(gender1Combo, c);

        guest2Panel = new JPanel(new GridBagLayout());
        GridBagConstraints c2 = new GridBagConstraints();
        c2.insets = new Insets(6, 6, 6, 6);
        c2.fill = GridBagConstraints.HORIZONTAL;

        c2.gridx = 0; c2.gridy = 0; c2.gridwidth = 2;
        guest2Panel.add(new JLabel("Guest 2"), c2);
        c2.gridwidth = 1;

        c2.gridx = 0; c2.gridy = 1; guest2Panel.add(new JLabel("Name:"), c2);
        name2Field = new JTextField(15);
        c2.gridx = 1; c2.gridy = 1; guest2Panel.add(name2Field, c2);

        c2.gridx = 0; c2.gridy = 2; guest2Panel.add(new JLabel("Contact:"), c2);
        contact2Field = new JTextField(15);
        c2.gridx = 1; c2.gridy = 2; guest2Panel.add(contact2Field, c2);

        c2.gridx = 0; c2.gridy = 3; guest2Panel.add(new JLabel("Gender:"), c2);
        gender2Combo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        c2.gridx = 1; c2.gridy = 3; guest2Panel.add(gender2Combo, c2);

        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        panel.add(guest2Panel, c);
        c.gridwidth = 1; row++;

        JButton bookButton = new JButton("Book Room");
        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        panel.add(bookButton, c);

        bookTypeCombo.addActionListener(e -> {
            refreshBookRoomCombo();
            int type = bookTypeCombo.getSelectedIndex() + 1;
            guest2Panel.setVisible(isDouble(type));
        });

        bookButton.addActionListener(e -> doBook());

        refreshBookRoomCombo();
        guest2Panel.setVisible(true);

        return panel;
    }

    private void refreshBookRoomCombo() {
        bookRoomCombo.removeAllItems();
        int type = bookTypeCombo.getSelectedIndex() + 1;
        Singleroom[] arr = getRoomArray(type);
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == null) bookRoomCombo.addItem(i + 1);
        }
    }

    private void doBook() {
        int type = bookTypeCombo.getSelectedIndex() + 1;
        Integer roomNum = (Integer) bookRoomCombo.getSelectedItem();
        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "No rooms available for this type.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String name1 = name1Field.getText().trim();
        String contact1 = contact1Field.getText().trim();
        String gender1 = (String) gender1Combo.getSelectedItem();
        if (name1.isEmpty() || contact1.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Guest 1 name and contact.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idx = roomNum - 1;
        try {
            Singleroom[] arr = getRoomArray(type);
            if (arr[idx] != null) throw new NotAvailable();

            switch (type) {
                case 1:
                    hotel_ob.luxury_doublerrom[idx] = new Doubleroom(name1, contact1, gender1,
                            name2Field.getText().trim(), contact2Field.getText().trim(),
                            (String) gender2Combo.getSelectedItem());
                    break;
                case 2:
                    hotel_ob.deluxe_doublerrom[idx] = new Doubleroom(name1, contact1, gender1,
                            name2Field.getText().trim(), contact2Field.getText().trim(),
                            (String) gender2Combo.getSelectedItem());
                    break;
                case 3:
                    hotel_ob.luxury_singleerrom[idx] = new Singleroom(name1, contact1, gender1);
                    break;
                case 4:
                    hotel_ob.deluxe_singleerrom[idx] = new Singleroom(name1, contact1, gender1);
                    break;
            }

            JOptionPane.showMessageDialog(this, "Room " + roomNum + " booked successfully!");
            name1Field.setText(""); contact1Field.setText("");
            name2Field.setText(""); contact2Field.setText("");
            refreshBookRoomCombo();
        } catch (NotAvailable ex) {
            JOptionPane.showMessageDialog(this, ex.toString(), "Booking Failed", JOptionPane.ERROR_MESSAGE);
            refreshBookRoomCombo();
        }
    }

    // ---------------- ORDER FOOD tab ----------------

    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; top.add(new JLabel("Room Type:"), c);
        orderTypeCombo = new JComboBox<>(TYPE_NAMES);
        c.gridx = 1; c.gridy = 0; top.add(orderTypeCombo, c);

        c.gridx = 0; c.gridy = 1; top.add(new JLabel("Room Number:"), c);
        orderRoomCombo = new JComboBox<>();
        c.gridx = 1; c.gridy = 1; top.add(orderRoomCombo, c);

        c.gridx = 0; c.gridy = 2; top.add(new JLabel("Item:"), c);
        foodItemCombo = new JComboBox<>(FOOD_ITEMS);
        c.gridx = 1; c.gridy = 2; top.add(foodItemCombo, c);

        c.gridx = 0; c.gridy = 3; top.add(new JLabel("Quantity:"), c);
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        c.gridx = 1; c.gridy = 3; top.add(qtySpinner, c);

        JButton addButton = new JButton("Add to Order");
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        top.add(addButton, c);

        panel.add(top, BorderLayout.NORTH);

        orderTableModel = new DefaultTableModel(new String[]{"Item", "Quantity", "Price (Rs.)"}, 0);
        orderTable = new JTable(orderTableModel);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        orderTypeCombo.addActionListener(e -> {
            refreshOrderRoomCombo();
            refreshOrderTable();
        });
        orderRoomCombo.addActionListener(e -> refreshOrderTable());
        addButton.addActionListener(e -> doAddOrder());

        refreshOrderRoomCombo();

        return panel;
    }

    private void refreshOrderRoomCombo() {
        orderRoomCombo.removeAllItems();
        int type = orderTypeCombo.getSelectedIndex() + 1;
        Singleroom[] arr = getRoomArray(type);
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != null) orderRoomCombo.addItem(i + 1);
        }
    }

    private void refreshOrderTable() {
        orderTableModel.setRowCount(0);
        int type = orderTypeCombo.getSelectedIndex() + 1;
        Integer roomNum = (Integer) orderRoomCombo.getSelectedItem();
        if (roomNum == null) return;
        Singleroom[] arr = getRoomArray(type);
        Singleroom room = arr[roomNum - 1];
        if (room == null) return;
        for (Food f : room.food) {
            orderTableModel.addRow(new Object[]{FOOD_NAMES[f.itemno - 1], f.quantity, f.price});
        }
    }

    private void doAddOrder() {
        int type = orderTypeCombo.getSelectedIndex() + 1;
        Integer roomNum = (Integer) orderRoomCombo.getSelectedItem();
        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "No booked rooms of this type.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Singleroom[] arr = getRoomArray(type);
        Singleroom room = arr[roomNum - 1];
        if (room == null) {
            JOptionPane.showMessageDialog(this, "Room not booked.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int itemNo = foodItemCombo.getSelectedIndex() + 1;
        int qty = (Integer) qtySpinner.getValue();
        room.food.add(new Food(itemNo, qty));
        refreshOrderTable();
    }

    // ---------------- CHECKOUT & BILL tab ----------------

    private JPanel buildCheckoutPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; top.add(new JLabel("Room Type:"), c);
        coTypeCombo = new JComboBox<>(TYPE_NAMES);
        c.gridx = 1; c.gridy = 0; top.add(coTypeCombo, c);

        c.gridx = 0; c.gridy = 1; top.add(new JLabel("Room Number:"), c);
        coRoomCombo = new JComboBox<>();
        c.gridx = 1; c.gridy = 1; top.add(coRoomCombo, c);

        JButton billButton = new JButton("Generate Bill");
        JButton checkoutButton = new JButton("Checkout Room");
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(billButton);
        buttonsPanel.add(checkoutButton);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        top.add(buttonsPanel, c);

        panel.add(top, BorderLayout.NORTH);

        billArea = new JTextArea();
        billArea.setEditable(false);
        billArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        panel.add(new JScrollPane(billArea), BorderLayout.CENTER);

        coTypeCombo.addActionListener(e -> {
            refreshCheckoutRoomCombo();
            billArea.setText("");
        });
        billButton.addActionListener(e -> doGenerateBill());
        checkoutButton.addActionListener(e -> doCheckout());

        refreshCheckoutRoomCombo();

        return panel;
    }

    private void refreshCheckoutRoomCombo() {
        coRoomCombo.removeAllItems();
        int type = coTypeCombo.getSelectedIndex() + 1;
        Singleroom[] arr = getRoomArray(type);
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != null) coRoomCombo.addItem(i + 1);
        }
    }

    private String buildBillText(int type, int idx) {
        Singleroom[] arr = getRoomArray(type);
        Singleroom room = arr[idx];
        double amount = TYPE_PRICE[type];
        StringBuilder sb = new StringBuilder();
        sb.append("=========================\n");
        sb.append("           BILL\n");
        sb.append("=========================\n\n");
        sb.append("Guest: ").append(room.name).append("\n");
        sb.append("Room Type: ").append(TYPE_NAMES[type - 1]).append("\n\n");
        sb.append(String.format("%-12s%-20s%n", "Room Charge", "Rs. " + TYPE_PRICE[type]));
        sb.append("\nFood Charges:\n");
        sb.append(String.format("%-12s%-10s%-10s%n", "Item", "Qty", "Price"));
        sb.append("-------------------------\n");
        for (Food f : room.food) {
            amount += f.price;
            sb.append(String.format("%-12s%-10s%-10s%n", FOOD_NAMES[f.itemno - 1], f.quantity, f.price));
        }
        sb.append("\n-------------------------\n");
        sb.append(String.format("%-12s%-10s%n", "TOTAL", "Rs. " + amount));
        return sb.toString();
    }

    private void doGenerateBill() {
        int type = coTypeCombo.getSelectedIndex() + 1;
        Integer roomNum = (Integer) coRoomCombo.getSelectedItem();
        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "No booked rooms of this type.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        billArea.setText(buildBillText(type, roomNum - 1));
    }

    private void doCheckout() {
        int type = coTypeCombo.getSelectedIndex() + 1;
        Integer roomNum = (Integer) coRoomCombo.getSelectedItem();
        if (roomNum == null) {
            JOptionPane.showMessageDialog(this, "No booked rooms of this type.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int idx = roomNum - 1;
        Singleroom[] arr = getRoomArray(type);
        if (arr[idx] == null) {
            JOptionPane.showMessageDialog(this, "Room is already empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String bill = buildBillText(type, idx);
        billArea.setText(bill);

        int choice = JOptionPane.showConfirmDialog(this,
                "Final bill generated above.\nConfirm checkout for Room " + roomNum + "?",
                "Confirm Checkout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            arr[idx] = null;
            JOptionPane.showMessageDialog(this, "Room " + roomNum + " checked out successfully.");
            refreshCheckoutRoomCombo();
        }
    }

    // ---------------- main ----------------

    public static void main(String[] args) {
        holder hotel_ob = new holder();
        File f = new File("backup");
        if (f.exists()) {
            try (FileInputStream fin = new FileInputStream(f);
                 ObjectInputStream ois = new ObjectInputStream(fin)) {
                hotel_ob = (holder) ois.readObject();
            } catch (Exception e) {
                System.out.println("Could not load previous data, starting fresh. (" + e + ")");
            }
        }
        final holder loadedData = hotel_ob;
        SwingUtilities.invokeLater(() -> new Main(loadedData).setVisible(true));
    }
}