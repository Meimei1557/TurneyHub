package tourneyhub.model;

import java.time.LocalDate;

/** Pengumuman dari panitia (Admin) yang dibaca semua peserta. */
public class Announcement {
    private int id;
    private String title;
    private String content;
    private LocalDate createdAt;
    private String author;

    public Announcement() { }

    public Announcement(int id, String title, String content, LocalDate createdAt, String author) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.author = author;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
