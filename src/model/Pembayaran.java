package model;

/**
 * Class Pembayaran - merepresentasikan data pembayaran.
 * 
 * PILAR PBO:
 * - INHERITANCE: extends BaseEntity
 * - ENKAPSULASI: field private dengan getter/setter
 * - POLYMORPHISM: override getInfo(), getDisplayName(), toString()
 */
public class Pembayaran extends BaseEntity {

    // ENKAPSULASI - field private
    private int idReservasi;
    private String metodePembayaran;
    private double jumlahBayar;
    private String tanggalBayar;

    // Field tambahan untuk display
    private String infoReservasi;

    // Constructor Overloading
    public Pembayaran() {
        super();
    }

    public Pembayaran(int idReservasi, String metodePembayaran, double jumlahBayar) {
        super();
        this.idReservasi = idReservasi;
        this.metodePembayaran = metodePembayaran;
        this.jumlahBayar = jumlahBayar;
    }

    public Pembayaran(int id, int idReservasi, String metodePembayaran,
                      double jumlahBayar, String tanggalBayar) {
        super(id);
        this.idReservasi = idReservasi;
        this.metodePembayaran = metodePembayaran;
        this.jumlahBayar = jumlahBayar;
        this.tanggalBayar = tanggalBayar;
    }

    // Getter & Setter (ENKAPSULASI)
    public int getIdReservasi() { return idReservasi; }
    public void setIdReservasi(int idReservasi) { this.idReservasi = idReservasi; }

    public String getMetodePembayaran() { return metodePembayaran; }
    public void setMetodePembayaran(String metodePembayaran) { this.metodePembayaran = metodePembayaran; }

    public double getJumlahBayar() { return jumlahBayar; }
    public void setJumlahBayar(double jumlahBayar) { this.jumlahBayar = jumlahBayar; }

    public String getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(String tanggalBayar) { this.tanggalBayar = tanggalBayar; }

    public String getInfoReservasi() { return infoReservasi; }
    public void setInfoReservasi(String infoReservasi) { this.infoReservasi = infoReservasi; }

    // POLYMORPHISM - override method dari BaseEntity
    @Override
    public String getInfo() {
        return "Pembayaran #" + id + " | Reservasi #" + idReservasi
             + " | Metode: " + metodePembayaran
             + " | Jumlah: Rp " + String.format("%,.0f", jumlahBayar)
             + " | Tanggal: " + tanggalBayar;
    }

    @Override
    public String getDisplayName() {
        return "Pembayaran #" + id;
    }

    @Override
    public String toString() {
        return "Pembayaran #" + id + " (Rp " + String.format("%,.0f", jumlahBayar) + ")";
    }
}
