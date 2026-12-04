package com.flightreservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "passenger")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"passportNumber", "dateOfBirth"})
public class Passenger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @NotBlank
    @Column(nullable = false)
    private String firstName;

    @Setter
    @NotBlank
    @Column(nullable = false)
    private String lastName;

    @Setter
    @NotBlank
    @Size(min = 6, max = 10)
    @Pattern(regexp = "^[a-zA-Z0-9]+$")
    @Column(nullable = false, length = 10)
    private String passportNumber;

    @Setter
    @NotNull
    @Past
    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Builder
    private Passenger(String firstName,String lastName,String passportNumber,LocalDate dateOfBirth){
        this.firstName =firstName;
        this.lastName = lastName;
        this.passportNumber = passportNumber;
        this.dateOfBirth = dateOfBirth;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Passenger other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
