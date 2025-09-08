package org.booleanuk.demo.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CargoShipUpdateDto {
    private String location;
    private String nation;
}
