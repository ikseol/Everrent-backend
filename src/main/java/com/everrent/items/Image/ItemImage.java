package com.everrent.items.Image;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "item_images")
public class ItemImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long itemId;

    @Column
    private String imageUrl;

    @Column
    private Integer sortOrder;

    // 요청으로 받은 itemId, 백엔드 서버에 저장된 파일 경로, 정렬 순서를 합쳐서 ItemImage 객체를 만들기 위한 생성자
    public ItemImage(Long itemId, String fileUrl, int sortOrder) {
        this.itemId = itemId;
        this.imageUrl = fileUrl;
        this.sortOrder = sortOrder;
    }

    // 정렬 순서를 바꾸는 메소드
    public void changeSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
