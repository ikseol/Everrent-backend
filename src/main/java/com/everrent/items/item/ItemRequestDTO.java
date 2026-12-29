package com.everrent.items.item;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ItemRequestDTO {

    // Item 첫 생성 시 사용하는 DTO
    // Entity에서 빠진 칼럼 :
    // id, ownerId, createdAt, updatedAt 자동 기록
    // availabilityStatus ( 첫 등록시 반드시 AVAILABLE )
    // version ( 첫 등록시 반드시 0 )

    private Long categoryId;
    private String title;
    private String description;
    private String componentsDescription;
    private String conditionDescription;
    private Short conditionCheckLevel;
    private String locationText;
    private BigDecimal dailyPrice;
    private BigDecimal depositAmount;
    private Integer minRentalDays = 1;
    private Integer maxRentalDays = 30;
    private LocalDate availableFrom;
    private LocalDate availableUntil;
    private String visibilityStatus = "PUBLIC";
}