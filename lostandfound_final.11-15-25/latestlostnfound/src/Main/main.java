package Main;

import Config.config;
import java.util.Scanner;

public class main {

    // ------------------- USERS -------------------
    public static void viewUsers() {
        String query = "SELECT * FROM tbl_users";
        String[] headers = {"ID", "Name", "Contact", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_contact", "u_email", "u_type", "u_status"};
        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    // ------------------- ITEMS -------------------
    public static void viewItems() {
        String query = "SELECT * FROM tbl_item WHERE LOWER(TRIM(i_status)) != 'claimed'";
        String[] headers = {"ID", "User ID", "Description", "Condition", "Location", "Status", "Date Claimed", "Claimed By"};
        String[] columns = {"i_id", "u_id", "i_desc", "i_condition", "i_location", "i_status", "i_date_claimed", "i_claimed_by"};
        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    public static void viewLostItems() {
        String query = "SELECT * FROM tbl_item WHERE LOWER(TRIM(i_status)) = 'lost'";
        String[] headers = {"ID", "User ID", "Description", "Condition", "Location", "Status", "Date Claimed", "Claimed By"};
        String[] columns = {"i_id", "u_id", "i_desc", "i_condition", "i_location", "i_status", "i_date_claimed", "i_claimed_by"};
        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    public static void viewFoundItems() {
        String query = "SELECT * FROM tbl_item WHERE LOWER(TRIM(i_status)) = 'found'";
        String[] headers = {"ID", "User ID", "Description", "Condition", "Location", "Status", "Date Claimed", "Claimed By"};
        String[] columns = {"i_id", "u_id", "i_desc", "i_condition", "i_location", "i_status", "i_date_claimed", "i_claimed_by"};
        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    public static void viewClaimedItems() {
        String query = "SELECT * FROM tbl_item WHERE LOWER(TRIM(i_status)) = 'claimed'";
        String[] headers = {"ID", "User ID", "Description", "Condition", "Location", "Status", "Date Claimed", "Claimed By"};
        String[] columns = {"i_id", "u_id", "i_desc", "i_condition", "i_location", "i_status", "i_date_claimed", "i_claimed_by"};
        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    public static void addItem(Scanner sc) {
        config conf = new config();
        System.out.print("Enter User ID: ");
        String u_id = sc.nextLine();

        System.out.print("Enter item description: ");
        String desc = sc.nextLine();

        System.out.print("Enter item condition: ");
        String cond = sc.nextLine();

        System.out.print("Enter item location: ");
        String loc = sc.nextLine();

        System.out.print("Enter item status (Lost / Found / Claimed): ");
        String status = sc.nextLine();

        System.out.print("Enter date claimed (integer, 0 if none): ");
        int date_claimed = 0;
        String dateInput = sc.nextLine();
        if (!dateInput.isEmpty()) {
            try {
                date_claimed = Integer.parseInt(dateInput);
            } catch (NumberFormatException e) {
                date_claimed = 0;
            }
        }

        System.out.print("Enter claimed by (if any): ");
        String claimed_by = sc.nextLine();

        String sql = "INSERT INTO tbl_item (u_id, i_desc, i_condition, i_location, i_status, i_date_claimed, i_claimed_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
        conf.addRecord(sql, u_id, desc, cond, loc, status, date_claimed, claimed_by);
        System.out.println("Item added successfully!");
    }

    public static void updateItem(Scanner sc) {
        config conf = new config();
        viewItems();
        int id = safeIntInput(sc, "Enter ID to Update: ", 1, Integer.MAX_VALUE);

        System.out.print("Enter new description: ");
        String desc = sc.nextLine();

        System.out.print("Enter new condition: ");
        String cond = sc.nextLine();

        System.out.print("Enter new location: ");
        String loc = sc.nextLine();

        System.out.print("Enter new status: ");
        String status = sc.nextLine();

        System.out.print("Enter new date claimed (integer, 0 if none): ");
        int date_claimed = 0;
        String dateInput = sc.nextLine();
        if (!dateInput.isEmpty()) {
            try {
                date_claimed = Integer.parseInt(dateInput);
            } catch (NumberFormatException e) {
                date_claimed = 0;
            }
        }

        System.out.print("Enter new claimed by: ");
        String claimed_by = sc.nextLine();

        String sql = "UPDATE tbl_item SET i_desc = ?, i_condition = ?, i_location = ?, i_status = ?, i_date_claimed = ?, i_claimed_by = ? WHERE i_id = ?";
        conf.updateRecord(sql, desc, cond, loc, status, date_claimed, claimed_by, id);
        System.out.println("Item updated successfully!");
    }

    public static void deleteItem(Scanner sc) {
        config conf = new config();
        viewItems();
        int id = safeIntInput(sc, "Enter ID to Delete: ", 1, Integer.MAX_VALUE);
        String sql = "DELETE FROM tbl_item WHERE i_id = ?";
        conf.updateRecord(sql, id);
        System.out.println("Item deleted successfully!");
    }

    // ------------------- RECORDS -------------------
    public static void viewRecords() {
        String query = "SELECT * FROM tbl_record";
        String[] headers = {"Record ID", "Item ID", "User ID", "Date", "Status"};
        String[] columns = {"r_id", "i_id", "u_id", "r_date", "r_status"};
        config conf = new config();
        conf.viewRecords(query, headers, columns);
    }

    public static void addRecordEntry(Scanner sc) {
        config conf = new config();
        int i_id = safeIntInput(sc, "Enter Item ID: ", 1, Integer.MAX_VALUE);
        int u_id = safeIntInput(sc, "Enter User ID: ", 1, Integer.MAX_VALUE);
        int r_date = safeIntInput(sc, "Enter Date (integer, e.g., YYYYMMDD): ", 1, Integer.MAX_VALUE);

        System.out.print("Enter Status (e.g., Claimed / Lost / Found): ");
        String r_status = sc.nextLine();

        String sql = "INSERT INTO tbl_record (i_id, u_id, r_date, r_status) VALUES (?, ?, ?, ?)";
        conf.addRecord(sql, i_id, u_id, r_date, r_status);
        System.out.println("Record entry added successfully!");

        // Automatically update item status if claimed
        if (r_status.equalsIgnoreCase("Claimed")) {
            conf.updateRecord(
                "UPDATE tbl_item SET i_status = ?, i_date_claimed = ? WHERE i_id = ?",
                "Claimed", r_date, i_id
            );
        }
    }

    public static void updateRecordEntry(Scanner sc) {
        config conf = new config();
        viewRecords();
        int r_id = safeIntInput(sc, "Enter Record ID to Update: ", 1, Integer.MAX_VALUE);

        int i_id = safeIntInput(sc, "Enter new Item ID: ", 1, Integer.MAX_VALUE);
        int u_id = safeIntInput(sc, "Enter new User ID: ", 1, Integer.MAX_VALUE);
        int r_date = safeIntInput(sc, "Enter new Date (integer, e.g., YYYYMMDD): ", 1, Integer.MAX_VALUE);

        System.out.print("Enter new Status: ");
        String r_status = sc.nextLine();

        String sql = "UPDATE tbl_record SET i_id = ?, u_id = ?, r_date = ?, r_status = ? WHERE r_id = ?";
        conf.updateRecord(sql, i_id, u_id, r_date, r_status, r_id);
        System.out.println("Record updated successfully!");
    }

    public static void deleteRecordEntry(Scanner sc) {
        config conf = new config();
        viewRecords();
        int r_id = safeIntInput(sc, "Enter Record ID to Delete: ", 1, Integer.MAX_VALUE);

        String sql = "DELETE FROM tbl_record WHERE r_id = ?";
        conf.updateRecord(sql, r_id);
        System.out.println("Record deleted successfully!");
    }

    // ------------------- SAFE INPUT -------------------
    public static int safeIntInput(Scanner sc, String prompt, int min, int max) {
        int num = -1;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("No input detected. Try again.");
                continue;
            }
            try {
                num = Integer.parseInt(input);
                if (num < min || num > max) {
                    System.out.println("Input out of range. Try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
            }
        }
        return num;
    }

    public static String readUserType(Scanner sc) {
        while (true) {
            System.out.print("Enter user Type (Admin / Loser / Finder OR 1 / 2 / 3): ");
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("1") || input.equalsIgnoreCase("Admin")) return "Admin";
            else if (input.equalsIgnoreCase("2") || input.equalsIgnoreCase("Loser")) return "Loser";
            else if (input.equalsIgnoreCase("3") || input.equalsIgnoreCase("Finder")) return "Finder";
            else System.out.println("Invalid input. Try again.");
        }
    }

    // ------------------- MAIN -------------------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        config conf = new config();
        conf.connectDB();
        char cont;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");

            int choice = safeIntInput(sc, "Enter choice: ", 1, 3);

            switch (choice) {
                case 1: // LOGIN
                    System.out.print("Enter email: ");
                    String em = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pas = sc.nextLine();

                    java.util.List<java.util.Map<String, Object>> result = conf.fetchRecords(
                            "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?", em, pas);

                    if (result.isEmpty()) {
                        System.out.println("INVALID CREDENTIALS");
                        break;
                    }

                    java.util.Map<String, Object> user = result.get(0);
                    String stat = user.get("u_status").toString();
                    String type = user.get("u_type").toString();

                    if (stat.equalsIgnoreCase("Pending")) {
                        System.out.println("Account is Pending, Contact the Admin!");
                        break;
                    }

                    System.out.println("LOGIN SUCCESS!");

                    if (type.equalsIgnoreCase("Admin")) {
                        boolean adminLoggedIn = true;
                        while (adminLoggedIn) {
                            System.out.println("\n--- ADMIN MENU ---");
                            System.out.println("1. Approve Account");
                            System.out.println("2. View Users");
                            System.out.println("3. Update Users");
                            System.out.println("4. Delete Users");
                            System.out.println("5. Manage Items");
                            System.out.println("6. Manage Records");
                            System.out.println("7. Logout");

                            int action = safeIntInput(sc, "Enter Action: ", 1, 7);

                            switch (action) {
                                case 1:
                                    viewUsers();
                                    int ids = safeIntInput(sc, "Enter ID to Approve: ", 1, Integer.MAX_VALUE);
                                    conf.updateRecord("UPDATE tbl_users SET u_status = ? WHERE u_id = ?", "Approved", ids);
                                    System.out.println("Record updated successfully!");
                                    break;
                                case 2:
                                    viewUsers();
                                    break;
                                case 3:
                                    viewUsers();
                                    int id = safeIntInput(sc, "Enter ID to Update: ", 1, Integer.MAX_VALUE);
                                    System.out.print("Enter new name: ");
                                    String newName = sc.nextLine();
                                    System.out.print("Enter new Contact Number: ");
                                    String newContact = sc.nextLine();
                                    System.out.print("Enter new email: ");
                                    String newEmail = sc.nextLine();
                                    String tpe = readUserType(sc);
                                    System.out.print("Enter new password: ");
                                    String newPass = sc.nextLine();
                                    conf.updateRecord(
                                            "UPDATE tbl_users SET u_name = ?, u_contact = ?, u_email = ?, u_type = ?, u_pass = ? WHERE u_id = ?",
                                            newName, newContact, newEmail, tpe, newPass, id
                                    );
                                    System.out.println("Record updated successfully!");
                                    break;
                                case 4:
                                    viewUsers();
                                    int delId = safeIntInput(sc, "Enter ID to Delete: ", 1, Integer.MAX_VALUE);
                                    conf.updateRecord("DELETE FROM tbl_users WHERE u_id = ?", delId);
                                    System.out.println("Record deleted successfully!");
                                    break;
                                case 5: // Manage Items
                                    boolean manageItems = true;
                                    while (manageItems) {
                                        System.out.println("\n--- ITEM MENU ---");
                                        System.out.println("1. View All Lost Items");
                                        System.out.println("2. View All Found Items");
                                        System.out.println("3. View Only Claimed Items");
                                        System.out.println("4. Add Item");
                                        System.out.println("5. Update Item");
                                        System.out.println("6. Delete Item");
                                        System.out.println("7. Back to Admin Menu");

                                        int itemAction = safeIntInput(sc, "Enter Action: ", 1, 7);
                                        switch(itemAction) {
                                            case 1: viewLostItems(); break;
                                            case 2: viewFoundItems(); break;
                                            case 3: viewClaimedItems(); break;
                                            case 4: addItem(sc); break;
                                            case 5: updateItem(sc); break;
                                            case 6: deleteItem(sc); break;
                                            case 7: manageItems = false; break;
                                        }
                                    }
                                    break;
                                case 6: // Manage Records
                                    boolean manageRecords = true;
                                    while (manageRecords) {
                                        System.out.println("\n--- RECORD MENU ---");
                                        System.out.println("1. View Records");
                                        System.out.println("2. Add Record");
                                        System.out.println("3. Update Record");
                                        System.out.println("4. Delete Record");
                                        System.out.println("5. Back to Admin Menu");
                                        int recAction = safeIntInput(sc, "Enter Action: ", 1, 5);
                                        switch(recAction) {
                                            case 1: viewRecords(); break;
                                            case 2: addRecordEntry(sc); break;
                                            case 3: updateRecordEntry(sc); break;
                                            case 4: deleteRecordEntry(sc); break;
                                            case 5: manageRecords = false; break;
                                        }
                                    }
                                    break;
                                case 7:
                                    adminLoggedIn = false;
                                    System.out.println("Logging out...");
                                    break;
                            }
                        }
                    } else { // Loser or Finder
                        boolean userLoggedIn = true;
                        while (userLoggedIn) {
                            System.out.println("\n--- USER MENU ---");
                            System.out.println("1. View Users");
                            System.out.println("2. Manage Items");
                            System.out.println("3. Manage Records");
                            System.out.println("4. Logout");
                            int tAction = safeIntInput(sc, "Enter Action: ", 1, 4);
                            switch (tAction) {
                                case 1: viewUsers(); break;
                                case 2:
                                    boolean manageItems = true;
                                    while (manageItems) {
                                        System.out.println("\n--- ITEM MENU ---");
                                        System.out.println("1. View All Lost Items");
                                        System.out.println("2. View All Found Items");
                                        System.out.println("3. View Only Claimed Items");
                                        System.out.println("4. Add Item");
                                        System.out.println("5. Back to User Menu");
                                        int itemAction = safeIntInput(sc, "Enter Action: ", 1, 5);
                                        switch(itemAction) {
                                            case 1: viewLostItems(); break;
                                            case 2: viewFoundItems(); break;
                                            case 3: viewClaimedItems(); break;
                                            case 4: addItem(sc); break;
                                            case 5: manageItems = false; break;
                                        }
                                    }
                                    break;
                                case 3:
                                    boolean manageRecords = true;
                                    while (manageRecords) {
                                        System.out.println("\n--- RECORD MENU ---");
                                        System.out.println("1. View Records");
                                        System.out.println("2. Add Record");
                                        System.out.println("3. Back to User Menu");
                                        int recAction = safeIntInput(sc, "Enter Action: ", 1, 3);
                                        switch(recAction) {
                                            case 1: viewRecords(); break;
                                            case 2: addRecordEntry(sc); break;
                                            case 3: manageRecords = false; break;
                                        }
                                    }
                                    break;
                                case 4:
                                    userLoggedIn = false;
                                    System.out.println("Logging out...");
                                    break;
                            }
                        }
                    }
                    break;

                case 2: // REGISTER
                    System.out.print("Enter user name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Contact Number: ");
                    String contact = sc.nextLine();
                    System.out.print("Enter user email: ");
                    String email = sc.nextLine();

                    while (!conf.fetchRecords("SELECT * FROM tbl_users WHERE u_email = ?", email).isEmpty()) {
                        System.out.print("Email already exists. Enter another: ");
                        email = sc.nextLine();
                    }

                    String tp = readUserType(sc);

                    System.out.print("Enter Password: ");
                    String pass = sc.nextLine();

                    conf.addRecord(
                        "INSERT INTO tbl_users (u_name, u_contact, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?, ?)",
                        name, contact, email, tp, "Pending", pass
                    );

                    System.out.println("Registration successful! Wait for admin approval.");
                    break;

                case 3: // EXIT
                    System.out.println("Exiting...");
                    System.exit(0);
                    break;
            }

            System.out.print("Do you want to continue? (Y/N): ");
            String contInput = sc.nextLine().trim();
            cont = (contInput.isEmpty()) ? 'N' : contInput.charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
        sc.close();
    }
}
