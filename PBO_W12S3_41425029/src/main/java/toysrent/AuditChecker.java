/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * [AUDIT-3] Alat bantu uji: mencatat PASS/FAIL untuk tiap pemeriksaan terhadap kode AI. */
public class AuditChecker {
    private int pass = 0, fail = 0;

    /** Cek kondisi yang HARUS benar. */
    public void check(String description, boolean condition) {
        if (condition) pass++; else fail++;
        System.out.println((condition ? "  [PASS] " : "  [FAIL] ") + description);
    }

    /** Cek bahwa aksi ini HARUS melempar exception (artinya aturan bisnis ditegakkan). */
    public void expectError(String description, Runnable action) {
        try {
            action.run();
            check(description + " (seharusnya ditolak)", false);   // tidak error = gagal
        } catch (RuntimeException e) {
            check(description + " -> ditolak: " + e.getMessage(), true);
        }
    }

    public void summary() {
        System.out.println("\n  Ringkasan audit: " + pass + " lulus, " + fail + " gagal dari " + (pass + fail) + " pemeriksaan");
    }
}
