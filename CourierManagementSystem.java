import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Courier Management System
 * Core Java console prototype based on the supplied PBL SRS.
 *
 * Features:
 * - Customer registration
 * - Shipment booking with unique tracking ID
 * - Shipment tracking
 * - Shipment status updates
 * - Hub-to-hub transfer
 * - Delivery confirmation
 * - Basic shipment report
 *
 * Note: This prototype stores data in memory. Records are cleared when
 * the application closes. A database and staff authentication can be
 * added in a future version.
 */
public class CourierManagementSystem {

    private static final Scanner INPUT = new Scanner(System.in);
    private static final Map<String, Customer> customers = new LinkedHashMap<>();
    private static final Map<String, Shipment> shipments = new LinkedHashMap<>();
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static int customerCounter = 1001;

    enum Status {
        BOOKED,
        IN_TRANSIT,
        HELD_PENDING,
        DELIVERED
    }

    static class Customer {
        private final String customerId;
        private final String name;
        private final String phone;
        private final String address;

        Customer(String customerId, String name, String phone, String address) {
            this.customerId = customerId;
            this.name = name;
            this.phone = phone;
            this.address = address;
        }

        void display() {
            System.out.println("Customer ID : " + customerId);
            System.out.println("Name        : " + name);
            System.out.println("Phone       : " + phone);
            System.out.println("Address     : " + address);
        }
    }

    static class Shipment {
        private final String trackingId;
        private final String senderCustomerId;
        private final String receiverName;
        private final String receiverPhone;
        private final String originHub;
        private String currentHub;
        private final String destinationHub;
        private final double weightKg;
        private Status status;
        private final LocalDateTime bookingDate;
        private LocalDateTime lastUpdated;
        private final List<String> history = new ArrayList<>();

        Shipment(String trackingId, String senderCustomerId,
                 String receiverName, String receiverPhone,
                 String originHub, String destinationHub, double weightKg) {
            this.trackingId = trackingId;
            this.senderCustomerId = senderCustomerId;
            this.receiverName = receiverName;
            this.receiverPhone = receiverPhone;
            this.originHub = originHub;
            this.currentHub = originHub;
            this.destinationHub = destinationHub;
            this.weightKg = weightKg;
            this.status = Status.BOOKED;
            this.bookingDate = LocalDateTime.now();
            this.lastUpdated = bookingDate;
            addHistory("Shipment booked at " + originHub);
        }

        private void addHistory(String event) {
            history.add(LocalDateTime.now().format(DATE_FORMAT) + " - " + event);
            lastUpdated = LocalDateTime.now();
        }

        void updateStatus(Status newStatus) {
            this.status = newStatus;
            addHistory("Status changed to " + displayStatus(newStatus));
        }

        void transferTo(String newHub) {
            String oldHub = currentHub;
            currentHub = newHub;
            status = Status.IN_TRANSIT;
            addHistory("Transferred from " + oldHub + " to " + newHub);
        }

        void confirmDelivery() {
            status = Status.DELIVERED;
            addHistory("Delivery confirmed for recipient " + receiverName);
        }

