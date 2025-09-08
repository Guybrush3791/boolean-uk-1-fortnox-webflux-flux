package org.booleanuk.demo.model.jpa;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name= "cargo_ships")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CargoShip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(name = "location")
    private String location;
    @Column(name = "nation")
    private String nation;
}
