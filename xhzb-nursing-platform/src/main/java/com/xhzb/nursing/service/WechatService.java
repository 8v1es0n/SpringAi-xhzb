package com.xhzb.nursing.service;

public interface WechatService
{
    /** 使用小程序临时登录凭证获取 OpenID。 */
    String getOpenid(String code);

    /** 使用手机号授权凭证获取手机号。 */
    String getPhone(String detailCode);
}
