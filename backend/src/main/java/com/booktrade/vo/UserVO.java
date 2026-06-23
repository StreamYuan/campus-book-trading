package com.booktrade.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;

    private String username;

    private String phone;

    private String avatar;

    private Integer creditScore;

    private Integer role;

    private Integer status;

    private String token;

    private LocalDateTime createTime;
}
