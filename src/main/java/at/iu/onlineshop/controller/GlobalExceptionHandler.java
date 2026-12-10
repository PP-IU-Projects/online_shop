package at.iu.onlineshop.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.NoSuchElementException;
import at.iu.onlineshop.exception.LagerbestandException;


@RestControllerAdvice
public class GlobalExceptionHandler {

    // Fehler bei ungültigen Zugangsdaten behandeln
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(
            IllegalArgumentException exception) {

        return ResponseEntity
        		.status(HttpStatus.BAD_REQUEST)
                .body(exception.getMessage());
    }
    
 // Nicht gefundene Ressourcen behandeln
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(
            NoSuchElementException exception) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(exception.getMessage());
    }
 // Fehler bei unzureichendem Lagerbestand behandeln
    @ExceptionHandler(LagerbestandException.class)
    public ResponseEntity<String> handleLagerbestand(
            LagerbestandException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
}