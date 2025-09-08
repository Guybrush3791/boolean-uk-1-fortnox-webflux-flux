package org.booleanuk.demo.model.service;

import java.time.Duration;
import java.util.List;

import org.booleanuk.demo.error.MyBadRequestException;
import org.booleanuk.demo.model.dto.CargoShipDto;
import org.booleanuk.demo.model.dto.CargoShipReturnDto;
import org.booleanuk.demo.model.dto.CargoShipUpdateDto;
import org.booleanuk.demo.model.jpa.CargoShip;
import org.booleanuk.demo.model.repo.CargoShipRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class CargoShipService {
    private final CargoShipRepo cargoShipRepo;

    private static final Logger log = LoggerFactory.getLogger(CargoShipService.class);

    public CargoShipService(CargoShipRepo cargoShipRepo) {
        this.cargoShipRepo = cargoShipRepo;
    }

    public Mono<List<CargoShip>> findAll() {
        return Mono.fromCallable(cargoShipRepo::findAll)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CargoShip> findById(int id) {
        return Mono.fromCallable(() -> cargoShipRepo.findById(id).orElse(null))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Mono::justOrEmpty)
                .switchIfEmpty(Mono.error(new MyBadRequestException("Cargo ship not found with id: " + id)));
    }

    public Mono<CargoShip> save(CargoShipDto dto) {
        return save(CargoShip.builder()
                .name(dto.getName())
                .location(dto.getLocation())
                .nation(dto.getLocation())
                .build()
        );

    }

    public Mono<CargoShip> save(CargoShip cargoShip) {
        return Mono.fromCallable(() -> cargoShipRepo.save(cargoShip))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CargoShip> update(int id, CargoShipDto dto) {
        return findById(id)
                .map(cargoShip -> cargoShip.builder()
                        .id(cargoShip.getId())
                        .name(dto.getName())
                        .location(dto.getLocation())
                        .nation(dto.getNation())
                        .build()
                ).flatMap(this::save);
    }

    public Mono<CargoShip> updateLocationNation(int id, CargoShipUpdateDto dto) {
        return findById(id)
                .map(cargoShip -> cargoShip.builder()
                        .id(cargoShip.getId())
                        .name(cargoShip.getName())
                        .location(dto.getLocation())
                        .nation(dto.getNation())
                        .build()
                ).flatMap(this::save);
    }

    public Mono<CargoShip> deleteById(int id) {
        return findById(id)
                .flatMap(cargoShip -> Mono.fromRunnable(() -> cargoShipRepo.deleteById(cargoShip.getId()))
                        .subscribeOn(Schedulers.boundedElastic())
                        .thenReturn(cargoShip)
                );
    }

    public Flux<CargoShipReturnDto> subscribe(int id) {
        return Flux.interval(Duration.ofSeconds(1))
                .flatMap(tick -> findById(id)
                        .flatMapMany(cargoShip -> {
                            if ("unknown".equalsIgnoreCase(cargoShip.getLocation())) {
                                CargoShipReturnDto dto = new CargoShipReturnDto(cargoShip);
                                dto.setMessage("Cargo ship location is unknown, please update");
                                return Flux.just(dto);
                            }

                            if ("unknown".equalsIgnoreCase(cargoShip.getNation())) {
                                log.warn("Cargo ship id={} has unknown nation, event ignored", id);
                                return Flux.empty();
                            }

                            return Flux.just(new CargoShipReturnDto(cargoShip));
                        })
                )
                .subscribeOn(Schedulers.boundedElastic())
                .distinct(cargoShip -> List.of(cargoShip.getLocation(), cargoShip.getNation()))
                .takeUntil(cargoShip ->
                        "arrived".equalsIgnoreCase(cargoShip.getLocation())
                );
    }


}
