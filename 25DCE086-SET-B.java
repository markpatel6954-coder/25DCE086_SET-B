package kitchen.model;
final class Menu {
    private Menu() {}
    public static int price(String s) throws ItemUnavailableException {
        switch(s) {
            case "Pizza": return 300;
            case "Pasta": return 250;
            case "Soup": return 150;
            default: throw new ItemUnavailableException(s);
        }
    }
}
public class ItemUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;
    public ItemUnavailableException(String s) {
        super(s + " is not on the menu.");
    }
}
class DaySales {
    private int count=0, total=0;
    public synchronized int issueBill(int a) {
        total += a;
        return ++count;
    }
    public synchronized int getBillCount() { return count; }
    public synchronized int getTotal() { return total; }
}
abstract class Counter implements Runnable {
    String name;
    String[] items;
    DaySales sales;
    int bills=0, rejected=0, amount=0;
    public Counter(String n, String[] i, DaySales s) {
        name=n; items=i; sales=s;
    }
    public abstract int extraCharge();
    public void run() {
        for(String item:items) {
            try {
                int p=Menu.price(item)+extraCharge();
                Thread.sleep(50);
                int b=sales.issueBill(p);
                bills++; amount+=p;
                System.out.println(String.format("B%02d",b)+
                    " "+name+" "+item+" Rs. "+p);
            } catch(ItemUnavailableException e) {
                rejected++;
                System.out.println(name+" rejected: "+e.getMessage());
            } catch(InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
    public String getName() { return name; }
    public int getBills() { return bills; }
    public int getRejected() { return rejected; }
    public int getAmount() { return amount; }
}
class DineInCounter extends Counter {
    public DineInCounter(String[] i, DaySales s) {
        super("Dine-in",i,s);
    }
    public int extraCharge() { return 20; }
}
class OnlineCounter extends Counter {
    public OnlineCounter(String[] i, DaySales s) {
        super("Online",i,s);
    }
    public int extraCharge() { return 40; }
}
class Main {
    public static void main(String[] args) throws InterruptedException {
        DaySales s=new DaySales();
        Counter[] c={
            new DineInCounter(new String[]{"Pizza","Soup","Sushi","Pasta"},s),
            new OnlineCounter(new String[]{"Soup","Pasta","Burger","Pizza"},s)
        };
        Thread[] t=new Thread[2];
        for(int i=0;i<2;i++) {
            t[i]=new Thread(c[i],c[i].getName());
            t[i].start();
        }
        for(Thread x:t) x.join();
        int r=0;
        System.out.println("---- Day summary ----");
        for(Counter x:c) {
            System.out.println(x.getName()+": "+x.getBills()+
                " bill(s), "+x.getRejected()+" rejected, Rs. "+x.getAmount());
            r+=x.getRejected();
        }
        System.out.println("Total bills: "+s.getBillCount());
        System.out.println("Rejected: "+r);
        System.out.println("Day total: Rs. "+s.getTotal());
    }
}
