import java.sql.*;
import java.util.Scanner;

public class HotelReservationSystem {

    private static final String url = "jdbc:mysql://localhost:3306/hotel_db?serverTimezone=UTC";
    private static final String username = "root";
    private static final String password = "2509";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(url, username, password);
            Scanner scanner = new Scanner(System.in);

            while (true) {
                System.out.println("\n====== HOTEL MANAGEMENT SYSTEM ======");
                System.out.println("1. Reserve a room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservations");
                System.out.println("5. Delete Reservations");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1 -> reserveRoom(connection, scanner);
                    case 2 -> viewReservations(connection);
                    case 3 -> getRoomNumber(connection, scanner);
                    case 4 -> updateReservation(connection, scanner);
                    case 5 -> deleteReservation(connection, scanner);
                    case 0 -> {
                        exit();
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (ClassNotFoundException | SQLException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void reserveRoom(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter guest name: ");
            scanner.nextLine(); // clear buffer
            String guestName = scanner.nextLine();

            int roomNumber;
            while (true) {
                System.out.print("Enter room number (1-600): ");
                roomNumber = scanner.nextInt();
                if (roomNumber >= 1 && roomNumber <= 600) {
                    break;
                } else {
                    System.out.println("❌ Invalid room number. It must be between 1 and 600.");
                }
            }

            String contactNumber;
            while (true) {
                System.out.print("Enter contact number: ");
                contactNumber = scanner.next();
                if (contactNumber.matches("\\d{10}")) {
                    break;
                } else {
                    System.out.println("❌ Invalid contact number. It must be exactly 10 digits.");
                }
            }

            String sql = "INSERT INTO reservations (guest_name, room_number, contact_number) VALUES (?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, guestName);
            stmt.setInt(2, roomNumber);
            stmt.setString(3, contactNumber);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation successful!");
            } else {
                System.out.println("❌ Reservation failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void viewReservations(Connection connection) {
        String sql = "SELECT reservation_id, guest_name, room_number, contact_number, reservation_date FROM reservations";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("Current Reservations:");
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");
            System.out.println("| Reservation ID | Guest           | Room Number   | Contact Number       | Reservation Date        |");
            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");

            while (rs.next()) {
                System.out.printf("| %-14d | %-15s | %-13d | %-20s | %-19s |\n",
                        rs.getInt("reservation_id"),
                        rs.getString("guest_name"),
                        rs.getInt("room_number"),
                        rs.getString("contact_number"),
                        rs.getTimestamp("reservation_date").toString()
                );
            }

            System.out.println("+----------------+-----------------+---------------+----------------------+-------------------------+");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void getRoomNumber(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter reservation ID: ");
            int reservationId = scanner.nextInt();
            System.out.print("Enter guest name: ");
            scanner.nextLine(); // clear buffer
            String guestName = scanner.nextLine();

            String sql = "SELECT room_number FROM reservations WHERE reservation_id = ? AND guest_name = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, reservationId);
            stmt.setString(2, guestName);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("Room Number: " + rs.getInt("room_number"));
            } else {
                System.out.println("❌ No reservation found with the provided info.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void updateReservation(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter reservation ID to update: ");
            int reservationId = scanner.nextInt();

            if (!reservationExists(connection, reservationId)) {
                System.out.println("❌ Reservation not found.");
                return;
            }

            scanner.nextLine(); // clear buffer
            System.out.print("Enter new guest name: ");
            String newGuestName = scanner.nextLine();

            int newRoomNumber;
            while (true) {
                System.out.print("Enter new room number (1-600): ");
                newRoomNumber = scanner.nextInt();
                if (newRoomNumber >= 1 && newRoomNumber <= 600) {
                    break;
                } else {
                    System.out.println("❌ Invalid room number. It must be between 1 and 600.");
                }
            }

            String newContactNumber;
            while (true) {
                System.out.print("Enter new contact number: ");
                newContactNumber = scanner.next();
                if (newContactNumber.matches("\\d{10}")) {
                    break;
                } else {
                    System.out.println("❌ Invalid contact number. It must be exactly 10 digits.");
                }
            }

            String sql = "UPDATE reservations SET guest_name = ?, room_number = ?, contact_number = ? WHERE reservation_id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, newGuestName);
            stmt.setInt(2, newRoomNumber);
            stmt.setString(3, newContactNumber);
            stmt.setInt(4, reservationId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation updated.");
            } else {
                System.out.println("❌ Update failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void deleteReservation(Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter reservation ID to delete: ");
            int reservationId = scanner.nextInt();

            if (!reservationExists(connection, reservationId)) {
                System.out.println("❌ Reservation not found.");
                return;
            }

            String sql = "DELETE FROM reservations WHERE reservation_id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, reservationId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation deleted.");
            } else {
                System.out.println("❌ Deletion failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static boolean reservationExists(Connection connection, int reservationId) {
        try {
            String sql = "SELECT reservation_id FROM reservations WHERE reservation_id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, reservationId);

            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void exit() throws InterruptedException {
        System.out.print("Exiting System");
        for (int i = 5; i > 0; i--) {
            System.out.print(".");
            Thread.sleep(1000);
        }
        System.out.println("\n✅ Thank you for using the Hotel Reservation System!");
    }
}