package dao;

import entities.ElementoCatalogo;
import entities.Prestito;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;

public class PrestitoDAO {
    private final EntityManager em;

    public PrestitoDAO(EntityManager em) {
        this.em = em;
    }

    public void save(Prestito prestito) {
        em.getTransaction().begin();
        em.persist(prestito);
        em.getTransaction().commit();
        System.out.println("Prestito registrato per l'utente " + prestito.getUtente().getNome() + " " + prestito.getUtente().getCognome());
    }

    public List<ElementoCatalogo> findPrestitiByNumeroTessera(String numeroTessera) {
        TypedQuery<ElementoCatalogo> query = em.createQuery(
                "SELECT p.elementoPrestato FROM Prestito p WHERE p.utente.numeroTessera = :numeroTessera AND p.dataRestituzioneEffettiva IS NULL",
                ElementoCatalogo.class
        );
        query.setParameter("numeroTessera", numeroTessera);
        return query.getResultList();
    }

    public List<Prestito> findPrestitiScadutiNonRestituiti() {
        TypedQuery<Prestito> query = em.createQuery(
                "SELECT p FROM Prestito p WHERE p.dataRestituzioneEffettiva IS NULL AND p.dataRestituzionePrevista < :oggi",
                Prestito.class
        );
        query.setParameter("oggi", LocalDate.now());
        return query.getResultList();
    }
}