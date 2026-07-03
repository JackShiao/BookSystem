package com.jackshiao.booksystem.service.impl;

import com.jackshiao.booksystem.dao.BookDao;
import com.jackshiao.booksystem.dto.BookDto;
import com.jackshiao.booksystem.service.BookService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookDao bookDao;

    public BookServiceImpl(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    @Override
    public List<BookDto> getAllBooks() {
        return bookDao.getBooksWithAvailability();
    }

    @Override
    public BookDto getBookByIsbn(String isbn) {
        return bookDao.getBookByIsbn(isbn);
    }
}
