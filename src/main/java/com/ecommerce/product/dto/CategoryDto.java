package com.ecommerce.product.dto;

import lombok.Builder;
import lombok.Data;

public class CategoryDto {

    @Data
    @Builder
    public static class Request {
        private String name;
        private Long parentId;
    }

    @Data
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private String parentCategoryName;
    }
}
