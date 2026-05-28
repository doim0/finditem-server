package kr.hs.dgsw.finditemserver.item.repository;

import kr.hs.dgsw.finditemserver.item.entity.ItemStatus;
import kr.hs.dgsw.finditemserver.item.entity.LostItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LostItemRepository extends JpaRepository<LostItem, Long> {

    List<LostItem> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select l from LostItem l join fetch l.user where l.imageHash is not null")
    List<LostItem> findAllWithImageHash();

    @Query("""
            select l from LostItem l
            join fetch l.user
            where (:keyword is null or lower(l.title) like lower(concat('%', :keyword, '%')) or lower(l.description) like lower(concat('%', :keyword, '%')))
              and (:location is null or lower(l.lostLocation) like lower(concat('%', :location, '%')))
              and (:status is null or l.status = :status)
            order by l.createdAt desc
            """)
    List<LostItem> search(
            @Param("keyword") String keyword,
            @Param("location") String location,
            @Param("status") ItemStatus status
    );
}
