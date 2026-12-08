/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/**
 *
 * @author Gaudium
 *
 * Item = jenis mainan/aksesoris. Tepat satu kategori. Keunikan nama dicek di ToysRentSystem. */
public class Item implements Describable {
    private final String name;
    private final String material;
    private final int minAge;
    private final int maxAge;
    private final String description;
    private final Category category;                        // satu item, tepat satu kategori
    private final List<Goods> goods = new ArrayList<>();    // barang-barang dari item ini

    public Item(String name, String material, int minAge, int maxAge,
                String description, Category category) {
        if (minAge > maxAge) throw new IllegalArgumentException("Usia terkecil > usia terbesar");
        this.name = name;
        this.material = material;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.description = description;
        this.category = category;
    }
    synchronized void registerGoods(Goods g) { goods.add(g); }           // dipanggil konstruktor Goods
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public List<Goods> getGoods() { return Collections.unmodifiableList(goods); }

    @Override
    public String describe() {
        return "Item " + name + " [" + material + ", usia " + minAge + "-" + maxAge
                + " th, kategori " + category.fullPath() + ", " + goods.size() + " barang]";
    }
}
