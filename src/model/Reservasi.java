package model;

/**
 * Class Reservasi - merepresentasikan data reservasi lapangan.
 * 
 * PILAR PBO:
 * - INHERITANCE: extends BaseEntity
 * - ENKAPSULASI: field private dengan getter/setter
 * - POLYMORPHISM: override getInfo(), getDisplayName(), toString()
 */
public class Reservasi extends BaseEntity {

    // ENKAPSULASI - field private
    private int idPelanggan;
    private int idLapangan;
    private String tanggal;
    private String jamSlots;       // Slot waktu dipisah koma, misal "06:00-07:00,07:00-08:00"
    private double totalHarga;
    private String status;

    // Field tambahan untuk display (join dari tabel lain)
    private String namaPelanggan;
    private String namaLapangan;

    // Constructor Overloading
    public Reservasi() {
        super();
    }

    public Reservasi(int idPelanggan, int idLapangan, String tanggal,
                     String jamSlots, double totalHarga, String status) {
        super();
        this.idPelanggan = idPelanggan;
        this.idLapangan = idLapangan;
        this.tanggal = tanggal;
        this.jamSlots = jamSlots;
        this.totalHarga = totalHarga;
        this.status = status;
    }

    public Reservasi(int id, int idPelanggan, int idLapangan, String tanggal,
                     String jamSlots, double totalHarga, String status) {
        super(id);
        this.idPelanggan = idPelanggan;
        this.idLapangan = idLapangan;
        this.tanggal = tanggal;
        this.jamSlots = jamSlots;
        this.totalHarga = totalHarga;
        this.status = status;
    }

    // Getter & Setter (ENKAPSULASI)
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }

    public int getIdLapangan() { return idLapangan; }
    public void setIdLapangan(int idLapangan) { this.idLapangan = idLapangan; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getJamSlots() { return jamSlots; }
    public void setJamSlots(String jamSlots) { this.jamSlots = jamSlots; }

    /**
     * Menghitung durasi (jumlah jam) dari slot yang dipilih.
     * Dihitung otomatis dari jumlah slot dalam jamSlots.
     */
    public int getDurasiJam() {
        if (jamSlots == null || jamSlots.trim().isEmpty()) return 0;
        return jamSlots.split(",").length;
    }

    public double getTotalHarga() { return totalHarga; }
    public void setTotalHarga(double totalHarga) { this.totalHarga = totalHarga; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNamaLapangan() { return namaLapangan; }
    public void setNamaLapangan(String namaLapangan) { this.namaLapangan = namaLapangan; }

    // POLYMORPHISM - override method dari BaseEntity
    @Override
    public String getInfo() {
        return "Reservasi #" + id + " | " + namaPelanggan + " - " + namaLapangan
             + " | " + tanggal + " " + jamSlots + " (" + getDurasiJam() + " jam)"
             + " | Total: Rp " + String.format("%,.0f", totalHarga)
             + " | Status: " + status;
    }

    @Override
    public String getDisplayName() {
        return "Reservasi #" + id + " - " + namaPelanggan;
    }

    @Override
    public String toString() {
        return "Reservasi #" + id + " (" + namaPelanggan + " - " + namaLapangan + ")";
    }
}
