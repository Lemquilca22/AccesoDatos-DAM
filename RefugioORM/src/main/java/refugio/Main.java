package refugio;

import org.hibernate.SessionFactory;
import org.hibernate.jpa.HibernatePersistenceConfiguration;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        //BLOQUE CONFIGURACIÓN:
        SessionFactory sf = new HibernatePersistenceConfiguration("RefugioPU")
                .managedClass(Mascota.class)
                .jdbcUrl("jdbc:mysql://localhost:3309/refugio_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC")
                .jdbcCredentials("root", "root")
                .showSql(true, true, true)//Imprime en consola
                .createEntityManagerFactory();//Construye y devuelve el sessionFactory

        try {

            sf.getSchemaManager().drop(true);
            sf.getSchemaManager().create(true);

            List<Long> ids = new ArrayList<Long>();

            //Metodo que recibe Lamda
            sf.inTransaction(session -> {
                Mascota luna = new Mascota("Luna", "Perro", false);
                Mascota milo = new Mascota("Milo", "Gato", false);
                Mascota rocky = new Mascota("Rocky", "Perro", true);
                //Hasta este punto solo están en memoria.
                session.persist(luna);
                session.persist(milo);
                session.persist(rocky);
                //después del persist pasan a MANAGED es decir, Hibernate
                //los vigila y asigna un id

                ids.add(luna.getId());
                ids.add(milo.getId());
                ids.add(rocky.getId());

                System.out.println("Persistidas 3 mascotas");
            });


            sf.inTransaction(session -> {
                Mascota m = session.find(Mascota.class, ids.get(0));
                System.out.println("Recuperada por id: " + m.getNombre());
                m.setAdoptado(true); // Hibernate genera UPDATE solo
            });
            //Este trozo de codigo lo que hace es pasar nuevamente de HIBERNATE a java
            //O sea managed
            //Esto si se guarda en la DB


            sf.inTransaction(session -> {
                Mascota m = session.find(Mascota.class, ids.get(1));
                session.detach(m);
                m.setAdoptado(true);
                System.out.println("Detach aplicado a: " + m.getNombre()
                        + " (cambio en memoria, no se guardará)");
            });
            //Solo aplica el cambio en la memoria JAVA



            sf.inSession(session -> { //ES como el inTransaccion pero obvio sin la transaccion
                Mascota m = session.find(Mascota.class, ids.get(1));
                System.out.println("Tras detach, adoptado en BD = " + m.isAdoptado());
            });


            // Detached --> Managed
            sf.inTransaction(session -> {
                Mascota detached = new Mascota("Milo", "Gato", true);
                detached.setId(ids.get(1));
                //Cree un objeto con mismo ID
                Mascota merged = session.merge(detached);
                //Hibernate reasocia:
                //Busca en db
                //Copia los cambios y los cambia a managed
                System.out.println("Merge OK: " + merged.getNombre()
                        + ", adoptado=" + merged.isAdoptado());
            });

            // Eliminar una mascota de prueba
            sf.inTransaction(session -> {
                Mascota m = session.find(Mascota.class, ids.get(2));
                session.remove(m);
                System.out.println("Eliminada: " + m.getNombre());
            });

            // Probar rollback automático
            try {
                sf.inTransaction(session -> {
                    session.persist(new Mascota("Rollback", "Conejo", false));
                    throw new RuntimeException("Fallo intencionado para probar rollback");
                    //Al detectar una excepción entonces deshace el Insert...
                });
            } catch (RuntimeException e) {
                System.out.println("Rollback OK: " + e.getMessage());
            }

            // ????? Consulta HQL y consulta SQL nativa
            sf.inSession(session -> {
                List<Mascota> disponibles = session.createSelectionQuery(
                                "from Mascota where adoptado = :estado order by nombre",
                                Mascota.class)
                        .setParameter("estado", Boolean.FALSE)
                        .getResultList();

                for (Mascota mascota : disponibles) {
                    System.out.println("HQL -> " + mascota.getNombre());
                }

                List<Mascota> nativas = session.createNativeQuery(
                                "SELECT * FROM mascotas", Mascota.class)
                        .getResultList();

                System.out.println("Total en BD (SQL nativo): " + nativas.size());
            });

            // Comprobar que el rollback no dejó la mascota "Rollback"
            sf.inSession(session -> {
                Long total = session.createNativeQuery(
                                "SELECT COUNT(*) FROM mascotas", Long.class)
                        .getSingleResult();

                System.out.println("Total final tras rollback: " + total);
            });

        } finally {
            sf.close();
        }
    }
}