package com.everrent.items.Image;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Getter
public class ItemImageRequestDTO {

    // 요청 DTO에 안 들어가는 칼럼 :
    // id : 자동 생성,  itemId : PathVariable로 추출

    private String imageUrl;
    private Integer sortOrder;

    public ItemImageRequestDTO(ItemImage image) {
        this.imageUrl = image.getImageUrl();
        this.sortOrder = image.getSortOrder();
    }
}
