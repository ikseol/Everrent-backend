package com.everrent.items;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class ItemRequestDTO {

    // Entity에서 빠진 칼럼 :
    // id, owner_id, created_at, updated_at 자동 기록
    // availability_status ( 첫 등록시 반드시 AVAILABLE )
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