        void display() {
            System.out.println("\n========== SHIPMENT DETAILS ==========");
            System.out.println("Tracking ID       : " + trackingId);
            System.out.println("Sender Customer ID: " + senderCustomerId);
            System.out.println("Receiver Name     : " + receiverName);
            System.out.println("Receiver Phone    : " + receiverPhone);
            System.out.println("Origin Hub        : " + originHub);
            System.out.println("Current Hub       : " + currentHub);
            System.out.println("Destination Hub   : " + destinationHub);
            System.out.printf(Locale.US, "Parcel Weight     : %.2f kg%n", weightKg);
            System.out.println("Status            : " + displayStatus(status));
            System.out.println("Booking Date      : " + bookingDate.format(DATE_FORMAT));
            System.out.println("Last Updated      : " + lastUpdated.format(DATE_FORMAT));
            System.out.println("----------- TRACKING HISTORY --------");
            for (String event : history) {
                System.out.println(event);
            }
            System.out.println("=====================================");
        }
    }

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("       COURIER MANAGEMENT SYSTEM");
        System.out.println("=====================================");

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    registerCustomer();
                    break;
                case 2:
                    viewCustomers();
                    break;
                case 3:
                    bookShipment();
                    break;
                case 4:
                    trackShipment();
                    break;
                case 5:
                    updateShipmentStatus();
                    break;
                case 6:
                    transferShipment();
                    break;
                case 7:
                    confirmDelivery();
                    break;
                case 8:
                    generateReport();
                    break;
                case 9:
                    running = false;
                    System.out.println("Thank you for using the Courier Management System.");
                    break;
                default:
                    System.out.println("Invalid choice. Please select 1 to 9.");
            }
        }
        INPUT.close();
    }

    private static void showMenu() {
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Register Customer");
        System.out.println("2. View Customers");
        System.out.println("3. Book Shipment");
        System.out.println("4. Track Shipment");
        System.out.println("5. Update Shipment Status");
        System.out.println("6. Transfer Shipment to Another Hub");
        System.out.println("7. Confirm Delivery");
        System.out.println("8. Generate Shipment Report");
        System.out.println("9. Exit");
        System.out.println("-----------------------------------------");
    }

    private static void registerCustomer() {
        System.out.println("\n--- CUSTOMER REGISTRATION ---");
        String name = readRequiredText("Enter customer name: ");
        String phone = readRequiredText("Enter phone number: ");
        String address = readRequiredText("Enter address: ");

        String customerId = "CUS" + customerCounter++;
        Customer customer = new Customer(customerId, name, phone, address);
        customers.put(customerId, customer);

        System.out.println("Customer registered successfully.");
        System.out.println("Generated Customer ID: " + customerId);
    }

    private static void viewCustomers() {
        System.out.println("\n--- CUSTOMER LIST ---");
        if (customers.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        for (Customer customer : customers.values()) {
            customer.display();
            System.out.println("-----------------------------------------");
        }
    }

    private static void bookShipment() {
        System.out.println("\n--- BOOK SHIPMENT ---");
        if (customers.isEmpty()) {
            System.out.println("Please register a customer before booking a shipment.");
            return;
        }

        viewCustomers();
        String customerId = readRequiredText("Enter sender Customer ID: ").toUpperCase();
        if (!customers.containsKey(customerId)) {
            System.out.println("Customer ID not found. Booking cancelled.");
            return;
        }

        String receiverName = readRequiredText("Enter receiver name: ");
        String receiverPhone = readRequiredText("Enter receiver phone: ");
        String originHub = readRequiredText("Enter origin hub: ");
        String destinationHub = readRequiredText("Enter destination hub: ");

        if (originHub.equalsIgnoreCase(destinationHub)) {
            System.out.println("Origin and destination hubs must be different.");
            return;
        }

        double weight = readPositiveDouble("Enter parcel weight in kg: ");
        String trackingId = generateTrackingId();

        Shipment shipment = new Shipment(trackingId, customerId, receiverName,
                receiverPhone, originHub, destinationHub, weight);
        shipments.put(trackingId, shipment);

        System.out.println("\nShipment booked successfully!");
        System.out.println("Your Tracking ID is: " + trackingId);
        System.out.println("Initial Status: Booked");
    }

    private static void trackShipment() {
        System.out.println("\n--- TRACK SHIPMENT ---");
        String trackingId = readRequiredText("Enter tracking ID: ").toUpperCase();
        Shipment shipment = shipments.get(trackingId);

        if (shipment == null) {
            System.out.println("Shipment not found. Please check the tracking ID.");
        } else {
            shipment.display();
        }
    }

    private static void updateShipmentStatus() {
        System.out.println("\n--- UPDATE SHIPMENT STATUS ---");
        Shipment shipment = findShipment();
        if (shipment == null) return;

        if (shipment.status == Status.DELIVERED) {
            System.out.println("Delivered is a final status. No further updates are allowed.");
            return;
        }

        System.out.println("1. In Transit");
        System.out.println("2. Held / Pending");
        int choice = readInt("Choose new status: ");

        if (choice == 1) {
            shipment.updateStatus(Status.IN_TRANSIT);
        } else if (choice == 2) {
            shipment.updateStatus(Status.HELD_PENDING);
        } else {
            System.out.println("Invalid status choice.");
            return;
        }
        System.out.println("Shipment status updated to " + displayStatus(shipment.status) + ".");
    }

    private static void transferShipment() {
        System.out.println("\n--- HUB-TO-HUB TRANSFER ---");
        Shipment shipment = findShipment();
        if (shipment == null) return;

        if (shipment.status == Status.DELIVERED) {
            System.out.println("Delivered shipments cannot be transferred.");
            return;
        }
        if (shipment.status == Status.HELD_PENDING) {
            System.out.println("Resolve the shipment hold before transferring it.");
            return;
        }

        String newHub = readRequiredText("Enter destination hub for transfer: ");
        if (newHub.equalsIgnoreCase(shipment.currentHub)) {
            System.out.println("Shipment is already at this hub.");
            return;
        }

        shipment.transferTo(newHub);
        System.out.println("Hub transfer recorded. Current hub: " + shipment.currentHub);
        System.out.println("Shipment status: In Transit");
    }

    private static void confirmDelivery() {
        System.out.println("\n--- DELIVERY CONFIRMATION ---");
        Shipment shipment = findShipment();
        if (shipment == null) return;

        if (shipment.status == Status.DELIVERED) {
            System.out.println("This shipment is already marked as Delivered.");
            return;
        }

        if (!shipment.currentHub.equalsIgnoreCase(shipment.destinationHub)) {
            System.out.println("Delivery cannot be confirmed until the parcel reaches its destination hub.");
            return;
        }

        String confirmation = readRequiredText(
                "Confirm recipient handover? Enter YES to confirm: ");
        if (confirmation.equalsIgnoreCase("YES")) {
            shipment.confirmDelivery();
            System.out.println("Delivery confirmed. Status updated to Delivered.");
        } else {
            System.out.println("Delivery confirmation cancelled.");
        }
    }

    private static void generateReport() {
        System.out.println("\n========== SHIPMENT REPORT ==========");
        if (shipments.isEmpty()) {
            System.out.println("No shipments available.");
            return;
        }

        int booked = 0, inTransit = 0, held = 0, delivered = 0;
        for (Shipment shipment : shipments.values()) {
            switch (shipment.status) {
                case BOOKED: booked++; break;
                case IN_TRANSIT: inTransit++; break;
                case HELD_PENDING: held++; break;
                case DELIVERED: delivered++; break;
            }
        }

        System.out.println("Total Shipments : " + shipments.size());
        System.out.println("Booked          : " + booked);
        System.out.println("In Transit      : " + inTransit);
        System.out.println("Held / Pending  : " + held);
        System.out.println("Delivered       : " + delivered);
        System.out.println("=====================================");
    }

    private static Shipment findShipment() {
        String trackingId = readRequiredText("Enter tracking ID: ").toUpperCase();
        Shipment shipment = shipments.get(trackingId);
        if (shipment == null) {
            System.out.println("Shipment not found.");
        }
        return shipment;
    }

    private static String generateTrackingId() {
        String trackingId;
        do {
            trackingId = "CR" + UUID.randomUUID()
                    .toString().replace("-", "").substring(0, 10).toUpperCase();
        } while (shipments.containsKey(trackingId));
        return trackingId;
    }

    private static String displayStatus(Status status) {
        switch (status) {
            case BOOKED: return "Booked";
            case IN_TRANSIT: return "In Transit";
            case HELD_PENDING: return "Held / Pending";
            case DELIVERED: return "Delivered";
            default: return "Unknown";
        }
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                double number = Double.parseDouble(value);
                if (Double.isFinite(number) && number > 0) return number;
            } catch (NumberFormatException ignored) {
                // Show the validation message below.
            }
            System.out.println("Please enter a valid weight greater than zero.");
        }
    }
}
