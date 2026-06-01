package com.booking.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@Getter
@ResponseStatus(HttpStatus.CONFLICT)
public class BookingConflictException extends RuntimeException {

    private final List<String> conflicts;

    public BookingConflictException(String message, List<String> conflicts) {
        super(message);
        this.conflicts = conflicts;
    }

    public BookingConflictException(String message) {
        this(message, List.of());
    }
}
