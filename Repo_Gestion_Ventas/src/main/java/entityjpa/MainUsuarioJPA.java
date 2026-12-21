package entityjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.PersistenceException;

import java.util.List;

public class MainUsuarioJPA {

    public static void main(String[] args) {
        // La factoría lee persistence.xml y conecta con la BD
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("gestionVentasPU");
             EntityManager em = emf.createEntityManager()) {

            // 1. INSERTAR: las escrituras van siempre dentro de una transacción
            // El email es UNIQUE en la BD, así que le añadimos la hora para poder relanzar el main
            UsuarioEntity nuevo = new UsuarioEntity("Usuario Prueba",
                    "prueba" + System.currentTimeMillis() + "@mail.com",
                    "600000000", "Calle Falsa 123", "1234");

            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.persist(nuevo);   // INSERT; al hacer commit MySQL genera el id y JPA lo pone en el objeto
                tx.commit();
                System.out.println("Insertado: " + nuevo);
            } catch (PersistenceException e) {
                if (tx.isActive()) tx.rollback(); // si algo falla, deshacemos
                System.err.println("Error al insertar: " + e.getMessage());
                return;
            }

            // 2. BUSCAR POR ID: find(clase, clave primaria) -> null si no existe
            UsuarioEntity encontrado = em.find(UsuarioEntity.class, nuevo.getIdUsuario());
            System.out.println("Buscado por id " + nuevo.getIdUsuario() + ": " + encontrado);

            // 3. LISTAR TODOS con JPQL: se consulta la CLASE (UsuarioEntity), no la tabla (usuario)
            List<UsuarioEntity> usuarios = em
                    .createQuery("SELECT u FROM UsuarioEntity u ORDER BY u.idUsuario", UsuarioEntity.class)
                    .getResultList();
            System.out.println("Usuarios en la BD (" + usuarios.size() + "):");
            for (UsuarioEntity u : usuarios) {
                System.out.println("  " + u);
            }

        } catch (PersistenceException e) {
            // Por ejemplo: BD apagada, credenciales mal o la entidad no encaja con la tabla (validate)
            System.err.println("Error de JPA: " + e.getMessage());
        }
    }
}
