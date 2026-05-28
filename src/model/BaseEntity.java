package model;

/**
 * Kelas abstrak BaseEntity - mendemonstrasikan ABSTRAKSI.
 * Menjadi parent class untuk semua model entity dalam sistem.
 * 
 * PILAR PBO:
 * - ABSTRAKSI: Kelas ini abstract, tidak bisa di-instantiate langsung.
 * - ENKAPSULASI: Field 'id' dilindungi dengan access modifier.
 */
public abstract class BaseEntity {

    // ENKAPSULASI - field protected, hanya bisa diakses oleh subclass
    protected int id;

    // Constructor
    public BaseEntity() {}

    public BaseEntity(int id) {
        this.id = id;
    }

    // Getter dan Setter (ENKAPSULASI)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /**
     * Method abstrak getInfo() - ABSTRAKSI & POLYMORPHISM.
     * Setiap subclass HARUS mengimplementasikan method ini
     * dengan cara yang berbeda-beda (polymorphism).
     */
    public abstract String getInfo();

    /**
     * Method abstrak getDisplayName() - ABSTRAKSI.
     */
    public abstract String getDisplayName();

    /**
     * Method toString() yang bisa di-override (POLYMORPHISM).
     */
    @Override
    public String toString() {
        return "BaseEntity{id=" + id + "}";
    }
}
