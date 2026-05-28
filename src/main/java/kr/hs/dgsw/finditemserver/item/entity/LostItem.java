package kr.hs.dgsw.finditemserver.item.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import kr.hs.dgsw.finditemserver.user.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class LostItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(length = 16)
    private String imageHash;

    @Column(nullable = false, length = 150)
    private String lostLocation;

    @Column(nullable = false)
    private LocalDate lostAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected LostItem() {
    }

    public LostItem(User user, String title, String description, String imageUrl, String lostLocation, LocalDate lostAt) {
        this(user, title, description, imageUrl, null, lostLocation, lostAt);
    }

    public LostItem(User user, String title, String description, String imageUrl, String imageHash, String lostLocation, LocalDate lostAt) {
        this.user = user;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.imageHash = imageHash;
        this.lostLocation = lostLocation;
        this.lostAt = lostAt;
        this.status = ItemStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String title, String description, String imageUrl, String lostLocation, LocalDate lostAt, ItemStatus status) {
        update(title, description, imageUrl, imageHash, lostLocation, lostAt, status);
    }

    public void update(String title, String description, String imageUrl, String imageHash, String lostLocation, LocalDate lostAt, ItemStatus status) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.imageHash = imageHash;
        this.lostLocation = lostLocation;
        this.lostAt = lostAt;
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getImageHash() {
        return imageHash;
    }

    public String getLostLocation() {
        return lostLocation;
    }

    public LocalDate getLostAt() {
        return lostAt;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
