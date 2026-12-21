package entityjpa;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class ProductoEntity {

    @Id //indicamos cual es la PK, sin esto @Entity no funcionaría
    @GeneratedValue(strategy =  GenerationType.IDENTITY) //@GeneratedValue sirve cuando la BD es quien crea el id al arrancar
    @Column(name = "id_producto")
    private int idProducto;

    @Column(name = "nombre_producto", nullable = false, length = 100)
    private String nombreProducto;

    // En la BD es DECIMAL(10,2): en Java se usa BigDecimal (double puede perder céntimos por redondeo
    // y además la validación de Hibernate lo rechaza por tipo distinto).
    // precision = dígitos totales, scale = decimales. El nombre coincide, así que no hace falta name.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    private boolean disponible;

    protected ProductoEntity() { //JPA necesita un constructor vacío para poder rellenar los datos
    }

    public ProductoEntity(String nombreProducto, BigDecimal precio, boolean disponible) {
        this.nombreProducto = nombreProducto;
        this.precio = precio;
        this.disponible = disponible;
    } //constructor que usamos nosotros para instanciar el objeto

    public int getIdProducto() {
        return idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    @Override
    public String toString() {
        return "Producto [ID=" + idProducto + ", Nombre=" + nombreProducto + ", Precio=" + precio +
                "€, Disponible=" + (disponible ? "Sí" : "No") + "]";
    }
}
