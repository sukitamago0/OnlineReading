package com.example.poject_a.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TypeHeatRankDto {
    private Long typeId;
    private String typeName;
    private BigDecimal heatScore;
    private Integer rankPosition;
}