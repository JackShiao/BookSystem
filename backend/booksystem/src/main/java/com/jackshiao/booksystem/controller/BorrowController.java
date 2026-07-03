package com.jackshiao.booksystem.controller;

import com.jackshiao.booksystem.common.ApiResponse;
import com.jackshiao.booksystem.dto.BorrowRequest;
import com.jackshiao.booksystem.dto.BorrowingRecordDto;
import com.jackshiao.booksystem.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> borrowBook(
            @Valid @RequestBody BorrowRequest request,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        borrowService.borrowBook(userId, request.getIsbn());
        return ResponseEntity.ok(ApiResponse.success("借閱成功", null));
    }

    @PostMapping("/return/{recordId}")
    public ResponseEntity<ApiResponse<Void>> returnBook(
            @PathVariable Long recordId,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        borrowService.returnBook(userId, recordId);
        return ResponseEntity.ok(ApiResponse.success("還書成功", null));
    }

    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<BorrowingRecordDto>>> getMyBorrowings(
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(borrowService.getUserBorrowings(userId)));
    }
}
