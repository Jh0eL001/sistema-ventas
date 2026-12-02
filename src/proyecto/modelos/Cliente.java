package proyecto.modelos;

public class Cliente {

    private int id;
    private String nombre;
    private String ci;
    private String telefono;
    private String direccion;
    private String email;
    private String clasificacion;

    public Cliente() {
        this.clasificacion = "ocasional";
    }

    public Cliente(int id, String nombre, String ci, String telefono, String direccion, String email) {
        this.id = id;
        this.nombre = nombre;
        this.ci = ci;
        this.telefono = telefono;
        this.direccion = direccion;
        this.email = email;
        this.clasificacion = "ocasional";
    }

    public Cliente(int id, String nombre, String ci, String telefono, String direccion, String email, String clasificacion) {
        this.id = id;
        this.nombre = nombre;
        this.ci = ci;
        this.telefono = telefono;
        this.direccion = direccion;
        this.email = email;
        this.clasificacion = clasificacion;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCi() {
        return ci;
    }

    public void setCi(String ci) {
        this.ci = ci;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }
}