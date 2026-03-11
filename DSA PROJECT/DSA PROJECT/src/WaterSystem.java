import java.util.*;

// =====================================================
// DSA PROJECT: WATER BILLING MANAGEMENT SYSTEM
// =====================================================

// CO Mapping:
// CO1 – Searching & Sorting Algorithms (Merge Sort, Binary Search)
// CO2 – Abstract Data Types using List (ArrayList)
// CO3 – Stack Data Structure for Undo functionality
// CO4 – Hash Tables using HashMap for fast data access



// -----------------------------------------------------
// DATA MODEL
// -----------------------------------------------------

class PendingReading {

    String month;
    double prev, curr, units;

    public PendingReading(String month, double prev, double curr) {
        this.month = month;
        this.prev = prev;
        this.curr = curr;
        this.units = curr - prev;
    }
}



class Bill {

    String month;
    double prev, curr, units, rate, amount;

    public Bill(String m, double p, double c, double r) {
        this.month = m;
        this.prev = p;
        this.curr = c;
        this.units = c - p;
        this.rate = r;
        this.amount = this.units * r;
    }
}



// -----------------------------------------------------
// LIST ADT + STACK
// -----------------------------------------------------

class House {

    String houseId, owner, password;

    // CO2: List ADT (ArrayList) used to store all bills of a house
    List<Bill> bills = new ArrayList<>();

    // CO4: HashMap used for fast lookup of pending readings by month
    Map<String, PendingReading> pendingReadings = new HashMap<>();

    // -----------------------------------------------------
    // CO3: STACK ADT
    // Used to store reading history and allow undo operation
    // -----------------------------------------------------
    Stack<PendingReading> readingHistory = new Stack<>();


    public House(String id, String owner, String pass) {
        this.houseId = id;
        this.owner = owner;
        this.password = pass;
    }
}



// -----------------------------------------------------
// HASH TABLE
// -----------------------------------------------------

class Community {

    String name, adminId, adminPass;

    // CO4: HashMap storing houses for fast search, insert, delete
    Map<String, House> houses = new HashMap<>();

    public Community(String n, String id, String p) {
        name = n;
        adminId = id;
        adminPass = p;
    }
}



public class WaterSystem {

    static Scanner input = new Scanner(System.in);

    // CO4: Hash table storing all communities
    static Map<String, Community> communityDB = new HashMap<>();



    public static void main(String[] args) {

        while (true) {

            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Create Community");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            int choice = input.nextInt();

            if (choice == 1)
                createCommunity();

            else if (choice == 2)
                loginFlow();

            else
                break;
        }
    }



// -----------------------------------------------------
// CREATE COMMUNITY
// -----------------------------------------------------

    static void createCommunity() {

        System.out.print("Community Name: ");
        String name = input.next();

        System.out.print("Set Admin ID: ");
        String aId = input.next();

        System.out.print("Set Admin Pass: ");
        String aPass = input.next();

        // CO4: Insert community into HashMap
        communityDB.put(name, new Community(name, aId, aPass));

        System.out.println("Community Created!");
    }



// -----------------------------------------------------
// LOGIN
// -----------------------------------------------------

    static void loginFlow() {

        System.out.print("Community Name: ");
        String cName = input.next();

        // CO4: HashMap lookup for community
        if (!communityDB.containsKey(cName)) {
            System.out.println("Not found!");
            return;
        }

        Community comm = communityDB.get(cName);

        System.out.println("1. Admin 2. User");

        int role = input.nextInt();

        System.out.print("ID: ");
        String id = input.next();

        System.out.print("Pass: ");
        String pass = input.next();


        if (role == 1 && id.equals(comm.adminId) && pass.equals(comm.adminPass))
            adminMenu(comm);

        else if (role == 2 &&
                comm.houses.containsKey(id) &&
                comm.houses.get(id).password.equals(pass))
            userMenu(comm.houses.get(id));

        else
            System.out.println("Invalid Login!");
    }



// -----------------------------------------------------
// CO1: MERGE SORT
// Sorting houses before displaying/searching
// Time Complexity: O(n log n)
// -----------------------------------------------------

    static void mergeSort(List<House> list, int left, int right) {

        if (left < right) {

            int mid = (left + right) / 2;

            mergeSort(list, left, mid);
            mergeSort(list, mid + 1, right);

            merge(list, left, mid, right);
        }
    }


    static void merge(List<House> list, int left, int mid, int right) {

        int n1 = mid - left + 1;
        int n2 = right - mid;

        House[] L = new House[n1];
        House[] R = new House[n2];

        for (int i = 0; i < n1; i++)
            L[i] = list.get(left + i);

        for (int j = 0; j < n2; j++)
            R[j] = list.get(mid + 1 + j);

        int i = 0, j = 0, k = left;

        while (i < n1 && j < n2) {

            if (L[i].houseId.compareTo(R[j].houseId) <= 0) {
                list.set(k, L[i]);
                i++;
            } else {
                list.set(k, R[j]);
                j++;
            }

            k++;
        }

        while (i < n1) {
            list.set(k, L[i]);
            i++;
            k++;
        }

        while (j < n2) {
            list.set(k, R[j]);
            j++;
            k++;
        }
    }



// -----------------------------------------------------
// CO1: BINARY SEARCH
// Efficient search for house ID
// Time Complexity: O(log n)
// -----------------------------------------------------

