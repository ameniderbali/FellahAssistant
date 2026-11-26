package tn.iset.fellah;

public class Parcel {
    public long id;
    public long userId;
    public String name;
    public int crop;   // index dans Tunisia.CROPS
    public int city;   // index dans Tunisia.CITIES
    public double area; // hectares

    public Parcel(long id, long userId, String name, int crop, int city, double area) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.crop = crop;
        this.city = city;
        this.area = area;
    }

    public Parcel(long id, String name, int crop, int city, double area) {
        this(id, 1, name, crop, city, area);
    }
}
