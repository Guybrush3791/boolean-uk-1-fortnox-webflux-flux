package org.booleanuk.demo.controller;

import org.booleanuk.demo.model.dto.CargoShipDto;
import org.booleanuk.demo.model.dto.CargoShipReturnDto;
import org.booleanuk.demo.model.dto.CargoShipUpdateDto;
import org.booleanuk.demo.model.jpa.CargoShip;
import org.booleanuk.demo.model.service.CargoShipService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/cargo")
public class CargoShipController {
    private final CargoShipService cargoShipService;

    public CargoShipController(CargoShipService cargoShipService) {
        this.cargoShipService = cargoShipService;
    }

    @GetMapping
    public Mono<List<CargoShip>> findAll() {
        return cargoShipService.findAll();
    }

    @GetMapping("/{id}")
    public Mono<CargoShip> findById(@PathVariable int id) {
        return cargoShipService.findById(id);
    }

    @PostMapping
    public Mono<CargoShip> create(@RequestBody CargoShipDto dto) {
        return cargoShipService.save(dto);
    }

    @PutMapping("/{id}")
    public Mono<CargoShip> updateById(@PathVariable int id, @RequestBody CargoShipDto dto) {
        return cargoShipService.update(id, dto);
    }

    @PutMapping("/{id}/updateLocationNation")
    public Mono<CargoShip> updateLocationNation(@PathVariable int id, @RequestBody CargoShipUpdateDto dto) {
        return cargoShipService.updateLocationNation(id, dto);
    }

    @DeleteMapping("/{id}")
    public Mono<CargoShip> deleteById(@PathVariable int id) {
        return cargoShipService.deleteById(id);
    }

    @GetMapping(value = "{id}/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CargoShipReturnDto> subscribe(@PathVariable int id) {
        return cargoShipService.subscribe(id);
    }
}
