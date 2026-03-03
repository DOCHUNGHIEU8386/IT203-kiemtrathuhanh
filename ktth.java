import java.util.*;

interface IRepository<T> {
    boolean add(T item);
    boolean removeById(String id);
    T findById(String id);
    List<T> findAll();
}

abstract class Product {
    protected String id;
    protected String name;
    protected double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public double getPrice() {
        return price;
    }

    public abstract double calculateFinalPrice();

    public void displayInfo() {
        System.out.println("ID: " + id +
                " | Name: " + name +
                " | Price: " + price);
    }
}

class ElectronicProduct extends Product {
    private int warrantyMonths;

    public ElectronicProduct(String id, String name, double price, int warrantyMonths) {
        super(id, name, price);
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public double calculateFinalPrice() {
        if (warrantyMonths > 12) {
            return price + 1_000_000;
        }
        return price;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Warranty: " + warrantyMonths + " months");
    }
}

class FoodProduct extends Product {
    private int discountPercent;

    public FoodProduct(String id, String name, double price, int discountPercent) {
        super(id, name, price);
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateFinalPrice() {
        return price - (price * discountPercent / 100);
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Discount: " + discountPercent + "%");
    }
}

class ProductRepository implements IRepository<Product> {

    private ArrayList<Product> list = new ArrayList<>();
    private HashMap<String, Product> map = new HashMap<>();

    @Override
    public boolean add(Product item) {
        if (item == null || map.containsKey(item.getId())) {
            return false;
        }
        list.add(item);
        map.put(item.getId(), item);
        return true;
    }

    @Override
    public boolean removeById(String id) {
        Product p = map.remove(id);
        if (p == null) return false;
        list.remove(p);
        return true;
    }

    @Override
    public Product findById(String id) {
        return map.get(id);
    }

    @Override
    public List<Product> findAll() {
        return list;
    }

    public Map<String, Integer> statisticByType() {
        Map<String, Integer> result = new HashMap<>();

        for (Product p : list) {
            String type = p.getClass().getSimpleName();
            result.put(type, result.getOrDefault(type, 0) + 1);
        }
        return result;
    }
}

public class ktth {
    public static void main(String[] args) {

        ProductRepository repo = new ProductRepository();

        repo.add(new ElectronicProduct("E01", "Laptop", 15000000, 24));
        repo.add(new ElectronicProduct("E02", "TV", 8000000, 12));
        repo.add(new FoodProduct("F01", "Milk", 30000, 10));
        repo.add(new FoodProduct("F02", "Cake", 50000, 20));

        System.out.println("===== DANH SÁCH SẢN PHẨM =====");
        for (Product p : repo.findAll()) {
            p.displayInfo();
            System.out.println("Final Price: " + p.calculateFinalPrice());
            System.out.println("-----------------------");
        }

        System.out.println("\n===== TÌM SẢN PHẨM E01 =====");
        Product found = repo.findById("E01");
        if (found != null) {
            found.displayInfo();
        } else {
            System.out.println("Không tìm thấy");
        }

        System.out.println("\n===== SẮP XẾP THEO GIÁ =====");
        List<Product> sortedList = new ArrayList<>(repo.findAll());
        Collections.sort(sortedList, Comparator.comparing(Product::getPrice));

        for (Product p : sortedList) {
            System.out.println(p.getId() + " - " + p.getPrice());
        }

        System.out.println("\n===== THỐNG KÊ =====");
        Map<String, Integer> stats = repo.statisticByType();
        for (String key : stats.keySet()) {
            System.out.println(key + ": " + stats.get(key));
        }
    }
}