package com.jackshiao.booksystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BorrowingRecordDto {
    private Long recordId;
    private Long inventoryId;
    private String isbn;
    private String bookName;
    private String author;
    private LocalDateTime borrowingTime;
    private LocalDateTime returnTime;
}
