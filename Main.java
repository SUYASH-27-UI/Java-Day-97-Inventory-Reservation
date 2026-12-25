import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

class Product {
    private String name;
    private int availableStock;
    private int reservedStock;

    public Product(String name, int stock) {
        this.name = name;
        this.availableStock = stock;
        this.reservedStock = 0;
    }

    public synchronized boolean reserve(int quantity) {
        if (quantity <= 0 || quantity > availableStock) {
            return false;
        }

        availableStock -= quantity;
        reservedStock += quantity;

        return true;
    }

    public synchronized boolean release(int quantity) {
        if (quantity <= 0 || quantity > reservedStock) {
            return false;
        }

        reservedStock -= quantity;
        availableStock += quantity;

        return true;
    }

    public synchronized void display(String id) {
        System.out.println(
            id + " | " + name +
            " | Available: " + availableStock +
            " | Reserved: " + reservedStock
        );
    }
}


class Inventory {
    private Map<String, Product> products =
        new ConcurrentHashMap<>();

    public void addProduct(String id, String name, int stock) {
        if (stock < 0 || id.trim().isEmpty() || name.trim().isEmpty()) {
            System.out.println("Invalid product details!");
            return;
        }

        Product product = new Product(name, stock);

        if (products.putIfAbsent(id, product) != null) {
            System.out.println("Product ID already exists!");
        } else {
            System.out.println("Product added successfully!");
        }
    }

    public void reserveProduct(String id, int quantity) {
        Product product = products.get(id);

        if (product == null) {
            System.out.println("Product not found!");
            return;
        }

        if (product.reserve(quantity)) {
            System.out.println("Product reserved successfully!");
        } else {
            System.out.println("Reservation failed! Check stock or quantity.");
        }
    }

    public void releaseProduct(String id, int quantity) {
        Product product = products.get(id);

        if (product == null) {
            System.out.println("Product not found!");
            return;
        }

        if (product.release(quantity)) {
            System.out.println("Reservation released successfully!");
        } else {
            System.out.println("Release failed! Check reserved quantity.");
        }
    }

    public void showInventory() {
        System.out.println("\n===== INVENTORY =====");

        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        for (Map.Entry<String, Product> entry : products.entrySet()) {
            entry.getValue().display(entry.getKey());
        }
    }
}


public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Inventory inventory = new Inventory();

        inventory.addProduct("P101", "Laptop", 10);
        inventory.addProduct("P102", "Keyboard", 20);
        inventory.addProduct("P103", "Mouse", 30);

        while (true) {
            System.out.println("\n===== INVENTORY MANAGEMENT =====");
            System.out.println("1. Add Product");
            System.out.println("2. Reserve Product");
            System.out.println("3. Release Reservation");
            System.out.println("4. Show Inventory");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();

            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number!");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter product ID: ");
                    String id = sc.nextLine();

                    System.out.print("Enter product name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter stock quantity: ");

                    try {
                        int stock = Integer.parseInt(sc.nextLine());
                        inventory.addProduct(id, name, stock);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid stock quantity!");
                    }
                    break;

                case 2:
                    System.out.print("Enter product ID: ");
                    id = sc.nextLine();

                    System.out.print("Enter quantity to reserve: ");

                    try {
                        int quantity = Integer.parseInt(sc.nextLine());
                        inventory.reserveProduct(id, quantity);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity!");
                    }
                    break;

                case 3:
                    System.out.print("Enter product ID: ");
                    id = sc.nextLine();

                    System.out.print("Enter quantity to release: ");

                    try {
                        int quantity = Integer.parseInt(sc.nextLine());
                        inventory.releaseProduct(id, quantity);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid quantity!");
                    }
                    break;

                case 4:
                    inventory.showInventory();
                    break;

                case 5:
                    System.out.println("Thank you for using Inventory System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
