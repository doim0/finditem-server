package kr.hs.dgsw.finditemserver.item.service;

import kr.hs.dgsw.finditemserver.common.BusinessException;
import kr.hs.dgsw.finditemserver.item.dto.FoundItemRequest;
import kr.hs.dgsw.finditemserver.item.dto.FoundItemResponse;
import kr.hs.dgsw.finditemserver.item.dto.SimilarLostItemResponse;
import kr.hs.dgsw.finditemserver.item.entity.FoundItem;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import kr.hs.dgsw.finditemserver.item.repository.FoundItemRepository;
import kr.hs.dgsw.finditemserver.item.repository.LostItemRepository;
import kr.hs.dgsw.finditemserver.user.entity.User;
import kr.hs.dgsw.finditemserver.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class FoundItemService {

    private final FoundItemRepository foundItemRepository;
    private final LostItemRepository lostItemRepository;
    private final UserRepository userRepository;
    private final ImageHashService imageHashService;
    private final ImageStorageService imageStorageService;

    public FoundItemService(
            FoundItemRepository foundItemRepository,
            LostItemRepository lostItemRepository,
            UserRepository userRepository,
            ImageHashService imageHashService,
            ImageStorageService imageStorageService
    ) {
        this.foundItemRepository = foundItemRepository;
        this.lostItemRepository = lostItemRepository;
        this.userRepository = userRepository;
        this.imageHashService = imageHashService;
        this.imageStorageService = imageStorageService;
    }

    @Transactional
    public FoundItemResponse create(Long userId, FoundItemRequest request) {
        User user = getUser(userId);
        FoundItem savedItem = foundItemRepository.save(new FoundItem(
                user,
                request.title(),
                request.description(),
                request.imageUrl(),
                request.imageHash(),
                request.foundLocation(),
                request.storageLocation(),
                request.foundAt()
        ));
        return FoundItemResponse.from(savedItem);
    }

    @Transactional
    public FoundItemResponse createWithImage(Long userId, FoundItemRequest request, MultipartFile image) {
        String imageHash = imageHashService.hash(image);
        String imageUrl = imageStorageService.store(image);
        User user = getUser(userId);
        FoundItem savedItem = foundItemRepository.save(new FoundItem(
                user,
                request.title(),
                request.description(),
                imageUrl,
                imageHash,
                request.foundLocation(),
                request.storageLocation(),
                request.foundAt()
        ));
        return FoundItemResponse.from(savedItem);
    }

    @Transactional(readOnly = true)
    public List<FoundItemResponse> search(String keyword, String location, ItemStatus status) {
        return foundItemRepository.search(blankToNull(keyword), blankToNull(location), status).stream()
                .map(FoundItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public FoundItemResponse getById(Long id) {
        return FoundItemResponse.from(getFoundItem(id));
    }

    @Transactional(readOnly = true)
    public List<FoundItemResponse> getMyItems(Long userId) {
        return foundItemRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(FoundItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SimilarLostItemResponse> searchSimilarLostItems(MultipartFile image, int maxDistance) {
        String queryHash = imageHashService.hash(image);
        return lostItemRepository.findAllWithImageHash().stream()
                .map(item -> new SimilarLostItemResponse(
                        kr.hs.dgsw.finditemserver.item.dto.LostItemResponse.from(item),
                        imageHashService.distance(queryHash, item.getImageHash())
                ))
                .filter(result -> result.distance() <= maxDistance)
                .sorted(java.util.Comparator.comparingInt(SimilarLostItemResponse::distance))
                .limit(10)
                .toList();
    }

    @Transactional
    public FoundItemResponse update(Long userId, Long id, FoundItemRequest request) {
        FoundItem item = getFoundItem(id);
        validateOwner(userId, item);
        item.update(
                request.title(),
                request.description(),
                request.imageUrl(),
                request.imageHash(),
                request.foundLocation(),
                request.storageLocation(),
                request.foundAt(),
                request.statusOrDefault()
        );
        return FoundItemResponse.from(item);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        FoundItem item = getFoundItem(id);
        validateOwner(userId, item);
        foundItemRepository.delete(item);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));
    }

    private FoundItem getFoundItem(Long id) {
        return foundItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "습득물 게시글을 찾을 수 없습니다."));
    }

    private void validateOwner(Long userId, FoundItem item) {
        if (!item.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "본인이 작성한 게시글만 수정 또는 삭제할 수 있습니다.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
