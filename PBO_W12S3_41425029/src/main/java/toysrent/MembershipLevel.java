/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *

 * Level keanggotaan (Bronze/Silver/Gold): nama, minimum poin, dan deskripsi. */
public class MembershipLevel {
    private final String name;
    private int minPoints;           // dapat diperbarui manajemen sesuai kebutuhan
    private String description;

    public MembershipLevel(String name, int minPoints, String description) {
        this.name = name;
        this.minPoints = minPoints;
        this.description = description;
    }
    public String getName() { return name; }
    public int getMinPoints() { return minPoints; }
    public void setMinPoints(int minPoints) { this.minPoints = minPoints; }
    public String getDescription() { return description; }
    @Override public String toString() { return name; }
}