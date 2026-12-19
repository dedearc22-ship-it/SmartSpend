import java.nio.file.*;
import java.math.BigDecimal;
public class SmartSpendTest {
    static BigDecimal money(String s) { return new BigDecimal(s); }
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); System.out.println("PASS: " + name); }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("smartspend-test"); Path file = dir.resolve("test.properties");
        try {
            SmartSpend a = new SmartSpend(file);
            check(a.highestCategory() == null, "empty map");
            a.add("Food", money("25")); a.add("FOOD", money("15")); a.add("Gas", money("30"));
            check(a.total().compareTo(money("70")) == 0, "total and category aggregation");
            check(a.ranked().size() == 2, "case normalization");
            check("food".equals(a.highestCategory()), "highest category");
            check("gas".equals(a.ranked().get(1).getKey()), "sorting");
            a.setBudget(money("100")); check(a.remaining().compareTo(money("30")) == 0, "budget");
            try { a.add("2", money("3")); throw new AssertionError(); } catch (IllegalArgumentException e) { check(true,"numeric category rejected"); }
            try { a.add("Food", money("-3")); throw new AssertionError(); } catch (IllegalArgumentException e) { check(true,"negative amount rejected"); }
            a.save(); SmartSpend b = new SmartSpend(file); b.load();
            check(b.total().compareTo(money("70")) == 0, "expense persistence");
            check(b.remaining().compareTo(money("30")) == 0, "budget persistence");
        } finally { Files.deleteIfExists(file); Files.deleteIfExists(dir); }
    }
}
