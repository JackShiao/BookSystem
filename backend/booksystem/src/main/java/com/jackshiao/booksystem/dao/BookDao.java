package com.jackshiao.booksystem.dao;

import com.jackshiao.booksystem.dto.BookDto;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BookDao {

    private final JdbcTemplate jdbcTemplate;

    public BookDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BookDto> getBooksWithAvailability() {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_get_books_with_availability()}"),
                (CallableStatementCallback<List<BookDto>>) cs -> {
                    cs.execute();
                    List<BookDto> books = new ArrayList<>();
                    ResultSet rs = cs.getResultSet();
                    while (rs != null && rs.next()) {
                        BookDto dto = new BookDto();
                        dto.setIsbn(rs.getString("isbn"));
                        dto.setName(rs.getString("name"));
                        dto.setAuthor(rs.getString("author"));
                        dto.setIntroduction(rs.getString("introduction"));
                        dto.setAvailableCount(rs.getInt("available_count"));
                        dto.setTotalCount(rs.getInt("total_count"));
                        books.add(dto);
                    }
                    return books;
                });
    }

    public BookDto getBookByIsbn(String isbn) {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_get_book_by_isbn(?)}"),
                (CallableStatementCallback<BookDto>) cs -> {
                    cs.setString(1, isbn);
                    cs.execute();
                    ResultSet rs = cs.getResultSet();
                    if (rs != null && rs.next()) {
                        BookDto dto = new BookDto();
                        dto.setIsbn(rs.getString("isbn"));
                        dto.setName(rs.getString("name"));
                        dto.setAuthor(rs.getString("author"));
                        dto.setIntroduction(rs.getString("introduction"));
                        dto.setAvailableCount(rs.getInt("available_count"));
                        dto.setTotalCount(rs.getInt("total_count"));
                        return dto;
                    }
                    return null;
                });
    }
}
