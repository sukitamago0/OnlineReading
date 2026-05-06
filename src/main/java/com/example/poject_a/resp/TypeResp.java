package com.example.poject_a.resp;

import lombok.Getter;
import lombok.Setter;

// DTO：返回类型数据
@Getter
@Setter
public class TypeResp {
    private Long id; // 类型 ID
    private String typeName; // 类型名称
}