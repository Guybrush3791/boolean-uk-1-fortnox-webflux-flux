package org.booleanuk.demo.controller;

import org.booleanuk.demo.model.dto.CargoShipDto;
import org.booleanuk.demo.model.jpa.CargoShip;
import org.booleanuk.demo.service.CargoShipService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/cargoships")
public class CargoShipController {
    private final CargoShipService cargoShipService;

    public CargoShipController(CargoShipService cargoShipService) {
        this.cargoShipService = cargoShipService;
    }

    @GetMapping
    public Mono<List<CargoShip>> getAll() {
        return cargoShipService.getAllCargoShips();
    }
    @GetMapping("{id}")
    public Mono<CargoShip> getSpecificCargoShip(@PathVariable long id) {
        return cargoShipService.getById(id);
    }
    @PostMapping
    public Mono<CargoShip> createCargoShip(@RequestBody CargoShipDto dto) {
        return cargoShipService.createCargo(dto);
    }
    @PutMapping("{id}")
    public Mono<CargoShip> updateCargoShip(@PathVariable long id, @RequestBody CargoShipDto dto) {
        return cargoShipService.updateCargoShip(id, dto);
    }
    @DeleteMapping("{id}")
    public Mono<CargoShip> deleteCargoShip(@PathVariable long id) {
        return cargoShipService.deleteCargoShip(id);
    }
    @GetMapping(value = "{id}/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CargoShip> subscribe(@PathVariable long id) {
        return cargoShipService.subscribe(id);
    }
    @GetMapping(value = "{id}/custom", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Mono<CargoShip> getByIdCustom(@PathVariable long id) {
        return cargoShipService.getByIdCustom(id);
    }
}
