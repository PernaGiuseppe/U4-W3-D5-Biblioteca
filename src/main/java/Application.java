import dao.CatalogoDAO;
import dao.PrestitoDAO;
import dao.UtenteDAO;
import entities.ElementoCatalogo;
import entities.Libri;
import entities.Prestito;
import entities.Riviste;
import enums.Periodicita;
import exceptions.ISBNNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.Persistence;

import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Application {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("catalogobiblioteca");

    public static void main(String[] args) {
        EntityManager em = emf.createEntityManager();
        CatalogoDAO catalogoDAO = new CatalogoDAO(em);
        UtenteDAO utenteDAO = new UtenteDAO(em);
        PrestitoDAO prestitoDAO = new PrestitoDAO(em);

        Scanner scanner = new Scanner(System.in);
        int scelta = -1;

        while (scelta != 0) {
            try {
                System.out.println("\n---MENU BIBLIOTECA---");
                System.out.println("1. Aggiungi un elemento al catalogo");
                System.out.println("2. Rimuovi un elemento dato un codice ISBN");
                System.out.println("3. Ricerca per ISBN");
                System.out.println("4. Ricerca per anno di pubblicazione");
                System.out.println("5. Ricerca per autore");
                System.out.println("6. Ricerca per titolo (o parte di esso)");
                System.out.println("7. Registra un prestito");
                System.out.println("8. Ricerca elementi in prestito per numero di tessera");
                System.out.println("9. Ricerca prestiti scaduti e non restituiti");
                System.out.println("0. Esci");
                System.out.print("Inserisci la tua scelta: ");

                scelta = scanner.nextInt();
                scanner.nextLine();

                switch (scelta) {
                    case 1:
                        System.out.println("Che tipo di elemento vuoi aggiungere?(Seleziona 1 o 2)");
                        System.out.println("1. Libro");
                        System.out.println("2. Rivista");
                        System.out.print("Scelta: ");
                        int tipoElemento = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Inserisci Codice ISBN: ");
                        String isbn = scanner.nextLine();
                        System.out.print("Inserisci Titolo: ");
                        String titolo = scanner.nextLine();
                        System.out.print("Inserisci Anno di Pubblicazione: ");
                        int anno = scanner.nextInt();
                        System.out.print("Inserisci Numero Pagine: ");
                        int pagine = scanner.nextInt();
                        scanner.nextLine();

                        if (tipoElemento == 1) {
                            System.out.print("Inserisci Autore: ");
                            String autore = scanner.nextLine();
                            System.out.print("Inserisci Genere: ");
                            String genere = scanner.nextLine();
                            Libri nuovoLibro = new Libri(isbn, titolo, anno, pagine, autore, genere);
                            catalogoDAO.save(nuovoLibro);
                        } else if (tipoElemento == 2) {
                            System.out.print("Inserisci Periodicità (SETTIMANALE, MENSILE, SEMESTRALE): ");
                            String periodicitaStr = scanner.nextLine().toUpperCase();
                            try {
                                Periodicita periodicita = Periodicita.valueOf(periodicitaStr);
                                Riviste nuovaRivista = new Riviste(isbn, titolo, anno, pagine, periodicita);
                                catalogoDAO.save(nuovaRivista);
                            } catch (IllegalArgumentException e) {
                                System.err.println("Errore: Periodicità non valida. Usare SETTIMANALE, MENSILE o SEMESTRALE.");
                            }
                        } else {
                            System.out.println("Scelta non valida.");
                        }
                        break;
                    case 2:
                        System.out.print("Inserisci l'ISBN dell'elemento da rimuovere: ");
                        String isbnToRemove = scanner.nextLine();
                        try {
                            catalogoDAO.deleteByIsbn(isbnToRemove);
                        } catch (ISBNNotFoundException e) {
                            System.err.println("Errore" + e.getMessage());
                        }
                        break;
                    case 3:
                        System.out.print("Inserisci l'ISBN da cercare: ");
                        String isbnToFind = scanner.nextLine();
                        try {
                            ElementoCatalogo elementoTrovato = catalogoDAO.findByIsbn(isbnToFind);
                            System.out.println("Elemento trovato: " + elementoTrovato);
                        } catch (ISBNNotFoundException e) {
                            System.err.println("Errore " + e.getMessage());
                        }
                        break;
                    case 4:
                        System.out.print("Inserisci l'anno di pubblicazione da cercare: ");
                        int annoRicerca = scanner.nextInt();
                        scanner.nextLine();
                        List<ElementoCatalogo> elementiPerAnno = catalogoDAO.findByAnnoPubblicazione(annoRicerca);
                        System.out.println("Risultati ricerca per anno '" + annoRicerca + "':");
                        if (elementiPerAnno.isEmpty()) System.out.println("(Nessun risultato)");
                        elementiPerAnno.forEach(System.out::println);
                        break;
                    case 5:
                        System.out.print("Inserisci l'autore da cercare: ");
                        String autoreRicerca = scanner.nextLine();
                        List<Libri> libriPerAutore = catalogoDAO.findByAutore(autoreRicerca);
                        System.out.println("Risultati ricerca per autore '" + autoreRicerca + "':");
                        if (libriPerAutore.isEmpty()) System.out.println("(Nessun risultato)");
                        libriPerAutore.forEach(System.out::println);
                        break;
                    case 6:
                        System.out.print("Inserisci il titolo (o parte di esso) da cercare: ");
                        String titoloRicerca = scanner.nextLine();
                        List<ElementoCatalogo> elementiPerTitolo = catalogoDAO.findByTitolo(titoloRicerca);
                        System.out.println("Risultati ricerca per titolo '" + titoloRicerca + "':");
                        if (elementiPerTitolo.isEmpty()) System.out.println("(Nessun risultato)");
                        elementiPerTitolo.forEach(System.out::println);
                        break;
                    case 7:
                        System.out.print("Inserisci numero di tessera utente: ");
                        String tesseraPrestito = scanner.nextLine();
                        System.out.print("Inserisci Codice ISBN dell'elemento: ");
                        String isbnPrestito = scanner.nextLine();

                        try {
                            entities.Utente utente = utenteDAO.findByNumeroTessera(tesseraPrestito);
                            ElementoCatalogo elemento = catalogoDAO.findByIsbn(isbnPrestito);

                            Prestito nuovoPrestito = new Prestito(utente, elemento, LocalDate.now());
                            prestitoDAO.save(nuovoPrestito);

                        } catch (NoResultException e) {
                            System.err.println("Errore: Utente con numero tessera " + tesseraPrestito + " non trovato.");
                        } catch (ISBNNotFoundException e) {
                            System.err.println("Errore: " + e.getMessage());
                        } catch (Exception e) {
                            System.err.println("Si è verificato un errore durante la registrazione del prestito: " + e.getMessage());
                        }
                        break;
                    case 8:
                        System.out.print("Inserisci il numero di tessera utente: ");
                        String numeroTessera = scanner.nextLine();
                        List<ElementoCatalogo> prestitiUtente = prestitoDAO.findPrestitiByNumeroTessera(numeroTessera);
                        System.out.println("Elementi attualmente in prestito all'utente " + numeroTessera + ":");
                        if (prestitiUtente.isEmpty())
                            System.out.println("(Nessun elemento in prestito o tessera non valida)");
                        prestitiUtente.forEach(System.out::println);
                        break;
                    case 9:
                        List<Prestito> prestitiScaduti = prestitoDAO.findPrestitiScadutiNonRestituiti();
                        System.out.println("Prestiti scaduti e non ancora restituiti:");
                        if (prestitiScaduti.isEmpty()) System.out.println("(Nessun prestito scaduto)");
                        prestitiScaduti.forEach(System.out::println);
                        break;

                    case 0:
                        System.out.println("Scanner chiuso!");
                        break;
                    default:
                        System.out.println("Scelta non valida. Riprova.");
                }
            } catch (InputMismatchException e) {
                System.err.println("Errore: Inserisci un dato nel formato corretto (es. un numero).");
                scanner.nextLine();
                scelta = -1;
            } catch (Exception e) {
                System.err.println("Si è verificato un errore generico: " + e.getMessage());
            }
        }

        scanner.close();
        em.close();
        emf.close();
    }
}