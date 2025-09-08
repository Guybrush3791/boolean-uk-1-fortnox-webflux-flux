package org.booleanuk.demo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CargoShipDTO {

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private int id;

    private String name;
    private String location;
    private String nation;

    private String statusMessage;

    public CargoShipDTO(int id, String name, String location, String nation) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.nation = nation;
    }

    public CargoShipDTO(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}
