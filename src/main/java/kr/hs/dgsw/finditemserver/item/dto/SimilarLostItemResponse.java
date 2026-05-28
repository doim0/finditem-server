package kr.hs.dgsw.finditemserver.item.dto;

public record SimilarLostItemResponse(
        LostItemResponse item,
        int distance
) {
}
