import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

enum OrderStatus{
    HAZİRLANİYOR, ONAYLANDİ, KARGODA,TESLİM_EDİLDİ, IPLAL_EDİLDİ
}

class User{
    private String id;
    private String isim;
    private String email;
    private String adres;
    
    public User(String isim, String email, String adres){
        this.id=UUID.randomUUID().toString().substring(0,8);
        this.isim=isim;
        this.email=email;
        this.adres=adres;
    }
    
    public String getId(){ return id;}
    public String getIsim(){ return isim;}
    public String getAdres(){ return adres;}
}

class Product{
    private String id;
    private String isim;
    private double price;
    private int stock;
    
    public Product(String id, String isim, double price, int stock){
        this.id=id;
        this.isim=isim;
        this.price=price;
        this.stock=stock;
    }
    
    public boolean hasStock(int quantity){
        return this.stock >=quantity;
    }
    
    public void decreasesStock(int quantity){
        if (!hasStock(quantity)){
            throw new IllegalStateException(isim+" icin yeterli stok yok! Mevcut:"+stock);
        }
        this.stock -=quantity;
    }
    
    public void increaseStock(int quantity){
        this.stock +=quantity;
    }
    
    public String getId(){return id;}
    public String getName(){return isim;}
    public double getPrice(){return price;}
    public void setPrice(double price){this.price=price;}
    public int getStock(){return stock;}
    
    @Override
    public String toString(){
        return isim + " (Fiyat: "+price+ " TL, Stok: "+ stock+ ")";
    }
}

class Payment{
    private String paymentId;
    private double miktar;
    private String metod;
    private boolean isPaid;
    
    public Payment(double amount, String metod){
        this.paymentId=UUID.randomUUID().toString().substring(0,8);
        this.miktar=miktar;
        this.metod=metod;
        this.isPaid=false;
    }
    
    public boolean processPayement(){
        this.isPaid=true;
        System.out.println("Odeme onaylandı: "+ miktar+ " TL ("+ metod+")");
        return this.isPaid;
    }
    
    public boolean isPaid(){return isPaid;}
}

class Order{
    private String orderId;
    private User user;
    private List<OrderItem> orderItems;
    private double totalAmount;
    private OrderStatus status;
    private LocalDateTime orderDate;
    private Payment payment;
    
    Order(User user, Cart cart){
        if (cart==null){
            throw new IllegalStateException("Bos sepet ile siparis olusturulamaz.");
        }
        
        this.orderId="SIP-"+ UUID.randomUUID().toString().substring(0,6).toUpperCase();
        this.user=user;
        this.orderItems=new ArrayList<>();
        
        for(CartItem item : cart.getItems()){
            item.getProduct().decreasesStock(item.getQuantity());
            this.orderItems.add(new OrderItem());
        }
        
        this.totalAmount=cart.calculateTotal();
        this.status=OrderStatus.HAZİRLANİYOR;
        this.orderDate=LocalDateTime.now();
    }
    
    public void odemeYp(String metod){
        this.payment=new Payment(this.totalAmount, metod);
        if (this.payment.processPayement()){
            this.status=OrderStatus.ONAYLANDİ;
        }
    }
    
    public void setStatus(OrderStatus status){
        this.status=status;
    }
    
    public OrderStatus getStatus(){return status;}
    
    public void siparisOzenti(){
        System.out.println("Siparis Ozeti ("+ orderId+")");
        System.out.println("Musteri:"+ user.getIsim()+" Adres:"+ user.getAdres());
        for (OrderItem item : orderItems){
            System.out.println(" - " + item);
        }
        System.out.println("Toplam Tutar: " + totalAmount+ " TL");
        System.out.println("Siparis Durumu: "+ status);
    }

    void odemeYap(String kredi_Karti) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    void siparisOzeti() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}


public class ticaret {
    public static void main(String[] args) {
        List<Product> urunler=new ArrayList<>();
        Product p1=new Product("P1", "Laptop", 25000.0,5);
        Product p2= new Product("P2", "Kablosuz Mouse", 500.0,10);
        urunler.add(p1);
        urunler.add(p2);
        
        System.out.println("URUN LISTESI");
        for (Product p : urunler){
            System.out.println(p);
        }
        
        User user=new User("Feride Yalcin", "feride@gmail.com", "Fatih/Istanbul");
        Cart cart=new Cart(user.getId());
        cart.addItem(p1,1);
        cart.addItem(p2,2);
        
        Coupon kupon=new Coupon("INDIRIM10", 10.0, LocalDate.now().plusDays(5));
        cart.applyCoupon(kupon);
        
        Order order=new Order(user,cart);
        cart.clear();
        order.odemeYap("Kredi Karti");
        
        p1.setPrice(30000.0);
        
        order.siparisOzeti();
        order.setStatus(OrderStatus.KARGODA);
        System.out.println("Guncel Durum: "+ order.getStatus());
    }
    
}
