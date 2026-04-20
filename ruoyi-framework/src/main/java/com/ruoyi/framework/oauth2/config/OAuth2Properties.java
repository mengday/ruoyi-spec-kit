package com.ruoyi.framework.oauth2.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * OAuth2 登录配置。
 */
@Component
@ConfigurationProperties(prefix = "oauth2")
public class OAuth2Properties
{
    /**
     * 是否开启 OAuth2 登录。
     */
    private boolean enabled;

    /**
     * 第三方提供方配置，key 为 provider 标识（如 gitee、github）。
     */
    private Map<String, Provider> providers = new LinkedHashMap<>();

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public Map<String, Provider> getProviders()
    {
        return providers;
    }

    public void setProviders(Map<String, Provider> providers)
    {
        this.providers = providers;
    }

    public Map<String, Provider> getSafeProviders()
    {
        return providers == null ? Collections.emptyMap() : providers;
    }

    public static class Provider
    {
        /**
         * provider 开关。
         */
        private boolean enabled = true;

        /**
         * 登录按钮展示名称。
         */
        private String displayName;

        private String clientId;

        private String clientSecret;

        private String authorizeUri;

        private String tokenUri;

        private String userInfoUri;

        private String redirectUri;

        private String scope;

        /**
         * 用户唯一标识字段路径（支持 a.b.c）。
         */
        private String userIdField = "id";

        /**
         * 第三方用户名字段路径。
         */
        private String userNameField = "name";

        /**
         * 第三方登录名字段路径。
         */
        private String loginNameField = "login";

        /**
         * 第三方邮箱字段路径。
         */
        private String emailField = "email";

        public boolean isEnabled()
        {
            return enabled;
        }

        public void setEnabled(boolean enabled)
        {
            this.enabled = enabled;
        }

        public String getDisplayName()
        {
            return displayName;
        }

        public void setDisplayName(String displayName)
        {
            this.displayName = displayName;
        }

        public String getClientId()
        {
            return clientId;
        }

        public void setClientId(String clientId)
        {
            this.clientId = clientId;
        }

        public String getClientSecret()
        {
            return clientSecret;
        }

        public void setClientSecret(String clientSecret)
        {
            this.clientSecret = clientSecret;
        }

        public String getAuthorizeUri()
        {
            return authorizeUri;
        }

        public void setAuthorizeUri(String authorizeUri)
        {
            this.authorizeUri = authorizeUri;
        }

        public String getTokenUri()
        {
            return tokenUri;
        }

        public void setTokenUri(String tokenUri)
        {
            this.tokenUri = tokenUri;
        }

        public String getUserInfoUri()
        {
            return userInfoUri;
        }

        public void setUserInfoUri(String userInfoUri)
        {
            this.userInfoUri = userInfoUri;
        }

        public String getRedirectUri()
        {
            return redirectUri;
        }

        public void setRedirectUri(String redirectUri)
        {
            this.redirectUri = redirectUri;
        }

        public String getScope()
        {
            return scope;
        }

        public void setScope(String scope)
        {
            this.scope = scope;
        }

        public String getUserIdField()
        {
            return userIdField;
        }

        public void setUserIdField(String userIdField)
        {
            this.userIdField = userIdField;
        }

        public String getUserNameField()
        {
            return userNameField;
        }

        public void setUserNameField(String userNameField)
        {
            this.userNameField = userNameField;
        }

        public String getLoginNameField()
        {
            return loginNameField;
        }

        public void setLoginNameField(String loginNameField)
        {
            this.loginNameField = loginNameField;
        }

        public String getEmailField()
        {
            return emailField;
        }

        public void setEmailField(String emailField)
        {
            this.emailField = emailField;
        }
    }
}
