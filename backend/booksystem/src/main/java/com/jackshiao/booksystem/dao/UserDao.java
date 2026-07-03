package com.jackshiao.booksystem.dao;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int registerUser(String phoneNumber, String hashedPassword, String userName) {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_register_user(?, ?, ?, ?)}"),
                (CallableStatementCallback<Integer>) cs -> {
                    cs.setString(1, phoneNumber);
                    cs.setString(2, hashedPassword);
                    cs.setString(3, userName);
                    cs.registerOutParameter(4, Types.INTEGER);
                    cs.execute();
                    return cs.getInt(4);
                });
    }

    public Map<String, Object> getUserByPhone(String phoneNumber) {
        return jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_get_user_by_phone(?)}"),
                (CallableStatementCallback<Map<String, Object>>) cs -> {
                    cs.setString(1, phoneNumber);
                    cs.execute();
                    ResultSet rs = cs.getResultSet();
                    if (rs != null && rs.next()) {
                        Map<String, Object> user = new HashMap<>();
                        user.put("user_id", rs.getLong("user_id"));
                        user.put("phone_number", rs.getString("phone_number"));
                        user.put("password", rs.getString("password"));
                        user.put("user_name", rs.getString("user_name"));
                        return user;
                    }
                    return null;
                });
    }

    public void updateLastLogin(Long userId) {
        jdbcTemplate.execute(
                con -> con.prepareCall("{call sp_update_last_login(?)}"),
                (CallableStatementCallback<Void>) cs -> {
                    cs.setLong(1, userId);
                    cs.execute();
                    return null;
                });
    }

}
