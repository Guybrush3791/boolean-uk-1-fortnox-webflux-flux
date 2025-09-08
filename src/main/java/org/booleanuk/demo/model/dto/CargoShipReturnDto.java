package org.booleanuk.demo.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.booleanuk.demo.model.jpa.CargoShip;

@Data
@AllArgsConstructor
public class CargoShipReturnDto {

    private int id;
    private String name;
    private String location;
    private String nation;
    private String message = null;

    public CargoShipReturnDto(CargoShip cargoShip) {
        setId(cargoShip.getId());
        setName(cargoShip.getName());
        setLocation(cargoShip.getLocation());
        setNation(cargoShip.getNation());
    }
}
