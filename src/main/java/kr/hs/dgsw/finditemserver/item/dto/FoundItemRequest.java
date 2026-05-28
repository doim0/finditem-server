package kr.hs.dgsw.finditemserver.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;

import java.time.LocalDate;

public record FoundItemRequest(
        @Size(max = 100, message = "제목은 100자 이하이어야 합니다.")
        @NotBlank(message = "제목은 필수입니다.")
        String title,

        @Size(max = 1000, message = "내용은 1000자 이하이어야 합니다.")
        @NotBlank(message = "내용은 필수입니다.")
        String description,

        @Size(max = 500, message = "이미지 URL은 500자 이하이어야 합니다.")
        String imageUrl,

        @Size(min = 16, max = 16, message = "이미지 해시는 16자리이어야 합니다.")
        String imageHash,

        @Size(max = 150, message = "위치는 150자 이하이어야 합니다.")
        @NotBlank(message = "습득 위치는 필수입니다.")
        String foundLocation,

        @Size(max = 150, message = "보관 위치는 150자 이하이어야 합니다.")
        @NotBlank(message = "보관 위치는 필수입니다.")
        String storageLocation,

        @NotNull(message = "습득 날짜는 필수입니다.")
        LocalDate foundAt,

        ItemStatus status
) {
    public ItemStatus statusOrDefault() {
        return status == null ? ItemStatus.OPEN : status;
    }
}
