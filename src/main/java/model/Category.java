package model;

import java.math.BigDecimal;

public class Category {
    private Integer id;
    private String name;
    private BigDecimal monthlyBudget;

    public Category(String name) {
        this.name = name;
    }

    public Category(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Category(int id, String name, BigDecimal monthlyBudget){
        this.id = id;
        this.name = name;
        this.monthlyBudget = monthlyBudget;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMonthlyBudget(){
        return monthlyBudget;
    }

    public void setMonthlyBudget(BigDecimal monthlyBudget){
        this.monthlyBudget = monthlyBudget;
    }

    @Override
    public String toString() {
        return id + ". " + name + ". " + monthlyBudget;
    }
}