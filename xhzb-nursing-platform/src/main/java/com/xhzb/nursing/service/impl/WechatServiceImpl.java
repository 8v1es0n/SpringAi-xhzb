package com.xhzb.nursing.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class WechatServiceImpl implements com.xhzb.nursing.service.WechatService
{
    private static final String CODE_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    private static final String PHONE_NUMBER_URL = "https://api.weixin.qq.com/wxa/business/getuserphonenumber";

    @Value("${wechat.appid}")
    private String appId;

    @Value("${wechat.secret}")
    private String appSecret;

    @Override
    public String getOpenid(String code)
    {
        String url = CODE_SESSION_URL + "?appid=" + encode(appId) + "&secret=" + encode(appSecret)
                + "&js_code=" + encode(code) + "&grant_type=authorization_code";
        Map<?, ?> result = JSONUtil.toBean(HttpUtil.get(url), Map.class);
        checkWechatError(result);
        Object openid = result.get("openid");
        if (openid == null || openid.toString().isBlank())
        {
            throw new IllegalArgumentException("微信登录凭证无效");
        }
        return openid.toString();
    }

    @Override
    public String getPhone(String detailCode)
    {
        String tokenUrl = ACCESS_TOKEN_URL + "?grant_type=client_credential&appid=" + encode(appId)
                + "&secret=" + encode(appSecret);
        Map<?, ?> tokenResult = JSONUtil.toBean(HttpUtil.get(tokenUrl), Map.class);
        checkWechatError(tokenResult);
        Object accessToken = tokenResult.get("access_token");
        if (accessToken == null || accessToken.toString().isBlank())
        {
            throw new IllegalArgumentException("获取微信接口令牌失败");
        }
        Map<String, String> body = Map.of("code", detailCode);
        String response = HttpUtil.post(PHONE_NUMBER_URL + "?access_token=" + encode(accessToken.toString()),
                JSONUtil.toJsonStr(body));
        Map<?, ?> phoneResult = JSONUtil.toBean(response, Map.class);
        checkWechatError(phoneResult);
        Object phoneInfo = phoneResult.get("phone_info");
        if (phoneInfo instanceof Map<?, ?> info && info.get("phoneNumber") != null)
        {
            return info.get("phoneNumber").toString();
        }
        throw new IllegalArgumentException("获取微信手机号失败");
    }

    private void checkWechatError(Map<?, ?> result)
    {
        Object errorCode = result.get("errcode");
        if (errorCode != null && Integer.parseInt(errorCode.toString()) != 0)
        {
            throw new IllegalArgumentException("微信认证失败：" + result.get("errmsg"));
        }
    }

    private String encode(String value)
    {
        return UriUtils.encodeQueryParam(value, StandardCharsets.UTF_8);
    }
}
