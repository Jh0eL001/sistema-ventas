package proyecto.modelos;

public class Categoria {

    private int id;
    private String nombre;
    private int stockMinimoAlerta;

    public Categoria() {
    }

    public Categoria(int id, String nombre, int stockMinimoAlerta) {
        this.id = id;
        this.nombre = nombre;
        this.stockMinimoAlerta = stockMinimoAlerta;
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

    public int getStockMinimoAlerta() {
        return stockMinimoAlerta;
    }

    public void setStockMinimoAlerta(int stockMinimoAlerta) {
        this.stockMinimoAlerta = stockMinimoAlerta;
    }
}
