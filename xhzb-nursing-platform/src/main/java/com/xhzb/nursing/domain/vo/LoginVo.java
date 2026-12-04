package com.xhzb.nursing.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 微信登录成功响应。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVo
{
    private String token;
    private String nickName;
}
