package com.re.ex4.entity.request;

import lombok.*;

@Getter @Setter @Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductRequestDto {
    private String name;
    private Double price;
}
