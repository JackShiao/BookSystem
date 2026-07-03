package com.jackshiao.booksystem.service.impl;

import com.jackshiao.booksystem.common.BusinessException;
import com.jackshiao.booksystem.dao.BorrowDao;
import com.jackshiao.booksystem.dto.BorrowingRecordDto;
import com.jackshiao.booksystem.service.BorrowService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BorrowServiceImpl implements BorrowService {

    private final BorrowDao borrowDao;

    public BorrowServiceImpl(BorrowDao borrowDao) {
        this.borrowDao = borrowDao;
    }

    @Override
    public void borrowBook(Long userId, String isbn) {
        if (borrowDao.hasActiveBorrowing(userId, isbn)) {
            throw new BusinessException("您已借閱此書且尚未歸還，無法重複借閱");
        }
        int result = borrowDao.borrowBook(userId, isbn);
        if (result == 0) {
            throw new BusinessException("此書目前無可借閱的庫存");
        }
        if (result != 1) {
            throw new BusinessException("借書失敗，請稍後再試");
        }
    }

    @Override
    public void returnBook(Long userId, Long recordId) {
        int result = borrowDao.returnBook(userId, recordId);
        if (result == 0) {
            throw new BusinessException("找不到對應的借閱紀錄");
        }
        if (result != 1) {
            throw new BusinessException("還書失敗，請稍後再試");
        }
    }

    @Override
    public List<BorrowingRecordDto> getUserBorrowings(Long userId) {
        return borrowDao.getUserBorrowings(userId);
    }
}
