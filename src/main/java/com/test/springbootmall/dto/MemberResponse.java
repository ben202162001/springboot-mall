package com.test.springbootmall.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.test.springbootmall.model.UserForHibernate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class MemberResponse {
    public final int userId;
    public final String userName;
    public final String phoneNumber;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    public final LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    public final LocalDateTime editTime;

    public MemberResponse(UserForHibernate user) {
        userId = user.getUserId();
        userName = user.getUserName();
        phoneNumber = user.getPhoneNumber();
        createTime = toLocalDateTime(user.getCreateTime());
        editTime = toLocalDateTime(user.getEditTime());
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null : LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }
}
