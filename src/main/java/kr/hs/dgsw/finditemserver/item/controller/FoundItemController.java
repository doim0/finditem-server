package kr.hs.dgsw.finditemserver.item.controller;

import jakarta.validation.Valid;
import kr.hs.dgsw.finditemserver.auth.security.UserPrincipal;
import kr.hs.dgsw.finditemserver.item.dto.FoundItemRequest;
import kr.hs.dgsw.finditemserver.item.dto.FoundItemResponse;
import kr.hs.dgsw.finditemserver.item.dto.SimilarLostItemResponse;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import kr.hs.dgsw.finditemserver.item.service.FoundItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/found-items")
public class FoundItemController {

    private final FoundItemService foundItemService;

    public FoundItemController(FoundItemService foundItemService) {
        this.foundItemService = foundItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoundItemResponse create(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody FoundItemRequest request) {
        return foundItemService.create(principal.getId(), request);
    }

    @PostMapping(value = "/with-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FoundItemResponse createWithImage(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestPart("data") FoundItemRequest request,
            @RequestPart("image") MultipartFile image
    ) {
        return foundItemService.createWithImage(principal.getId(), request, image);
    }

    @PostMapping(value = "/image-search", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<SimilarLostItemResponse> searchSimilarLostItems(
            @RequestPart("image") MultipartFile image,
            @RequestParam(defaultValue = "16") int maxDistance
    ) {
        return foundItemService.searchSimilarLostItems(image, maxDistance);
    }

    @GetMapping
    public List<FoundItemResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) ItemStatus status
    ) {
        return foundItemService.search(keyword, location, status);
    }

    @GetMapping("/my")
    public List<FoundItemResponse> getMyItems(@AuthenticationPrincipal UserPrincipal principal) {
        return foundItemService.getMyItems(principal.getId());
    }

    @GetMapping("/{id}")
    public FoundItemResponse getById(@PathVariable Long id) {
        return foundItemService.getById(id);
    }

    @PutMapping("/{id}")
    public FoundItemResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody FoundItemRequest request
    ) {
        return foundItemService.update(principal.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        foundItemService.delete(principal.getId(), id);
    }
}
