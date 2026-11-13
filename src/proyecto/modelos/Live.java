package proyecto.modelos;

import java.time.LocalDate;
import java.time.LocalTime;

public class Live {
    private int id;
    private String titulo;
    private String anfitrion;
    private LocalDate fechaInicio;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String estado;

    public Live() {
        this.estado = "PROGRAMADO";
    }

    public Live(String titulo, String anfitrion, LocalDate fechaInicio, LocalTime horaInicio, LocalTime horaFin) {
        this.titulo = titulo;
        this.anfitrion = anfitrion;
        this.fechaInicio = fechaInicio;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = "PROGRAMADO";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAnfitrion() { return anfitrion; }
    public void setAnfitrion(String anfitrion) { this.anfitrion = anfitrion; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return titulo + " | " + anfitrion + " | " + fechaInicio + " (" + estado + ")";
}
}