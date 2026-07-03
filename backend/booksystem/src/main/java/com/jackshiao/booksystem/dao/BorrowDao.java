package com.jackshiao.booksystem.dao;

import com.jackshiao.booksystem.dto.BorrowingRecordDto;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BorrowDao {

    private final JdbcTemplate jdbcTemplate;

    public BorrowDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean hasActiveBorrowing(Long userId, String isbn) {
        String sql = """
                SELECT COUNT(*) FROM borrowing_record br
                JOIN inventory i ON br.inventory_id = i.inventory_id
                WHERE br.user_id = ? AND i.isbn = ? AND br.return_time IS NULL
                """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, isbn);
        return count != null && count > 0;
    }

    public int borrowBook(Long userId, String isbn) {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_borrow_book(?, ?, ?)}"),
                (CallableStatementCallback<Integer>) cs -> {
                    cs.setLong(1, userId);
                    cs.setString(2, isbn);
                    cs.registerOutParameter(3, Types.INTEGER);
                    cs.execute();
                    return cs.getInt(3);
                });
    }

    public int returnBook(Long userId, Long recordId) {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_return_book(?, ?, ?)}"),
                (CallableStatementCallback<Integer>) cs -> {
                    cs.setLong(1, userId);
                    cs.setLong(2, recordId);
                    cs.registerOutParameter(3, Types.INTEGER);
                    cs.execute();
                    return cs.getInt(3);
                });
    }

    public List<BorrowingRecordDto> getUserBorrowings(Long userId) {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_get_user_borrowings(?)}"),
                (CallableStatementCallback<List<BorrowingRecordDto>>) cs -> {
                    cs.setLong(1, userId);
                    cs.execute();
                    List<BorrowingRecordDto> records = new ArrayList<>();
                    ResultSet rs = cs.getResultSet();
                    while (rs != null && rs.next()) {
                        BorrowingRecordDto dto = new BorrowingRecordDto();
                        dto.setRecordId(rs.getLong("record_id"));
                        dto.setInventoryId(rs.getLong("inventory_id"));
                        dto.setIsbn(rs.getString("isbn"));
                        dto.setBookName(rs.getString("book_name"));
                        dto.setAuthor(rs.getString("author"));
                        Timestamp borrowTime = rs.getTimestamp("borrowing_time");
                        dto.setBorrowingTime(borrowTime != null ? borrowTime.toLocalDateTime() : null);
                        Timestamp returnTime = rs.getTimestamp("return_time");
                        dto.setReturnTime(returnTime != null ? returnTime.toLocalDateTime() : null);
                        records.add(dto);
                    }
                    return records;
                });
    }
}
