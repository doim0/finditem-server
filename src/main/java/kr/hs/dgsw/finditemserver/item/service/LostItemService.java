package kr.hs.dgsw.finditemserver.item.service;

import kr.hs.dgsw.finditemserver.common.BusinessException;
import kr.hs.dgsw.finditemserver.item.dto.LostItemRequest;
import kr.hs.dgsw.finditemserver.item.dto.LostItemResponse;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import kr.hs.dgsw.finditemserver.item.entity.LostItem;
import kr.hs.dgsw.finditemserver.item.repository.LostItemRepository;
import kr.hs.dgsw.finditemserver.user.entity.User;
import kr.hs.dgsw.finditemserver.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LostItemService {

    private final LostItemRepository lostItemRepository;
    private final UserRepository userRepository;

    public LostItemService(LostItemRepository lostItemRepository, UserRepository userRepository) {
        this.lostItemRepository = lostItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public LostItemResponse create(Long userId, LostItemRequest request) {
        User user = getUser(userId);
        LostItem savedItem = lostItemRepository.save(new LostItem(
                user,
                request.title(),
                request.description(),
                request.imageUrl(),
                request.lostLocation(),
                request.lostAt()
        ));
        return LostItemResponse.from(savedItem);
    }

    @Transactional(readOnly = true)
    public List<LostItemResponse> search(String keyword, String location, ItemStatus status) {
        return lostItemRepository.search(blankToNull(keyword), blankToNull(location), status).stream()
                .map(LostItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public LostItemResponse getById(Long id) {
        return LostItemResponse.from(getLostItem(id));
    }

    @Transactional(readOnly = true)
    public List<LostItemResponse> getMyItems(Long userId) {
        return lostItemRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(LostItemResponse::from)
                .toList();
    }

    @Transactional
    public LostItemResponse update(Long userId, Long id, LostItemRequest request) {
        LostItem item = getLostItem(id);
        validateOwner(userId, item);
        item.update(
                request.title(),
                request.description(),
                request.imageUrl(),
                request.lostLocation(),
                request.lostAt(),
                request.statusOrDefault()
        );
        return LostItemResponse.from(item);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        LostItem item = getLostItem(id);
        validateOwner(userId, item);
        lostItemRepository.delete(item);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."));
    }

    private LostItem getLostItem(Long id) {
        return lostItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "분실물 게시글을 찾을 수 없습니다."));
    }

    private void validateOwner(Long userId, LostItem item) {
        if (!item.getUser().getId().equals(userId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "본인이 작성한 게시글만 수정 또는 삭제할 수 있습니다.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
