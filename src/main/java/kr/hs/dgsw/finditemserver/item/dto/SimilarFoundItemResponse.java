package kr.hs.dgsw.finditemserver.item.dto;

public record SimilarFoundItemResponse(
        FoundItemResponse item,
        int distance
) {
}
