package com.ruoyi.framework.shiro.authc;

import org.apache.shiro.authc.UsernamePasswordToken;

/**
 * OAuth2 登录 token。
 */
public class OAuth2AuthenticationToken extends UsernamePasswordToken
{
    private static final long serialVersionUID = 1L;

    private final String provider;

    private final String providerUserId;

    public OAuth2AuthenticationToken(String username, String provider, String providerUserId)
    {
        super(username, "", false);
        this.provider = provider;
        this.providerUserId = providerUserId;
    }

    public String getProvider()
    {
        return provider;
    }

    public String getProviderUserId()
    {
        return providerUserId;
    }
}
