package paket;

public class Reguler extends Pengiriman {
   @Override
   public double hitungBiaya(double berat){
       return berat * 5000;
   }
   
   @Override
   public String getNamaLayanan(){
       return "REGULER";
   }
}
