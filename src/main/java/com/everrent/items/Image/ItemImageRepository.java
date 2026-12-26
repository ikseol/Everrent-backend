package com.everrent.items.Image;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemImageRepository extends JpaRepository<ItemImage, Long>{

    // itemId가 동일한 사진들을 찾고, 찾은 사진들을 sortOrder 순서에 맞게 리스트 형식으로 반환
    List<ItemImage> findByItemIdOrderBySortOrderAsc(Long itemId);

    void deleteAllByItemId(Long itemId);

    void deleteByItemIdAndSortOrder(Long itemId, Integer sortOrder);
}
