import java.util.Date;


public class Transaction {
    private String curr_date;
    private int sum;
    private String type_operation;
    private account destination;
    private account sender;

    public Transaction(String type_operation, int sum, account dest, account send) {
        Date data = new Date();
        curr_date = data.toString();
        this.type_operation = type_operation;
        this.sum = sum;
        destination = dest;
        sender = send;
    }

    public Transaction(String type_operation, int sum, account dest) {
        Date data = new Date();
        curr_date = data.toString();
        destination = dest;
        this.type_operation = type_operation;
        this.sum = sum;
    }

    public String getCurr_date()
    {
        return curr_date;
    }
    public String getType_operation()
    {
        return type_operation;
    }
    public int getSum() {return sum;}
    public account getDestination()
    {
        return destination;
    }
    public account getSender()
    {
        return sender;
    }
}


