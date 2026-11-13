/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyecto.modelos;

/**
 *
 * @author carly
 */

import java.math.BigDecimal;

public class Pedido {
    private int id;
    private String nombreCliente; // Para mostrar en la tabla fácilmente
    private String fecha;
    private String estado;
    private BigDecimal total;

    public Pedido() {}
    public Pedido(int id, String nombreCliente, String fecha, String estado, BigDecimal total) {
        this.id = id; this.nombreCliente = nombreCliente; this.fecha = fecha; 
        this.estado = estado; this.total = total;
    }
    // Genera todos los Getters y Setters aquí
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public String getNombreCliente() { return nombreCliente; } public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getFecha() { return fecha; } public void setFecha(String fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; } public void setEstado(String estado) { this.estado = estado; }
    public BigDecimal getTotal() { return total; } public void setTotal(BigDecimal total) { this.total = total; }
}