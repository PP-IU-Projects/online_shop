package at.iu.onlineshop.exception;

// Eigene Exception für unzureichenden Lagerbestand
public class LagerbestandException extends RuntimeException {

    public LagerbestandException(String nachricht) {
        super(nachricht);
    }
}