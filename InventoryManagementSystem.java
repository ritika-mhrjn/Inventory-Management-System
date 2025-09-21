import java.sql.*;
import java.util.Scanner;
public class InventoryManagementSystem {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/java";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "PHW#84#jeor";
    static Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) throws Exception {
        int choice;
        char ch;
        do {
            System.out.print("\033[H\033[2J");
            System.out.flush();
            System.out.println("1. Add an item");
            System.out.println("2. Display all items");
            System.out.println("3. Remove an item");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    addItem(scanner);
                    ch = (char) System.in.read();
                    break;
                case 2:
                    displayItems();
                    ch = (char) System.in.read();
                    break;
                case 3:
                    deleteItems();
                    ch = (char) System.in.read();
                    break;
                case 4:
                    System.out.println("Exiting...");
                    ch = (char) System.in.read();
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    ch = (char) System.in.read();
            }
        } while (choice != 4);
        scanner.close();
    }
    private static void addItem(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.print("Enter item name: ");
            String name = scanner.next();
            System.out.print("Enter item quantity: ");
            int quantity = scanner.nextInt();
            System.out.print("Enter item price: ");
            double price = scanner.nextDouble();

            String sql = "SELECT count(*) as c FROM items";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            int count = rs.getInt("c") + 1;
            sql = "INSERT INTO items(id, name, quantity, price) VALUES(?,?, ?, ?)";
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, count);
                pstm.setString(2, name);
                pstm.setInt(3, quantity);
                pstm.setDouble(4, price);
                pstm.executeUpdate();
                System.out.println("Item added successfully.");
            }
        } catch (SQLException e) {
            System.out.println("Error adding item: " + e.getMessage());
        }
    }
    private static void displayItems() throws Exception {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        String sql = "SELECT * FROM items";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery();
        if (!rs.isBeforeFirst()) {
            System.out.println("Inventory is empty.");
        } else {
            System.out.println("Items in inventory:");
            System.out.println("ID\tITEM\t\tQuantity\tPRICE");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + "\t" + rs.getString("name") +
                        "\t\t" + rs.getInt("quantity") +
                        "\t\t" + rs.getDouble("price"));
            }
        }
    }
    private static void deleteItems() throws SQLException, Exception {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        displayItems();
        System.out.print("Enter the id of the item you want to delete :");
        int choice = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Do you want to remove the entire item (yes/no): ");
        String choice1 = scanner.nextLine();
        while (true) {
            if (choice1.equals("yes")) {
                String sql = "delete from items where id=" + choice + ";";
                System.out.println("Item deleted successfully.");
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.executeUpdate();
                sql = "select * from items;";
                pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                int i = 1;
                while (rs.next()) {
                    sql = "update items set id=" + i + " WHERE id=" + rs.getInt("id") + ";";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.executeUpdate();
                    i++;
                }
                break;
            }
            else if (choice1.equals("no")) {
                String sql = "select * from items;";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery();
                System.out.print("Enter number of items to be removed :");
                int delNo = scanner.nextInt();
                if (rs.next()) {
                    if (delNo > rs.getInt("quantity"))
                        System.out.println("Error!!!");
                    else {
                        sql = "update items set quantity=quantity-" + delNo + " where id=" + choice + ";";
                        pstmt = conn.prepareStatement(sql);
                        pstmt.executeUpdate();
                        System.out.println("Item quantity updated successfully.");
                    }
                }
                break;
            } else {
                System.out.println("Error try again");
            }
        }
    }
}