package com.xhzb.nursing.domain.dto;

import lombok.Data;

/** 微信小程序登录请求。 */
@Data
public class UserLoginRequestDto
{
    private String code;
    private String nickName;
    private String phoneCode;
}
