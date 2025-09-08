package org.booleanuk.demo;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/cargoship")
public class CargoShipController {

    private CargoShipService service;

    public CargoShipController(CargoShipService service) {
        this.service = service;
    }

    @GetMapping
    public Mono<List<CargoShip>> getAllShip() {

        return service.findAll();
    }

    @PostMapping
    public Mono<CargoShip> createShip(@RequestBody CargoShipDTO body) {

        return service.save(body);
    }

    @GetMapping("/{id}")
    public Mono<CargoShip> getShip(@PathVariable int id) {

        return service.findById(id);
    }

    @PutMapping("/{id}")
    public Mono<CargoShip> updateShip(@PathVariable int id, @RequestBody CargoShipDTO body) {

        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public Mono<CargoShip> deleteShip(@PathVariable int id) {

        return service.delete(id);
    }

    @GetMapping(value = "{id}/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CargoShipDTO> subscribe(@PathVariable int id) {

        return service.subscribe(id);
    }

}
