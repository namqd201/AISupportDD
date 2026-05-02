package com.tmdt.aisupportdd.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class ChatRequest {
    private String message;
    // null = tạo session mới, có giá trị = tiếp tục session cũ
    private Long sessionId;
    private Long userId;
}
