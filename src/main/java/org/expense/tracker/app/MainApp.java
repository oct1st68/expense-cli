package org.expense.tracker.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.expense.tracker.model.Expense;
public class MainApp{
    public static void main(String[] args) {
        Expense e = new Expense(1, LocalDate.of(2026, 1, 3), "shit", "bla bla", new BigDecimal("1000"));
        System.out.println(e.toString());
    }
}
