package org.booleanuk.demo.repo;

import org.booleanuk.demo.model.jpa.CargoShip;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargoShipRepository extends JpaRepository<CargoShip, Long> {
}
