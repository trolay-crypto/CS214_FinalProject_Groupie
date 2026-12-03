import exceptions.DuplicateIdException;
import exceptions.ItemUnavailableException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import model.Drink;
import model.Meal;
import model.MenuItem;
import model.Order;
import model.Snack;
import storage.FileMenuStore;
import storage.FileOrderStore;

/** Console test for the model and storage, with no window. Run it before building the GUI. */
public class ConsoleTest {

    private static int failures = 0;

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failures++;
    }

    /**
     * Runs all checks and prints PASS or FAIL for each.
     * @param args not used
     * @throws Exception if a test setup step fails
     */
    public static void main(String[] args) throws Exception {
        // Polymorphism: one loop, three kinds of items
        Meal meal = new Meal("M-100", "Test Meal", 60, true);
        Drink drink = new Drink("D-100", "Test Drink", 20);
        drink.setSize("L");
        Snack snack = new Snack("S-100", "Test Snack", 10);
        snack.setPieces(3);
        MenuItem[] all = {meal, drink, snack};
        double sum = 0;
        for (MenuItem item : all) sum += item.computePrice();
        check("polymorphic total = 75 + 40 + 30 = 145", Math.abs(sum - 145.0) < 0.001);

        // Validation
        try { meal.setBasePrice(-5); check("negative price rejected", false); }
        catch (IllegalArgumentException e) { check("negative price rejected", true); }
        try { drink.setSize("XL"); check("bad drink size rejected", false); }
        catch (IllegalArgumentException e) { check("bad drink size rejected", true); }
        try { new Meal("", "x", 5); check("empty ID rejected", false); }
        catch (IllegalArgumentException e) { check("empty ID rejected", true); }

        // Orders and exceptions
        Order order = new Order("O-900", "Test Customer");
        order.addItem(meal, 2);
        order.addItem(drink);
        check("order subtotal = 150 + 40 = 190", Math.abs(order.getSubtotal() - 190.0) < 0.001);
        order.setDiscountPercent(10);
        check("10% discount total = 171", Math.abs(order.getTotal() - 171.0) < 0.001);
        meal.setAvailable(false);
        try { order.addItem(meal); check("unavailable item rejected", false); }
        catch (ItemUnavailableException e) { check("unavailable item rejected", true); }

        // Files: good data
        FileMenuStore menu = new FileMenuStore(Path.of("data", "menu.csv"));
        List<String> problems = menu.load();
        check("menu.csv loads with no problems (" + menu.findAll().size() + " items)",
                problems.isEmpty() && menu.findAll().size() == 7);
        FileOrderStore orders = new FileOrderStore(Path.of("data", "orders.csv"), menu);
        List<String> orderProblems = orders.load();
        check("orders.csv loads with no problems (" + orders.findAll().size() + " orders)",
                orderProblems.isEmpty() && orders.findAll().size() == 2);
        check("next order ID is O-003", orders.nextOrderId().equals("O-003"));

        // Duplicate ID
        try { menu.add(new Meal("M-001", "Copy", 10)); check("duplicate ID rejected", false); }
        catch (DuplicateIdException e) { check("duplicate ID rejected", true); }

        // Files: damaged data must not crash
        FileMenuStore damaged = new FileMenuStore(Path.of("data", "menu_damaged.csv"));
        List<String> report = damaged.load();
        report.forEach(r -> System.out.println("      reported: " + r));
        check("damaged file: 2 good lines loaded, 4 bad lines reported",
                damaged.findAll().size() == 2 && report.size() == 4);

        // Save then load again (persistence)
        Path temp = Files.createTempFile("menu", ".csv");
        FileMenuStore saver = new FileMenuStore(temp);
        saver.add(new Meal("M-001", "Saved Meal", 50, true));
        saver.save();
        FileMenuStore reloaded = new FileMenuStore(temp);
        reloaded.load();
        check("saved data is still there after reload",
                reloaded.find("M-001") != null && reloaded.find("M-001").getName().equals("Saved Meal"));
        Files.deleteIfExists(temp);

        System.out.println(failures == 0 ? "\nALL TESTS PASSED" : "\n" + failures + " TEST(S) FAILED");
    }
}
