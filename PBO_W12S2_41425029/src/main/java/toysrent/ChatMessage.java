/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDateTime;
/**
 *
 * @author Gaudium
 *
 * Pesan chat antara anggota dan admin: pengirim, isi, serta tanggal dan waktu. */
public class ChatMessage {
    private final User sender;
    private final User receiver;
    private final String content;
    private final LocalDateTime time;     // dicatat otomatis saat pesan dibuat

    public ChatMessage(User sender, User receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.time = LocalDateTime.now();
    }
    public User getSender() { return sender; }
    public User getReceiver() { return receiver; }
    @Override public String toString() {
        return "[" + time.withNano(0) + "] " + sender.getFullName() + ": " + content;
    }
}
