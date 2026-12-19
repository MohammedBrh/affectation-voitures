package ma.mohammed.affectation.domain;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/** Personne transportée : employé de la société ou personne externe (visiteur, client...). */
@Entity
@Table(name = "person")
public class Person {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 30) private String phone;

    /** Service (employé) ou organisme (externe). */
    @Size(max = 100) private String department;

    @Size(max = 40) private String employeeNumber;

    /** true = ne fait pas partie de la société. */
    @Column(nullable = false)
    private boolean external;

    @Size(max = 500) @Column(length = 500)
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmployeeNumber() { return employeeNumber; }
    public void setEmployeeNumber(String employeeNumber) { this.employeeNumber = employeeNumber; }
    public boolean isExternal() { return external; }
    public void setExternal(boolean external) { this.external = external; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
