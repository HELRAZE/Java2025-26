import java.util.*;
import java.util.Random;
public class account {
    private String name;
    private int BIK;
    private int balance; // 0

    public account(String Name) {
        Random random = new Random();
        name = Name; //например как в Т банке
        balance = 0;
        BIK = 1000000 + random.nextInt(9000000);
    }

    public account(String name, int balance)
    {
        this.name = name;
        this.balance = balance;
    }

    public String getName()
    {
        return name;
    }
    public int getBIK()
    {
        return BIK;
    }
    public int getBalance()
    {
        return balance;
    }
    public void setBalance(int val)
    {
        balance += val;
    }

}
