import java.time.LocalDate;
import java.util.*;

//   BASE CLASS
 class User {
    private String name;
    private String contact;

    public User(String name, String contact) {
        this.name = name;
        this.contact = contact;
    }

    public String getName() { return name; }
    public String getContact() { return contact; }
}

//   MEDICINE CLASS
class Medicine {
    private String name;
    private String type;
    private int quantity;
    private LocalDate expiryDate;

    public Medicine(String name, String type, int quantity, LocalDate expiryDate) {
        this.name = name;
        this.type = type;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public boolean isNearExpiry() {
        return expiryDate.isBefore(LocalDate.now().plusDays(30));
    }

    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }


}

 // REWARD SYSTEM
class RewardSystem {
    public static int calculatePoints(Medicine med) {
        return 10 * med.getQuantity();
    }

    public static String getBadge(int points) {
        if (points >= 100) return "Gold Donor";
        else if (points >= 50) return "Silver Donor";
        else return "Bronze Donor";
    }
}

//  DONOR CLASS
class Donor extends User {
    private ArrayList<Medicine> donatedMedicines = new ArrayList<>();
    private int totalPoints = 0;

    public Donor(String name, String contact) {
        super(name, contact);
    }

    public void donateMedicine(Medicine med) {
        donatedMedicines.add(med);
        int earned = RewardSystem.calculatePoints(med);
        totalPoints += earned;
        System.out.println("Medicine donated successfully! You earned " + earned + " points.");
        System.out.println("Current Badge: " + RewardSystem.getBadge(totalPoints));
    }

    public int getTotalPoints() { return totalPoints; }
    public ArrayList<Medicine> getDonatedMedicines() { return donatedMedicines; }

    public void showDonationSummary() {
        System.out.println("\n Donation Summary for " + getName() + " ");
        System.out.println("Total Donations: " + donatedMedicines.size());
        System.out.println("Total Points: " + totalPoints);
        System.out.println("Badge: " + RewardSystem.getBadge(totalPoints));

    }
}

//  DONATION SYSTEM
class DonationSystem {
    private ArrayList<Donor> donors = new ArrayList<>();
    private ArrayList<Medicine> allMedicines = new ArrayList<>();

    public Donor findDonorByName(String name) {
        for (Donor d : donors) {
            if (d.getName().equalsIgnoreCase(name)) return d;
        }
        return null;
    }

    public void registerDonor(String name, String contact) {
        Donor existing = findDonorByName(name);
        if (existing != null) {
            System.out.println("Donor already registered.");
            return;
        }
        donors.add(new Donor(name, contact));
        System.out.println("Donor Registered Successfully!");
    }

    public void addMedicine(Donor donor, Medicine med) {
        if (med.isExpired()) {
            System.out.println("Cannot donate expired medicine: " + med.getName());
        } else {
            allMedicines.add(med);
            donor.donateMedicine(med);
            if (med.isNearExpiry()) {
                System.out.println("Warning: " + med.getName() + " will expire soon!");
            }
        }
    }

    public void showAvailableMedicines() {
        System.out.println("\nAvailable Medicines ");
        boolean found = false;
        for (int i=0;i<allMedicines.size();i++) {
            if (!allMedicines.get(i).isExpired()) {
                System.out.println(" " + allMedicines.get(i).getName());
                found = true;
            }
        }
        if (!found) System.out.println("No valid medicines available currently.");
    }

    public void showAllDonors() {
        System.out.println("\nRegistered Donors");
        for (Donor d : donors) {
            System.out.println(" " + d.getName() + " | Points: " + d.getTotalPoints() + " | Badge: " + RewardSystem.getBadge(d.getTotalPoints()));
        }
    }
}

//  MAIN DRIVER
public class MedShare {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DonationSystem system = new DonationSystem();

        while (true) {
            System.out.println("\n Welcome to MedShare - Medicine Donation & Reward Tracker ");
            System.out.println("1. Register Donor");
            System.out.println("2. Donate Medicine");
            System.out.println("3. View Available Medicines");
            System.out.println("4. View My Rewards");
            System.out.println("5. Show All Donors");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");


            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println(" Invalid input, please enter a number.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Contact: ");
                    String contact = sc.nextLine();
                    system.registerDonor(name, contact);
                }

                case 2 -> {
                    System.out.print("Enter Donor Name: ");
                    String donorName = sc.nextLine();
                    Donor donor = system.findDonorByName(donorName);
                    if (donor == null) {
                        System.out.println("Donor not found. Please register first.");
                        break;
                    }
                    try {
                        System.out.print("Enter Medicine Name: ");
                        String medName = sc.nextLine();
                        System.out.print("Enter Type (Tablet/Syrup/etc): ");
                        String type = sc.nextLine();
                        System.out.print("Enter Quantity: ");
                        int qty = Integer.parseInt(sc.nextLine());
                        System.out.print("Enter Expiry Date (YYYY-MM-DD): ");
                        LocalDate exp = LocalDate.parse(sc.nextLine());

                        Medicine med = new Medicine(medName, type, qty, exp);
                        system.addMedicine(donor, med);
                    } catch (Exception e) {
                        System.out.println("Invalid input. Please try again.");
                    }
                }

                case 3 -> system.showAvailableMedicines();

                case 4 -> {
                    System.out.print("Enter Donor Name: ");
                    String donorName = sc.nextLine();
                    Donor donor = system.findDonorByName(donorName);
                    if (donor != null) donor.showDonationSummary();
                    else System.out.println("Donor not found.");
                }

                case 5 -> system.showAllDonors();

                case 6 -> {
                    System.out.println("Thank you for using MedShare. Stay healthy!");
                    sc.close();
                    return;
                }

                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
