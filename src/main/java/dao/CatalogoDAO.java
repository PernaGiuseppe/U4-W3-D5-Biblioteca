package dao;

import entities.ElementoCatalogo;
import entities.Libri;
import exceptions.ISBNNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class CatalogoDAO {
    private final EntityManager em;

    public CatalogoDAO(EntityManager em) {
        this.em = em;
    }

    public void save(ElementoCatalogo elemento) {
        em.getTransaction().begin();
        em.persist(elemento);
        em.getTransaction().commit();
        System.out.println("Elemento '" + elemento.getTitolo() + "' aggiunto al catalogo.");
    }

    public ElementoCatalogo findByIsbn(String isbn) {
        TypedQuery<ElementoCatalogo> query = em.createQuery("SELECT e FROM ElementoCatalogo e WHERE e.codiceISBN = :isbn", ElementoCatalogo.class);
        query.setParameter("isbn", isbn);
        return query.getResultStream().findFirst().orElseThrow(() -> new ISBNNotFoundException(isbn));
    }

    public void deleteByIsbn(String isbn) {
        ElementoCatalogo daCancellare = findByIsbn(isbn);
        em.getTransaction().begin();
        em.remove(daCancellare);
        em.getTransaction().commit();
        System.out.println("Elemento con ISBN " + isbn + " eliminato correttamente.");
    }

    public List<ElementoCatalogo> findByAnnoPubblicazione(int anno) {
        TypedQuery<ElementoCatalogo> query = em.createQuery("SELECT e FROM ElementoCatalogo e WHERE e.annoPubblicazione = :anno", ElementoCatalogo.class);
        query.setParameter("anno", anno);
        return query.getResultList();
    }

    public List<Libri> findByAutore(String autore) {
        TypedQuery<Libri> query = em.createQuery("SELECT l FROM Libri l WHERE l.autore = :autore", Libri.class);
        query.setParameter("autore", autore);
        return query.getResultList();
    }

    public List<ElementoCatalogo> findByTitolo(String titolo) {
        TypedQuery<ElementoCatalogo> query = em.createQuery("SELECT e FROM ElementoCatalogo e WHERE LOWER(e.titolo) LIKE LOWER(:titolo)", ElementoCatalogo.class);
        query.setParameter("titolo", "%" + titolo + "%");
        return query.getResultList();
    }
}