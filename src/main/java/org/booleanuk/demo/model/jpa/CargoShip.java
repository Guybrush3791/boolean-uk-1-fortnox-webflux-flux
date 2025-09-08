package org.booleanuk.demo.model.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.booleanuk.demo.model.dto.CargoShipDto;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CargoShip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String location;
    private String nation;

    public CargoShip(String name, String location, String nation) {
        setName(name);
        setLocation(location);
        setNation(nation);
    }

    public CargoShip(CargoShipDto cargoShipDto) {
        setName(cargoShipDto.getName());
        setLocation(cargoShipDto.getLocation());
        setNation(cargoShipDto.getNation());
    }

}
