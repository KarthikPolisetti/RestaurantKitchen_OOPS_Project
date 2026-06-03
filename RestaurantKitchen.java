package RestaurantKitchen;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.*;
import java.util.stream.Collectors;


class MenuItem{
    private final String dishName;
    private final  String id;
    private final double price;
    private final String dietaryCategory;
    public MenuItem(String dishName, String id,double price,String dietaryCategory ){
        if(dishName==null||dishName.isBlank()||(price<0)){
            throw new IllegalArgumentException("Name Cant Be Empty or  price  cant be negative");

        }
        this.dishName = dishName;
        this.id = id;
        this.price = price;
        this.dietaryCategory = dietaryCategory;
    }
    
    public String getDishName(){
        return dishName;
    }
    public String getId(){
        return id;
    }
    public double getPrice(){
        return price;
    }
    public String getDietaryCategory(){
        return dietaryCategory;
    }

    

}       


class CustomerTicket{
    private final String ticketId;
    private final String tableNumber;
    private  final List<MenuItem> items=new ArrayList<>();
    public CustomerTicket(String ticketId,String tableNumber,List<MenuItem> items){
        this.ticketId = ticketId;
        this.tableNumber = tableNumber;
        this.items.addAll(items);
        
    }

    public List<MenuItem> getItems(){
        return Collections.unmodifiableList(items);
    }

    public String getTicketId(){
        return ticketId;
    }

    public String getTableNumber(){
        return tableNumber;
    }


}


class KitchenExpediter{
    
        private final Map<String,CustomerTicket> activeOrders=new  HashMap<>();
    private final Set<String> completedOrders=new HashSet<>();

    public void addTicket(CustomerTicket ticket){

if(ticket==null){
    throw new IllegalArgumentException("Ticket Cant Be Null");
}

        String id=ticket.getTicketId();
        if(id==null|| id.isBlank() || completedOrders.contains(id) ){
            throw new IllegalArgumentException("Ticket ID Cant Be Empty or it is already completed");
        }

        activeOrders.put(id,ticket);
        
}


public synchronized boolean claimTicket(String ticketId){
    if(ticketId==null|| ticketId.isBlank()){
        throw new IllegalArgumentException("Ticket ID Cant Be Empty or it is already completed");
    }
     if(activeOrders.containsKey(ticketId)){
        CustomerTicket ticket=activeOrders.remove(ticketId);
        completedOrders.add(ticketId);
        return true;
     }
     return false;
}



}


class ChefTask implements Runnable{
    private final KitchenExpediter expediter;
    private final String ticketId;
        public ChefTask(KitchenExpediter expediter,String ticketId){
            if (expediter == null || ticketId == null || ticketId.isBlank()) {
    throw new IllegalArgumentException("Chef needs a valid station and ticket!");
}
            this.expediter=expediter;
            this.ticketId=ticketId;
        }
    public void run(){
        if(expediter.claimTicket(ticketId)){
            System.out.println("Chef claimed Table" +"["+ticketId+"]"+"cooking now..");
        }
        else{
            System.out.println("Table  "+ticketId+" is already being handled!");
        }
    }
}

class TicketAnalyzer{
    public List<CustomerTicket> filterHighValueOrders(List<CustomerTicket> tickets,double minimumBill){
        
        if(tickets==null){
            return Collections.emptyList();
        }
        return tickets.stream()
                      .filter(ticket->ticket.getItems().stream().mapToDouble(MenuItem::getPrice).sum() > minimumBill)
                      .collect(Collectors.toList());
    }



    public Map<String,Long> countItemsByDietaryCategory(CustomerTicket ticket){
        if(ticket==null){
            return Collections.emptyMap();
        }
        return ticket.getItems().stream()
        .collect(Collectors.groupingBy(MenuItem::getDietaryCategory,Collectors.counting()));
    }

}


class LedgerWriteException extends Exception{
    public LedgerWriteException(String message,Throwable cause){
        super(message,cause);
    }
}


class LedgerManager{
    public void exportDailyLedger(List<CustomerTicket> tickets,String filePath) throws LedgerWriteException{
        if(tickets==null|| filePath==null||filePath.isBlank()){
            throw new LedgerWriteException("Tickets Cant be Empty or File Path Cant be Empty", null);
        }

        try(BufferedWriter writer=new BufferedWriter(new FileWriter(filePath))){
            for(CustomerTicket ticket:tickets){
                double total=ticket.getItems().stream().mapToDouble(MenuItem::getPrice).sum();
                writer.write(String.format("Ticket ID: %s, Table: %s, Total: %.2f%n",ticket.getTicketId(),ticket.getTableNumber(),total));
            }
        } catch (Exception e) {
            throw new LedgerWriteException("Failed to write ledger: " + e.getMessage(), e);
        }
    }
}


public class RestaurantKitchen {
    public static void main(String[] main){
            MenuItem item1=new MenuItem("Biryani","2343",249.99,"Non-Vegetarian");
            MenuItem item2=new MenuItem("Paneer Butter Masala","2344",199.99,"Vegetarian");
            MenuItem item3=new MenuItem("Veg Fried Rice","2345",149.99,"Vegetarian");
            
            CustomerTicket ticket1=new CustomerTicket("1","Table 5",Arrays.asList(item1,item2));
            CustomerTicket ticket2=new CustomerTicket("2","Table 3",Arrays.asList(item3));
            KitchenExpediter expediter = new KitchenExpediter();
            expediter.addTicket(ticket1);
            expediter.addTicket(ticket2);

            System.out.println("--- OPENING THE KITCHEN ---");
    
            for (int i = 1; i < 5; i++) {
                ChefTask chef = new ChefTask(expediter, String.valueOf(i)); // 5 chefs all want Ticket 1
                Thread chefThread = new Thread(chef);
                chefThread.start();
    }
    }
}
