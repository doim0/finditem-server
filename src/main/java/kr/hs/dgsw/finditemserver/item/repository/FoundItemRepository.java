package kr.hs.dgsw.finditemserver.item.repository;

import kr.hs.dgsw.finditemserver.item.entity.FoundItem;
import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FoundItemRepository extends JpaRepository<FoundItem, Long> {

    List<FoundItem> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select f from FoundItem f join fetch f.user where f.imageHash is not null")
    List<FoundItem> findAllWithImageHash();

    @Query("""
            select f from FoundItem f
            join fetch f.user
            where (:keyword is null or lower(f.title) like lower(concat('%', :keyword, '%')) or lower(f.description) like lower(concat('%', :keyword, '%')))
              and (:location is null or lower(f.foundLocation) like lower(concat('%', :location, '%')) or lower(f.storageLocation) like lower(concat('%', :location, '%')))
              and (:status is null or f.status = :status)
            order by f.createdAt desc
            """)
    List<FoundItem> search(
            @Param("keyword") String keyword,
            @Param("location") String location,
            @Param("status") ItemStatus status
    );
}
