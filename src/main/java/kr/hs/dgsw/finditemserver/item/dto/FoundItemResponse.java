package kr.hs.dgsw.finditemserver.item.dto;

import kr.hs.dgsw.finditemserver.item.entity.FoundItem;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FoundItemResponse(
        Long id,
        Long userId,
        String writerNickname,
        String title,
        String description,
        String imageUrl,
        String imageHash,
        String foundLocation,
        String storageLocation,
        LocalDate foundAt,
        ItemStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static FoundItemResponse from(FoundItem item) {
        return new FoundItemResponse(
                item.getId(),
                item.getUser().getId(),
                item.getUser().getNickname(),
                item.getTitle(),
                item.getDescription(),
                item.getImageUrl(),
                item.getImageHash(),
                item.getFoundLocation(),
                item.getStorageLocation(),
                item.getFoundAt(),
                item.getStatus(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
