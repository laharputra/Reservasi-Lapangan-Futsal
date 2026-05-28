package model;

/**
 * Class Pelanggan - merepresentasikan data pelanggan.
 * 
 * PILAR PBO:
 * - INHERITANCE: extends BaseEntity
 * - ENKAPSULASI: field private dengan getter/setter
 * - POLYMORPHISM: override getInfo(), getDisplayName(), toString()
 */
public class Pelanggan extends BaseEntity {

    // ENKAPSULASI - field private
    private String nama;
    private String noTelp;
    private String alamat;

    // Constructor Overloading
    public Pelanggan() {
        super();
    }

    public Pelanggan(String nama, String noTelp, String alamat) {
        super();
        this.nama = nama;
        this.noTelp = noTelp;
        this.alamat = alamat;
    }

    public Pelanggan(int id, String nama, String noTelp, String alamat) {
        super(id);
        this.nama = nama;
        this.noTelp = noTelp;
        this.alamat = alamat;
    }

    // Getter & Setter (ENKAPSULASI)
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    // POLYMORPHISM - override method dari BaseEntity
    @Override
    public String getInfo() {
        return "Pelanggan: " + nama + " | Telp: " + noTelp + " | Alamat: " + alamat;
    }

    @Override
    public String getDisplayName() {
        return nama;
    }

    @Override
    public String toString() {
        return nama;
    }
}
