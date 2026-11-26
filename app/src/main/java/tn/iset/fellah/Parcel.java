package tn.iset.fellah;

public class Parcel {
    public long id;
    public String name;
    public int crop;   // index dans Tunisia.CROPS
    public int city;   // index dans Tunisia.CITIES
    public double area; // hectares

    public Parcel(long id, String name, int crop, int city, double area) {
        this.id = id;
        this.name = name;
        this.crop = crop;
        this.city = city;
        this.area = area;
    }
}
