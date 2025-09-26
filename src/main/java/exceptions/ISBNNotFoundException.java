package exceptions;

public class ISBNNotFoundException extends RuntimeException {
    public ISBNNotFoundException(String isbn) {
        super("Elemento con codice ISBN " + isbn + " non trovato nel catalogo!");
    }
}
