package com.crossai.dto;

import lombok.Data;

@Data
public class ListingGenerateRequest {
    private String keywords;
    private String platform;
    private String language;
    private String tone;
}
