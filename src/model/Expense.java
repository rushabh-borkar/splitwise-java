package model;

import java.util.List;

public class Expense {
    private String expenseId;
    private String description;
    private double amount;
    private User paidBy; //Real Object Relationship
    private List<User> participants;

    public Expense(String expenseId,String description,double amount,User paidBy,List<User> participants)
    {
            this.expenseId = expenseId;
            this.description = description;
            this.amount = amount;
            this.paidBy = paidBy;
            this.participants = participants;
    }
    public String getExpenseId()
    {
        return expenseId;
    }
    public String getDescription()
    {
        return description;
    }
    public double getAmount()
    {
        return amount;
    }
    public User getPaidBy()
    {
        return paidBy;
    }
    public List<User> getParticipants()
    {
        return participants;
    }

    @Override
    public String toString(){
        return this.expenseId + " " +  this.description + " " +
                this.amount + " "+this.paidBy + " " +
                this.participants;
    }


}
