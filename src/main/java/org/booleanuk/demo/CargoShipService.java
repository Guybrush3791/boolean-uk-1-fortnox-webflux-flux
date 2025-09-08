package org.booleanuk.demo;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.List;

@Service
public class CargoShipService {

    private final CargoShipRepository repository;

    public CargoShipService(CargoShipRepository repository) {
        this.repository = repository;
    }

    public Mono<List<CargoShip>> findAll() {

        return Mono.fromCallable(repository::findAll)
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<CargoShip> findById(int id) {

        return Mono.fromCallable(() -> repository.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(Mono::justOrEmpty)
                .switchIfEmpty(Mono.error(
                        new GlobalExceptionHandler.CargoShipNotFoundException(id)
                ));
    }

    public Mono<CargoShip> save(CargoShip ship) {
        return Mono.just(ship)
                .flatMap(s -> {
                    if (s.getNation().equalsIgnoreCase("unknown")) {
                        return Mono.error(new GlobalExceptionHandler.UnknownNationException(s.getName()));
                    }

                    return Mono.fromCallable(() -> repository.save(s))
                            .subscribeOn(Schedulers.boundedElastic());
                });
    }

    public Mono<CargoShip> save(CargoShipDTO dto) {

        return save(CargoShip.builder()
                .name(dto.getName())
                .location(dto.getLocation())
                .nation(dto.getNation())
                .build());
    }

    public Mono<CargoShip> update(int id, CargoShipDTO dto) {

        return findById(id)
                .map(ship ->
                        CargoShip.builder()
                                .id(ship.getId())
                                .name(dto.getName())
                                .location(dto.getLocation())
                                .nation(dto.getNation())
                                .build()
                ).flatMap(this::save);
    }

    public Mono<CargoShip> delete(int id) {

        return findById(id)
                .flatMap(ship -> Mono.fromCallable(() -> {
                    repository.delete(ship);
                    return ship;
                }));
    }


//    public Flux<CargoShipDTO> subscribe(int id) {
//
//        return Flux.interval(Duration.ofSeconds(1))
//                .flatMap(tick -> findById(id)
//                        .flatMap(ship -> {
//                            if (ship.getLocation().isEmpty() || ship.getLocation().isBlank()) {
//                                return Mono.error(new GlobalExceptionHandler.CargoShipNotFoundException(id));
//                            }
//                            return Mono.just(new CargoShipDTO(
//                                    ship.getId(), ship.getName(), ship.getLocation(), ship.getNation()));
//
//                        }).onErrorResume(e -> {
//                            CargoShipDTO dto = new CargoShipDTO();
//                            dto.setStatusMessage("Error: Location data unavailable.");
//                            return Mono.just(dto);
//
//                        })
//                )
//                .distinctUntilChanged(ship -> ship.getLocation() + ":" + ship.getNation())
//                .subscribeOn(Schedulers.boundedElastic());
//    }

    // Testing of using two flux streams for sending error constantly

    public Flux<CargoShipDTO> subscribe(int id) {
        Flux<CargoShip> mainPoll = Flux.interval(Duration.ofSeconds(1))
                .flatMap(tick -> findById(id))
                .distinctUntilChanged(ship -> ship.getLocation() + ":" + ship.getNation())
                .subscribeOn(Schedulers.boundedElastic());

        return mainPoll.flatMap(ship -> {

            if (ship.getLocation() == null || ship.getLocation().isBlank()) {
                return errorPoll(mainPoll);
            }

            CargoShipDTO dto = new CargoShipDTO();
            dto.setId(ship.getId());
            dto.setName(ship.getName());
            dto.setLocation(ship.getLocation());
            dto.setNation(ship.getNation());

            return Mono.just((dto));
        });
    }

    private Flux<CargoShipDTO> errorPoll(Flux<CargoShip> mainPoll) {
        return mainPoll
                .filter(ship -> ship.getLocation().isEmpty() || ship.getLocation().isBlank())
                .switchIfEmpty(Flux.empty())
                .flatMap(ship ->
                        Flux.interval(Duration.ofSeconds(2))
                                .map(tick -> {
                                    CargoShipDTO dto = new CargoShipDTO();
                                    dto.setStatusMessage("Error: Location data unavailable.");
                                    return dto;
                                })
                                .takeUntilOther(
                                        mainPoll.filter(s -> !s.getLocation().isEmpty() && !s.getLocation().isBlank())
                                )
                );
    }

}
