package paket;

public class Express extends Pengiriman {

    @Override
    public double hitungBiaya(double berat) {
        return berat * 8000;
    }

    @Override
    public String getNamaLayanan() {
        return "EXPRESS";
    }
}
