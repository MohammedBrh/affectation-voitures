package ma.mohammed.affectation.domain;

import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** Voiture de la flotte. */
@Entity
@Table(name = "vehicle")
public class Vehicle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String plate;

    @Size(max = 60) private String brand;
    @Size(max = 60) private String model;
    @Size(max = 30) private String color;

    @Min(1) private Integer seats;

    @Column(nullable = false)
    private boolean active = true;

    @Size(max = 500) @Column(length = 500)
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Integer getSeats() { return seats; }
    public void setSeats(Integer seats) { this.seats = seats; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    /** Libellé court, ex. « Dacia Logan · 12345-A-6 ». */
    public String label() {
        StringBuilder sb = new StringBuilder();
        if (brand != null && !brand.trim().isEmpty()) sb.append(brand.trim());
        if (model != null && !model.trim().isEmpty()) sb.append(sb.length() > 0 ? " " : "").append(model.trim());
        if (sb.length() > 0) sb.append(" · ");
        return sb.append(plate).toString();
    }
}
