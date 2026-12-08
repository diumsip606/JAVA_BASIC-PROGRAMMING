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

 * Kategori hirarkis. Level dihitung otomatis: root = 1, anak = level induk + 1. */
public class Category {
    private final String name;
    private final int level;
    private final Category parent;                          // null jika kategori teratas
    private final List<Category> children = new ArrayList<>();

    public Category(String name, Category parent) {
        this.name = name;
        this.parent = parent;
        this.level = (parent == null) ? 1 : parent.level + 1;  // level otomatis
        if (parent != null) parent.children.add(this);         // daftarkan ke induk
    }
    public String getName() { return name; }
    public int getLevel() { return level; }
    public List<Category> getChildren() { return Collections.unmodifiableList(children); }

    /** Jalur lengkap, mis. "Motorik Kasar > Rumah-Rumahan > Rumah Kayu". */
    public String fullPath() {
        return (parent == null) ? name : parent.fullPath() + " > " + name;
    }
    @Override public String toString() { return name + " (level " + level + ")"; }
}
