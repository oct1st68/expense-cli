package org.expense.tracker.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.expense.tracker.model.Expense;
import org.expense.tracker.service.ExpenseService;
public class MainApp{
    public static void main(String[] args) {
        Expense e = new Expense(4, LocalDate.of(2026, 1, 3), "shit", "bla bla", new BigDecimal("1000"));
        System.out.println(e.toString());
        ExpenseService service = new ExpenseService();
        service.add(LocalDate.of(2026, 1, 3), "food", "lunch", new BigDecimal("50000"));
        service.add(LocalDate.of(2026, 3, 3), "An", "gay", new BigDecimal("181818"));
        service.add(LocalDate.of(2026, 5, 4), "Minh", "gay", new BigDecimal("363636"));
        // service.delete(3);
        service.getAll().forEach(System.out::println);
        // System.out.println(service.getAll());
        System.out.println(service.findById(2));
        System.out.println(service.total());
    }
}
