package kr.hs.dgsw.finditemserver.item.dto;

import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import kr.hs.dgsw.finditemserver.item.entity.LostItem;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LostItemResponse(
        Long id,
        Long userId,
        String writerNickname,
        String title,
        String description,
        String imageUrl,
        String imageHash,
        String lostLocation,
        LocalDate lostAt,
        ItemStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static LostItemResponse from(LostItem item) {
        return new LostItemResponse(
                item.getId(),
                item.getUser().getId(),
                item.getUser().getNickname(),
                item.getTitle(),
                item.getDescription(),
                item.getImageUrl(),
                item.getImageHash(),
                item.getLostLocation(),
                item.getLostAt(),
                item.getStatus(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
