package org.expense.tracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Expense{
	private int id;
    private LocalDate date;
    private String category;
    private String description;
    private BigDecimal amount;


    public Expense(int id, LocalDate date, String category, String description, BigDecimal amount){
        this.id = id;
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    // getters
    public int getID(){
        return this.id;
    }

    public LocalDate getDate(){
        return this.date;
    }

    public String getCategory(){
        return this.category;
    }

    public String getDescription(){
        return this.description;
    }

    public BigDecimal getAmount(){
        return this.amount;
    }


    // Setters
    public void setID(int id){
        this.id = id;
    }

    public void setDate(LocalDate date){
        this.date = date;
    }

    public void setCategory(String category){
        this.category = category;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public void setAmount(BigDecimal amount){
        this.amount = amount;
    }

    @Override
    public String toString(){
        return "{Expense:" +
                "id: " + id +
                ", date: " + date +
                ", category: " + category + '\'' +
                ", description: " + description + '\'' +
                ", amount: " + amount +
                "}";
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || this.getClass() != o.getClass()) return false;
        Expense e = (Expense) o;
        return id == e.id && Objects.equals(date, e.date) &&
                Objects.equals(category, e.category) &&
                Objects.equals(description, e.description) &&
                Objects.equals(amount, e.amount);
    }

    @Override
    public int hashCode(){
        return Objects.hash(id, date, category, description, amount);
    }

}
