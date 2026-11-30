
import java.util.*;

// Abstract class representing a general vehicle.
// Abstraction: This class defines common properties and
// behavior that all types of vehicles will share.
abstract class Vehicle {

    // Private variables demonstrate encapsulation.
    // They cannot be accessed directly outside this class.
    private int id;
    private String brand;
    private double rentPerDay;
    private boolean available;

    // Constructor initializes the vehicle's details.
    public Vehicle(int id, String brand, double rentPerDay) {
        this.id = id;
        this.brand = brand;
        this.rentPerDay = rentPerDay;

        // Every new vehicle is available for rent initially.
        this.available = true;
    }

    // Getter methods provide controlled access to private data.
    public int getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public double getRentPerDay() {
        return rentPerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    // Setter method updates the vehicle's availability.
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Abstract method: subclasses must provide their vehicle type.
    // This demonstrates abstraction and supports method overriding.
    public abstract String getType();

    // Displays the details of a vehicle.
    public void display() {
        System.out.println(
            "ID: " + id +
            " | Type: " + getType() +
            " | Brand: " + brand +
            " | Rent/Day: Rs." + rentPerDay +
            " | Available: " + (available ? "Yes" : "No")
        );
    }
}

// Car inherits the properties and methods of Vehicle.
// This demonstrates inheritance.
class Car extends Vehicle {

    // Constructor passes the car's details to the parent constructor.
    public Car(int id, String brand, double rentPerDay) {
        super(id, brand, rentPerDay);
    }

    // Method overriding: provides the specific type for a car.
    @Override
    public String getType() {
        return "Car";
    }
}

// Bike also inherits the properties and methods of Vehicle.
class Bike extends Vehicle {

    // Constructor initializes a bike using the parent constructor.
    public Bike(int id, String brand, double rentPerDay) {
        super(id, brand, rentPerDay);
    }

    // Method overriding: provides the specific type for a bike.
    @Override
    public String getType() {
        return "Bike";
    }
}

// Rental class stores information about an individual rental.
class Rental {

    private int vehicleId;
    private String customerName;
    private int days;
    private double totalCharge;

    // Constructor initializes the rental record.
    public Rental(int vehicleId, String customerName,
                  int days, double totalCharge) {
        this.vehicleId = vehicleId;
        this.customerName = customerName;
        this.days = days;
        this.totalCharge = totalCharge;
    }

    // Returns the ID of the rented vehicle.
    public int getVehicleId() {
        return vehicleId;
    }

    // Displays the details of a rental.
    public void display() {
        System.out.println(
            "Vehicle ID: " + vehicleId +
            " | Customer: " + customerName +
            " | Days: " + days +
            " | Total: Rs." + totalCharge
        );
    }
}

// RentalService manages vehicles and rental operations.
class RentalService {

    // ArrayList stores all registered vehicles.
    // List allows vehicles of different subclasses to be stored
    // using the common Vehicle type.
    private List<Vehicle> vehicles = new ArrayList<>();

    // HashMap stores active rentals using vehicle IDs as keys.
    // Each vehicle ID maps to its corresponding rental record.
    private Map<Integer, Rental> activeRentals = new HashMap<>();

    // Constructor adds some sample vehicles to the system.
    public RentalService() {

        // Adding sample cars.
        vehicles.add(new Car(1, "Toyota", 2000));
        vehicles.add(new Car(2, "Honda", 1800));

        // Adding sample bikes.
        vehicles.add(new Bike(3, "Royal Enfield", 800));
        vehicles.add(new Bike(4, "Yamaha", 500));
    }

    // Displays all vehicles, whether available or rented.
    public void showVehicles() {

        // Check whether any vehicles exist in the list.
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles registered.");
            return;
        }

        // Enhanced for loop visits each vehicle in the list.
        for (Vehicle vehicle : vehicles) {
            vehicle.display();
        }
    }

    // Displays only those vehicles that are available for rent.
    public void showAvailableVehicles() {

        // Tracks whether at least one available vehicle is found.
        boolean found = false;

        for (Vehicle vehicle : vehicles) {

            // Display a vehicle only if it is available.
            if (vehicle.isAvailable()) {
                vehicle.display();
                found = true;
            }
        }

        // Display a message if no available vehicle is found.
        if (!found) {
            System.out.println("No vehicles are currently available.");
        }
    }

