package com.jackshiao.booksystem.dto;

import lombok.Data;

@Data
public class BookDto {
    private String isbn;
    private String name;
    private String author;
    private String introduction;
    private int availableCount;
    private int totalCount;
}
