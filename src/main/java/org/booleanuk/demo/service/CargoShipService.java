package org.booleanuk.demo.service;

import org.booleanuk.demo.error.CustomException;
import org.booleanuk.demo.model.dto.CargoShipDto;
import org.booleanuk.demo.model.jpa.CargoShip;
import org.booleanuk.demo.error.CustomException;
import org.booleanuk.demo.repo.CargoShipRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;

@Service
public class CargoShipService {
    private final CargoShipRepository cargoShipRepository;

    public CargoShipService(CargoShipRepository cargoShipRepository) {
        this.cargoShipRepository = cargoShipRepository;
    }

    public Mono<List<CargoShip>> getAllCargoShips() {

        return Mono.fromCallable(cargoShipRepository::findAll)
                .subscribeOn(Schedulers.boundedElastic());
    }
    public Mono<CargoShip> getById(long id) {

        return Mono.fromCallable(() -> cargoShipRepository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Mono::justOrEmpty)
                .switchIfEmpty(Mono.error(new CustomException.CargoNotFoundException("Cargo not found")));
    }
    public Mono<CargoShip> getByIdCustom(long id) {
        return Flux.interval(Duration.ofSeconds(1))
                .flatMap(tick -> Mono.fromCallable(() -> cargoShipRepository.findById(id))
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(c -> {
                            if (c.isPresent()) {
                                CargoShip cargo = c.get();

                                if (cargo.getLocation() == null) {
                                    return Mono.empty();
                                }

                                if (cargo.getNation().equalsIgnoreCase("unknown")) {
                                    throw new CustomException.UnknownNationException("Hello");
                                }

                                return Mono.just(cargo);
                            } else {
                                return Mono.error(new CustomException.CargoNotFoundException("Cargo not found"));
                            }
                        })
                )
                .next();
    }

    public Mono<CargoShip> save(CargoShip cargoShip) {

        return Mono.fromCallable(() -> cargoShipRepository.save(cargoShip))
                .subscribeOn(Schedulers.boundedElastic());
    }
    public Mono<CargoShip> createCargo(CargoShipDto dto) {
        CargoShip cargo = CargoShip.builder()
                .location(dto.getLocation())
                .nation(dto.getNation())
                .build();
        return save(cargo);

    }
    public Mono<CargoShip> updateCargoShip(long id, CargoShipDto dto) {
        return getById(id)
                .map(cargoShip ->
                    CargoShip.builder()
                            .id(cargoShip.getId())
                            .location(dto.getLocation())
                            .nation((dto.getNation()))
                            .build()
                )
                .flatMap(this::save);
    }
    public Mono<CargoShip> deleteCargoShip(long id) {
        return getById(id)
                .flatMap(cargoShip -> Mono.fromCallable(() -> {
                    cargoShipRepository.delete(cargoShip);
                    return cargoShip;
                }));


    }
    public Flux<CargoShip> subscribe(long id) {
        return Flux.interval(Duration.ofSeconds(1))
                .flatMap(tick->getById(id)
                        .onErrorMap(ex -> new Throwable("hej")))
                .subscribeOn(Schedulers.boundedElastic())
                .distinct(cargoShip -> List.of(cargoShip.getLocation(), cargoShip.getNation()))
                .take(Duration.ofMinutes(1));
    }




}