    // Rents a vehicle to a customer for the specified number of days.
    public void rentVehicle(int id, String customerName, int days) {

        // Search for the vehicle using its unique ID.
        Vehicle vehicle = findVehicle(id);

        // Stop if the vehicle ID does not exist.
        if (vehicle == null) {
            System.out.println("Invalid vehicle ID.");
            return;
        }

        // Prevent a vehicle from being rented twice simultaneously.
        if (!vehicle.isAvailable()) {
            System.out.println("Vehicle is already rented.");
            return;
        }

        // Rental duration must be a positive number.
        if (days <= 0) {
            System.out.println("Rental days must be greater than zero.");
            return;
        }

        // Customer name cannot be null, empty, or only whitespace.
        if (customerName == null || customerName.trim().isEmpty()) {
            System.out.println("Customer name cannot be empty.");
            return;
        }

        // Calculate the total rental charge.
        // Formula: Daily rent multiplied by number of days.
        double total = vehicle.getRentPerDay() * days;

        // Create a rental record containing customer and rental details.
        Rental rental = new Rental(
            id, customerName.trim(), days, total
        );

        // Store the rental in the HashMap using the vehicle ID.
        activeRentals.put(id, rental);

        // Mark the vehicle as unavailable after renting.
        vehicle.setAvailable(false);

        // Display the rental confirmation and total charge.
        System.out.println("Vehicle rented successfully!");
        System.out.println("Customer: " + customerName);
        System.out.println("Vehicle: " + vehicle.getType());
        System.out.println("Rental days: " + days);
        System.out.println("Total charge: Rs." + total);
    }

    // Returns a previously rented vehicle to the system.
    public void returnVehicle(int id) {

        // Find the vehicle using its ID.
        Vehicle vehicle = findVehicle(id);

        // Stop if the vehicle ID is invalid.
        if (vehicle == null) {
            System.out.println("Invalid vehicle ID.");
            return;
        }

        // Prevent returning a vehicle that is not rented.
        if (vehicle.isAvailable()) {
            System.out.println("This vehicle is not currently rented.");
            return;
        }

        // Remove the rental record from the active rentals map.
        // The removed record is stored in the rental variable.
        Rental rental = activeRentals.remove(id);

        // Mark the returned vehicle as available again.
        vehicle.setAvailable(true);

        System.out.println("Vehicle returned successfully!");

        // Display the details of the completed rental if found.
        if (rental != null) {
            System.out.println("Rental details:");
            rental.display();
        }
    }

    // Displays all currently active rental records.
    public void showActiveRentals() {

        // Check whether any active rentals exist.
        if (activeRentals.isEmpty()) {
            System.out.println("No active rentals.");
            return;
        }

        System.out.println("\n--- Active Rentals ---");

        // values() provides all rental records stored in the map.
        for (Rental rental : activeRentals.values()) {
            rental.display();
        }
    }

    // Searches the vehicle list and returns the matching vehicle.
    // This method is private because it is an internal operation
    // used by RentalService.
    private Vehicle findVehicle(int id) {

        // Compare the requested ID with each vehicle's ID.
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId() == id) {
                return vehicle;
            }
        }

        // Return null if no vehicle matches the requested ID.
        return null;
    }
}

// Main class: program execution starts from main().
public class Main {

    public static void main(String[] args) {

        // Scanner reads user input from the console.
        Scanner sc = new Scanner(System.in);

        // Create the rental service and load sample vehicles.
        RentalService service = new RentalService();

        // Keep displaying the menu until the user chooses Exit.
        while (true) {

            System.out.println("\n===== VEHICLE RENTAL PLATFORM =====");
            System.out.println("1. Display All Vehicles");
            System.out.println("2. Display Available Vehicles");
            System.out.println("3. Rent a Vehicle");
            System.out.println("4. Return a Vehicle");
            System.out.println("5. View Active Rentals");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            // try-catch prevents invalid numeric input from
            // terminating the program unexpectedly.
            try {

                // Read the menu choice and convert it to an integer.
                int choice = Integer.parseInt(sc.nextLine().trim());

                // Execute the operation selected by the user.
                switch (choice) {

                    case 1:
                        // Display every registered vehicle.
                        service.showVehicles();
                        break;

                    case 2:
                        // Display vehicles available for rent.
                        service.showAvailableVehicles();
                        break;

                    case 3:
                        // Collect the vehicle ID, customer name,
                        // and rental duration from the user.
                        System.out.print("Enter vehicle ID: ");
                        int rentId = Integer.parseInt(sc.nextLine().trim());

                        System.out.print("Enter customer name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter number of rental days: ");
                        int days = Integer.parseInt(sc.nextLine().trim());

                        // Call the method that processes the rental.
                        service.rentVehicle(rentId, name, days);
                        break;

                    case 4:
                        // Ask which vehicle the customer wants to return.
                        System.out.print("Enter vehicle ID to return: ");
                        int returnId = Integer.parseInt(sc.nextLine().trim());

                        // Process the vehicle return.
                        service.returnVehicle(returnId);
                        break;

                    case 5:
                        // Display all ongoing rentals.
                        service.showActiveRentals();
                        break;

                    case 6:
                        // Close the scanner and terminate the program.
                        System.out.println("Thank you for using the platform!");
                        sc.close();
                        return;

                    default:
                        // Handle menu choices outside the range 1–6.
                        System.out.println("Invalid choice. Please try again.");
                }

            } catch (NumberFormatException e) {

                // Handle input that cannot be converted to an integer,
                // such as entering letters instead of a menu choice.
                System.out.println("Invalid input. Please enter a valid number.");

            } catch (Exception e) {

                // Handle other unexpected exceptions.
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }
    }
}



//To Run
// javac Main.java
// java Main
