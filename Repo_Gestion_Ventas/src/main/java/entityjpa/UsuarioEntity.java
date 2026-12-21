package entityjpa;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario")
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private int idUsuario;

    @Column (nullable = false, length = 50)
    private String nombre;
    @Column (nullable = false, unique = true,length = 50)
    private String email;

    private String telefono;

    @Column(name = "direccion")
    private String dirección;

    private String password;

    protected UsuarioEntity() {}

    public UsuarioEntity(String nombre, String email, String telefono, String dirección, String password) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.dirección = dirección;
        this.password = password;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDirección() {
        return dirección;
    }

    public void setDirección(String dirección) {
        this.dirección = dirección;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Usuario [ID=" + idUsuario + ", Nombre=" + nombre +
                ", Email=" + email +"]";
    }
}
