package com.everrent.items.item;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ItemEditRequestDTO {


    // Item의 정보 수정시 사용하는 DTO
    // Entity에서 빠진 칼럼 :
    // id, owner_id, created_at, updated_at 자동 기록

    // 추가된 항목
    // availability_status : 대여 가능 여부 수정 가능
    // 기본값이 설정되어있던 필드의 기본값 제거

    private Long categoryId;
    private String title;
    private String description;
    private String componentsDescription;
    private String conditionDescription;
    private Short conditionCheckLevel;
    private String locationText;
    private BigDecimal dailyPrice;
    private BigDecimal depositAmount;
    private Integer minRentalDays;
    private Integer maxRentalDays;
    private LocalDate availableFrom;
    private LocalDate availableUntil;
    private String visibilityStatus;
    private String availabilityStatus;

}
