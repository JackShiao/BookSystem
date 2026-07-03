package com.jackshiao.booksystem.service;

import com.jackshiao.booksystem.dto.BookDto;

import java.util.List;

public interface BookService {
    List<BookDto> getAllBooks();

    BookDto getBookByIsbn(String isbn);
}
