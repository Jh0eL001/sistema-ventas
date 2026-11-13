/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyecto.modelos;


public class Cliente {
    private int id;
    private String nombre, ci, telefono, direccion, email;

    public Cliente() {}
    public Cliente(int id, String nombre, String ci, String telefono, String direccion, String email) {
        this.id = id; this.nombre = nombre; this.ci = ci; 
        this.telefono = telefono; this.direccion = direccion; this.email = email;
    }
    // Genera todos los Getters y Setters aquí (Clic derecho -> Insert Code -> Getters and Setters)
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; } public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCi() { return ci; } public void setCi(String ci) { this.ci = ci; }
    public String getTelefono() { return telefono; } public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; } public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
}