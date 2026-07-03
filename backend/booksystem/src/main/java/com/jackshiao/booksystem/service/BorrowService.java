package com.jackshiao.booksystem.service;

import com.jackshiao.booksystem.dto.BorrowingRecordDto;

import java.util.List;

public interface BorrowService {
    void borrowBook(Long userId, String isbn);

    void returnBook(Long userId, Long recordId);

    List<BorrowingRecordDto> getUserBorrowings(Long userId);
}