    static House binarySearch(List<House> houses, String key) {

        int low = 0;
        int high = houses.size() - 1;

        while (low <= high) {

            int mid = (low + high) / 2;

            int cmp = houses.get(mid).houseId.compareTo(key);

            if (cmp == 0)
                return houses.get(mid);

            else if (cmp < 0)
                low = mid + 1;

            else
                high = mid - 1;
        }

        return null;
    }



// -----------------------------------------------------
// ADMIN MENU
// -----------------------------------------------------

    static void adminMenu(Community comm) {

        while (true) {

            System.out.println("\n--- ADMIN MENU ---");

            System.out.println("1) Add House");
            System.out.println("2) Add Reading");
            System.out.println("3) View All Houses ");
            System.out.println("4) Edit Reading");
            System.out.println("5) Calculate Bills");
            System.out.println("6) View All Bills");
            System.out.println("7) Delete House");
            System.out.println("8) Search House ");
            System.out.println("9) Undo Last Reading ");
            System.out.println("10) Logout");

            int opt = input.nextInt();


            switch (opt) {


                case 1:

                    System.out.print("House ID: ");
                    String hId = input.next();

                    System.out.print("Owner: ");
                    String own = input.next();

                    System.out.print("Pass: ");
                    String uPass = input.next();

                    // CO4: Insert house into HashMap
                    comm.houses.put(hId, new House(hId, own, uPass));

                    break;



                case 2:
                case 4:

                    System.out.print("House ID: ");
                    String id = input.next();

                    if (comm.houses.containsKey(id)) {

                        System.out.print("Month: ");
                        String m = input.next();

                        System.out.print("Previous Reading: ");
                        double p = input.nextDouble();

                        System.out.print("Current Reading: ");
                        double c = input.nextDouble();

                        PendingReading pr = new PendingReading(m, p, c);

                        comm.houses.get(id).pendingReadings.put(m, pr);

                        // CO3: Stack push operation (save history)
                        comm.houses.get(id).readingHistory.push(pr);

                        System.out.println("Reading saved");

                    }

                    break;



                case 3:

                    List<House> sorted = new ArrayList<>(comm.houses.values());

                    // CO1: Sorting houses before display
                    mergeSort(sorted, 0, sorted.size() - 1);

                    for (House h : sorted)
                        System.out.println(h.houseId + " | " + h.owner);

                    break;



                case 5:

                    System.out.print("Month: ");
                    String month = input.next();

                    System.out.print("Municipality Bill: ");
                    double muni = input.nextDouble();

                    System.out.print("Tanker Bill: ");
                    double tanker = input.nextDouble();

                    double totalUnits = 0;

                    for (House h : comm.houses.values()) {

                        if (h.pendingReadings.containsKey(month))
                            totalUnits += h.pendingReadings.get(month).units;

                    }

                    double rate = (muni + tanker) / totalUnits;

                    for (House h : comm.houses.values()) {

                        if (h.pendingReadings.containsKey(month)) {

                            PendingReading r = h.pendingReadings.remove(month);

                            h.bills.add(new Bill(month, r.prev, r.curr, rate));

                        }
                    }

                    System.out.println("Bills Calculated");

                    break;



                case 6:

                    comm.houses.forEach((k, h) -> {

                        System.out.println("House: " + k);

                        h.bills.forEach(b ->
                                System.out.println(b.month + " Rs." + b.amount));

                    });

                    break;



                case 7:

                    System.out.print("Enter ID: ");

                    // CO4: Delete house from HashMap
                    comm.houses.remove(input.next());

                    System.out.println("Deleted");

                    break;



                case 8:

                    List<House> arr = new ArrayList<>(comm.houses.values());

                    mergeSort(arr, 0, arr.size() - 1);

                    System.out.print("Enter House ID: ");
                    String key = input.next();

                    // CO1: Binary search for efficient lookup
                    House result = binarySearch(arr, key);

                    if (result != null)
                        System.out.println("Found: " + result.owner);
                    else
                        System.out.println("House not found");

                    break;



                case 9:

                    System.out.print("House ID: ");
                    String hid = input.next();

                    if (comm.houses.containsKey(hid)) {

                        House h = comm.houses.get(hid);

                        if (!h.readingHistory.isEmpty()) {

                            // CO3: Stack pop operation (undo last reading)
                            PendingReading last = h.readingHistory.pop();

                            h.pendingReadings.remove(last.month);

                            System.out.println("Last reading removed for month: " + last.month);

                        }

                        else
                            System.out.println("No reading to undo");

                    }

                    break;



                case 10:
                    return;

            }
        }
    }



// USER MENU

    static void userMenu(House house) {

        while (true) {

            System.out.println("\n--- USER MENU ---");

            System.out.println("1) View Bills");
            System.out.println("2) Logout");

            if (input.nextInt() == 1) {

                house.bills.forEach(b ->
                        System.out.println(b.month + " Amount: Rs." + b.amount));

            }
            else
                break;

        }
    }
}