package paket;

public class Paket {

    private String kodePaket;
    private String namaPenerima;
    private double berat;
    private String jenisLayanan;

    public Paket(
            String kodePaket,
            String namaPenerima,
            double berat,
            String jenisLayanan) {
        this.kodePaket = kodePaket;
        this.namaPenerima = namaPenerima;
        this.berat = berat;
        this.jenisLayanan = jenisLayanan;
    }

    public String getKodePaket() {
        return kodePaket;
    }

    public String getNamaPenerima() {
        return namaPenerima;
    }

    public double getBerat() {
        return berat;
    }

    public String getJenisLayanan() {
        return jenisLayanan;
    }
}
