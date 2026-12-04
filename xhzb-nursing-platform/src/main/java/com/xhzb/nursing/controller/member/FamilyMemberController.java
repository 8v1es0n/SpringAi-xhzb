package com.xhzb.nursing.controller.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.core.domain.entity.SysUser;
import com.xhzb.common.core.domain.model.LoginUser;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.framework.web.service.TokenService;
import com.xhzb.nursing.domain.FamilyMember;
import com.xhzb.nursing.domain.dto.UserLoginRequestDto;
import com.xhzb.nursing.domain.vo.LoginVo;
import com.xhzb.nursing.service.IFamilyMemberService;
import com.xhzb.nursing.service.WechatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/member/user")
public class FamilyMemberController
{
    private static final String[] NAME_PREFIXES = {"好柿开花", "平安喜乐", "春风得意", "星河入梦", "岁月静好",
            "万事顺遂", "心想事成", "花开富贵", "吉祥如意", "福星高照"};

    @Autowired
    private IFamilyMemberService familyMemberService;

    @Autowired
    private WechatService wechatService;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public AjaxResult login(@RequestBody UserLoginRequestDto request)
    {
        if (request == null || StringUtils.isEmpty(request.getCode()) || StringUtils.isEmpty(request.getPhoneCode()))
        {
            return AjaxResult.error("微信登录凭证和手机号授权凭证不能为空");
        }

        String openId = wechatService.getOpenid(request.getCode());
        String phone = wechatService.getPhone(request.getPhoneCode());
        FamilyMember member = familyMemberService.getOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getOpenId, openId).last("limit 1"));
        if (member == null)
        {
            member = familyMemberService.getOne(new LambdaQueryWrapper<FamilyMember>()
                    .eq(FamilyMember::getPhone, phone).last("limit 1"));
        }
        if (member == null)
        {
            member = new FamilyMember();
            member.setPhone(phone);
            member.setOpenId(openId);
            member.setName(generateName(phone));
            familyMemberService.save(member);
        }
        else if (!openId.equals(member.getOpenId()))
        {
            member.setOpenId(openId);
            member.setPhone(phone);
            familyMemberService.updateById(member);
        }

        // TokenService stores LoginUser in Redis and issues the framework JWT.
        SysUser user = new SysUser();
        user.setUserId(member.getId());
        user.setUserName(member.getName());
        LoginUser loginUser = new LoginUser(member.getId(), null, user, Set.of());
        String token = tokenService.createToken(loginUser);
        return AjaxResult.success(new LoginVo(token, member.getName()));
    }

    private String generateName(String phone)
    {
        String suffix = phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone;
        return NAME_PREFIXES[ThreadLocalRandom.current().nextInt(NAME_PREFIXES.length)] + suffix;
    }
}