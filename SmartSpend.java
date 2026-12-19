import java.util.*;
import java.nio.file.*;
import java.io.*;
import java.math.BigDecimal;
import java.time.YearMonth;

public class SmartSpend {
    private final TreeMap<String, BigDecimal> expenses = new TreeMap<>();
    private BigDecimal budget = BigDecimal.ZERO;
    private final Path file;
    public SmartSpend(Path file) { this.file = file; }
    public void add(String category, BigDecimal amount) {
        category = category.trim().toLowerCase(Locale.ROOT);
        if (!category.matches("[a-zA-Z ]+") || amount.signum() <= 0 || amount.scale() > 2)
            throw new IllegalArgumentException("Use a letter-only category and positive amount with up to two decimal places.");
        expenses.merge(category, amount, BigDecimal::add);
    }
    public void setBudget(BigDecimal amount) {
        if (amount.signum() < 0 || amount.scale() > 2) throw new IllegalArgumentException("Invalid budget.");
        budget = amount;
    }
    public int categoryCount() {
    return expenses.size();

}
    public BigDecimal total() {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal amount : expenses.values()) sum = sum.add(amount);
        return sum;
    }
    public List<Map.Entry<String, BigDecimal>> ranked() {
        List<Map.Entry<String, BigDecimal>> result = new ArrayList<>(expenses.entrySet());
        result.sort(Map.Entry.<String, BigDecimal>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));
        return result;
    }
    public String highestCategory() { return expenses.isEmpty() ? null : ranked().get(0).getKey(); }
    public BigDecimal remaining() { return budget.subtract(total()); }
    public void save() throws IOException {
        Properties p = new Properties();
        p.setProperty("budget", budget.toPlainString());
        expenses.forEach((k,v) -> p.setProperty("expense." + k, v.toPlainString()));
        Path temp = Files.createTempFile(file.toAbsolutePath().getParent(), "smartspend-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) { p.store(out, "SmartSpend monthly totals"); }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }
    public void load() throws IOException {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        SmartSpend loaded = new SmartSpend(file);
        loaded.setBudget(new BigDecimal(p.getProperty("budget", "0")));
        for (String key : p.stringPropertyNames())
            if (key.startsWith("expense.")) loaded.add(key.substring(8), new BigDecimal(p.getProperty(key)));
        expenses.clear(); expenses.putAll(loaded.expenses); budget = loaded.budget;
    }
    public static void main(String[] args) {
        SmartSpend app = new SmartSpend(Paths.get("smartspend-" + YearMonth.now() + ".properties"));
        try { app.load(); } catch (IOException | IllegalArgumentException e) { System.out.println("Cannot load data: " + e.getMessage()); return; }
        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== SmartSpend | " + YearMonth.now() + " ===\n1. Add expense\n2. Ranked categories\n3. Spending summary\n4. Set monthly budget\n5. Highest category\n6. Exit");
                System.out.print("Choose: ");
                if (!in.hasNextLine()) return;
                try {
                    switch (in.nextLine().trim()) {
                        case "1":
                            System.out.print("Category: "); String category = in.nextLine();
                            System.out.print("Amount: "); app.add(category, new BigDecimal(in.nextLine().trim()));
                            app.save(); System.out.println("Expense saved."); break;
                        case "2":
                            if (app.expenses.isEmpty()) System.out.println("No expenses recorded.");
                            for (Map.Entry<String, BigDecimal> e : app.ranked()) System.out.printf("%s: $%.2f%n", e.getKey(), e.getValue());
                            break;
                      case "3":
    System.out.printf("Total: $%.2f%nBudget: $%.2f%nRemaining: $%.2f%n",
        app.total(), app.budget, app.remaining());

    System.out.println("Total spending categories: " + app.categoryCount());

    if (app.budget.signum() > 0 && app.remaining().signum() < 0)
        System.out.println("Over budget!");

    break;

                        case "4":
                            System.out.print("Monthly budget: "); app.setBudget(new BigDecimal(in.nextLine().trim())); app.save(); System.out.println("Budget saved."); break;
                        case "5":
                            String highest = app.highestCategory();
                            System.out.println(highest == null ? "No expenses recorded." : highest + ": $" + app.expenses.get(highest)); break;
                        case "6": return;
                        default: System.out.println("Invalid option.");
                    }
                } catch (IllegalArgumentException e) { System.out.println("Invalid input: " + e.getMessage()); }
                catch (IOException e) { System.out.println("Save failed; changes may not persist: " + e.getMessage()); }
                catch (NoSuchElementException e) { return; }
            }
        }
    }
}
