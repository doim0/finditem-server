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
public class FoundItem {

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
    private String foundLocation;

    @Column(nullable = false, length = 150)
    private String storageLocation;

    @Column(nullable = false)
    private LocalDate foundAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected FoundItem() {
    }

    public FoundItem(User user, String title, String description, String imageUrl, String foundLocation, String storageLocation, LocalDate foundAt) {
        this(user, title, description, imageUrl, null, foundLocation, storageLocation, foundAt);
    }

    public FoundItem(User user, String title, String description, String imageUrl, String imageHash, String foundLocation, String storageLocation, LocalDate foundAt) {
        this.user = user;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.imageHash = imageHash;
        this.foundLocation = foundLocation;
        this.storageLocation = storageLocation;
        this.foundAt = foundAt;
        this.status = ItemStatus.OPEN;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String title, String description, String imageUrl, String foundLocation, String storageLocation, LocalDate foundAt, ItemStatus status) {
        update(title, description, imageUrl, imageHash, foundLocation, storageLocation, foundAt, status);
    }

    public void update(String title, String description, String imageUrl, String imageHash, String foundLocation, String storageLocation, LocalDate foundAt, ItemStatus status) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.imageHash = imageHash;
        this.foundLocation = foundLocation;
        this.storageLocation = storageLocation;
        this.foundAt = foundAt;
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

    public String getFoundLocation() {
        return foundLocation;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public LocalDate getFoundAt() {
        return foundAt;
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
