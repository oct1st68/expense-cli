package org.expense.tracker.service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.expense.tracker.model.Expense;


public class ExpenseService{
    private List<Expense> expenses = new ArrayList<>();
    private int nextId = 1;

    public Expense add(LocalDate date, String category, String description, BigDecimal amount){
        Expense e = new Expense(nextId++, date, category, description, amount);
        expenses.add(e);
        return e;
    }

    public List<Expense> getAll(){
        return new ArrayList<>(expenses);
    }

    public Optional<Expense> findById(int id){
        return expenses.stream().filter(e -> e.getId() == id).findFirst();
    }

    public boolean update(int id, LocalDate date, String category, String description, BigDecimal amount){
        Optional<Expense> found = findById(id);
        if(found.isEmpty()){
            return false;
        }
        Expense e = found.get();
        e.setDate(date);
        e.setCategory(category);
        e.setDescription(description);
        e.setAmount(amount);
        return true;
    }

    public boolean delete(int id){
        return expenses.removeIf(e -> e.getId() == id);
    }

    public BigDecimal total(){
        return expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
