package entityjpa;

import jakarta.persistence.*;
import model.EstadoPedido;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class PedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private int idPedido;

    // Muchos pedidos pertenecen a un usuario @ManyToOne.
    // @JoinColumn indica la FK de esta tabla, que está en usuario
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private UsuarioEntity usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    // STRING: guarda el nombre del enum ("PENDIENTE", "PAGADO"...)
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 50)
    private EstadoPedido estado;

    // Un pedido tiene muchas líneas (tabla pedido_producto).
    // mappedBy = "pedido": el 'dueño' de la relación es el atributo "pedido" de PedidoProductoEntity,
    // es decir, ahí es donde está la FK. Esta lista no crea ninguna columna en la tabla pedido, guarda en lineas el nombre del producto, cantidad y precio
    // cascade ALL + orphanRemoval: al guardar/borrar el pedido se guardan/borran también sus líneas.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoProductoEntity> lineas = new ArrayList<>();

    protected PedidoEntity() { // constructor vacío obligatorio para JPA
    }

    public PedidoEntity(UsuarioEntity usuario, LocalDateTime fecha) {
        this.usuario = usuario;
        this.fecha = fecha;
        this.estado = EstadoPedido.PENDIENTE;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public UsuarioEntity getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioEntity usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public List<PedidoProductoEntity> getLineas() {
        return lineas;
    }

    // Ojo: no metemos las líneas ni el total en el toString. Son LAZY y, si el EntityManager
    // ya está cerrado, acceder a ellas lanza LazyInitializationException.
    @Override
    public String toString() {
        return "Pedido [ID=" + idPedido + ", ID Usuario=" + usuario.getIdUsuario() +
                ", Fecha=" + fecha + ", Estado=" + estado + "]";
    }
}
