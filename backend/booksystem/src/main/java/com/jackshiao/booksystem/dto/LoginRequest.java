package com.jackshiao.booksystem.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "手機號碼不可為空")
    private String phoneNumber;

    @NotBlank(message = "密碼不可為空")
    private String password;
}
