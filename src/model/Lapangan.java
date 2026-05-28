package model;

/**
 * Class Lapangan - merepresentasikan data lapangan futsal.
 * 
 * PILAR PBO:
 * - INHERITANCE: extends BaseEntity
 * - ENKAPSULASI: field private dengan getter/setter
 * - POLYMORPHISM: override getInfo(), getDisplayName(), toString()
 */
public class Lapangan extends BaseEntity {

    // ENKAPSULASI - field private
    private String namaLapangan;
    private String jenis;
    private double hargaPerJam;
    private String status;

    // Constructor Overloading
    public Lapangan() {
        super();
    }

    public Lapangan(String namaLapangan, String jenis, double hargaPerJam, String status) {
        super();
        this.namaLapangan = namaLapangan;
        this.jenis = jenis;
        this.hargaPerJam = hargaPerJam;
        this.status = status;
    }

    public Lapangan(int id, String namaLapangan, String jenis, double hargaPerJam, String status) {
        super(id);
        this.namaLapangan = namaLapangan;
        this.jenis = jenis;
        this.hargaPerJam = hargaPerJam;
        this.status = status;
    }

    // Getter & Setter (ENKAPSULASI)
    public String getNamaLapangan() { return namaLapangan; }
    public void setNamaLapangan(String namaLapangan) { this.namaLapangan = namaLapangan; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public double getHargaPerJam() { return hargaPerJam; }
    public void setHargaPerJam(double hargaPerJam) { this.hargaPerJam = hargaPerJam; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // POLYMORPHISM - override method dari BaseEntity
    @Override
    public String getInfo() {
        return "Lapangan: " + namaLapangan + " | Jenis: " + jenis
             + " | Harga: Rp " + String.format("%,.0f", hargaPerJam)
             + "/jam | Status: " + status;
    }

    @Override
    public String getDisplayName() {
        return namaLapangan + " (" + jenis + ")";
    }

    @Override
    public String toString() {
        return namaLapangan;
    }
}
