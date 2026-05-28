package kr.hs.dgsw.finditemserver.item.controller;

import jakarta.validation.Valid;
import kr.hs.dgsw.finditemserver.auth.security.UserPrincipal;
import kr.hs.dgsw.finditemserver.item.dto.LostItemRequest;
import kr.hs.dgsw.finditemserver.item.dto.LostItemResponse;
import kr.hs.dgsw.finditemserver.item.dto.SimilarFoundItemResponse;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import kr.hs.dgsw.finditemserver.item.service.LostItemService;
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
@RequestMapping("/lost-items")
public class LostItemController {

    private final LostItemService lostItemService;

    public LostItemController(LostItemService lostItemService) {
        this.lostItemService = lostItemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LostItemResponse create(@AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody LostItemRequest request) {
        return lostItemService.create(principal.getId(), request);
    }

    @PostMapping(value = "/with-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LostItemResponse createWithImage(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestPart("data") LostItemRequest request,
            @RequestPart("image") MultipartFile image
    ) {
        return lostItemService.createWithImage(principal.getId(), request, image);
    }

    @PostMapping(value = "/image-search", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<SimilarFoundItemResponse> searchSimilarFoundItems(
            @RequestPart("image") MultipartFile image,
            @RequestParam(defaultValue = "16") int maxDistance
    ) {
        return lostItemService.searchSimilarFoundItems(image, maxDistance);
    }

    @GetMapping
    public List<LostItemResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) ItemStatus status
    ) {
        return lostItemService.search(keyword, location, status);
    }

    @GetMapping("/my")
    public List<LostItemResponse> getMyItems(@AuthenticationPrincipal UserPrincipal principal) {
        return lostItemService.getMyItems(principal.getId());
    }

    @GetMapping("/{id}")
    public LostItemResponse getById(@PathVariable Long id) {
        return lostItemService.getById(id);
    }

    @PutMapping("/{id}")
    public LostItemResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody LostItemRequest request
    ) {
        return lostItemService.update(principal.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        lostItemService.delete(principal.getId(), id);
    }
}
