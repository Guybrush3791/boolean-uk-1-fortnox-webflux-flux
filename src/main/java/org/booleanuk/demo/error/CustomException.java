package org.booleanuk.demo.error;

import org.springframework.web.bind.annotation.ResponseStatus;

public class CustomException {

    @ResponseStatus(code = org.springframework.http.HttpStatus.BAD_REQUEST)
    public static class CargoNotFoundException extends RuntimeException {
        public CargoNotFoundException(String message) { super(message); }
    }

    public static class NoLocationException extends RuntimeException {
        public NoLocationException(String message) { super(message); }
    }
    public static class UnknownNationException extends RuntimeException {
        public UnknownNationException(String message) { super(message); }
    }
}
