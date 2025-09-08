package org.booleanuk.demo.model.repo;

import org.booleanuk.demo.model.jpa.CargoShip;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargoShipRepo extends JpaRepository<CargoShip, Integer> {
}
