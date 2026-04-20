package com.ruoyi.framework.oauth2.service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.oauth2.config.OAuth2Properties;
import com.ruoyi.framework.oauth2.domain.OAuth2UserInfo;
import com.ruoyi.framework.shiro.authc.OAuth2AuthenticationToken;
import com.ruoyi.system.service.ISysUserService;

/**
 * OAuth2 登录流程服务。
 */
@Component
public class OAuth2LoginService
{
    private static final String SESSION_STATE_KEY_PREFIX = "OAUTH2_STATE_";

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private OAuth2Properties oauth2Properties;

    @Autowired
    private ISysUserService userService;

    public Map<String, String> getEnabledProviders()
    {
        if (!oauth2Properties.isEnabled())
        {
            return Collections.emptyMap();
        }
        Map<String, String> providers = new LinkedHashMap<>();
        for (Map.Entry<String, OAuth2Properties.Provider> entry : oauth2Properties.getSafeProviders().entrySet())
        {
            String providerKey = entry.getKey();
            OAuth2Properties.Provider provider = entry.getValue();
            if (isProviderReady(providerKey, provider))
            {
                providers.put(providerKey, StringUtils.defaultIfEmpty(provider.getDisplayName(), providerKey));
            }
        }
        return providers;
    }

    public boolean isEnabled()
    {
        return !getEnabledProviders().isEmpty();
    }

    public String buildAuthorizationUrl(String provider, javax.servlet.http.HttpSession session)
    {
        OAuth2Properties.Provider providerConfig = getProvider(provider);
        String state = UUID.randomUUID().toString().replace("-", "");
        session.setAttribute(buildStateSessionKey(provider), state);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(providerConfig.getAuthorizeUri())
                .queryParam("response_type", "code")
                .queryParam("client_id", providerConfig.getClientId())
                .queryParam("redirect_uri", providerConfig.getRedirectUri())
                .queryParam("state", state);
        if (StringUtils.isNotEmpty(providerConfig.getScope()))
        {
            builder.queryParam("scope", providerConfig.getScope());
        }
        return builder.build().encode().toUriString();
    }

    public OAuth2AuthenticationToken buildAuthenticationToken(String provider, String code, String state,
            javax.servlet.http.HttpSession session)
    {
        OAuth2Properties.Provider providerConfig = getProvider(provider);
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException("OAuth2 回调缺少授权码");
        }
        validateState(provider, state, session);
        String accessToken = getAccessToken(provider, providerConfig, code);
        OAuth2UserInfo oauth2UserInfo = getOAuth2UserInfo(provider, providerConfig, accessToken);
        SysUser user = resolveLocalUser(oauth2UserInfo);
        if (user == null)
        {
            throw new ServiceException(String.format("OAuth2 账号[%s]未匹配到系统用户，请先在系统中创建并绑定邮箱或登录名", oauth2UserInfo.getProviderUserId()));
        }
        return new OAuth2AuthenticationToken(user.getLoginName(), provider, oauth2UserInfo.getProviderUserId());
    }

    private void validateState(String provider, String state, javax.servlet.http.HttpSession session)
    {
        if (StringUtils.isEmpty(state))
        {
            throw new ServiceException("OAuth2 state 为空，疑似非法请求");
        }
        String key = buildStateSessionKey(provider);
        Object expectedState = session.getAttribute(key);
        session.removeAttribute(key);
        if (!(expectedState instanceof String) || !StringUtils.equals((String) expectedState, state))
        {
            throw new ServiceException("OAuth2 state 校验失败，疑似非法请求");
        }
    }

    private String getAccessToken(String provider, OAuth2Properties.Provider providerConfig, String code)
    {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("client_id", providerConfig.getClientId());
        body.add("client_secret", providerConfig.getClientSecret());
        body.add("code", code);
        body.add("redirect_uri", providerConfig.getRedirectUri());

        try
        {
            ResponseEntity<String> response = restTemplate.postForEntity(providerConfig.getTokenUri(), new HttpEntity<>(body, headers),
                    String.class);
            if (!response.getStatusCode().is2xxSuccessful())
            {
                throw new ServiceException("OAuth2 获取 access_token 失败");
            }
            return parseAccessToken(response.getBody());
        }
        catch (RestClientException e)
        {
            throw new ServiceException(String.format("OAuth2 获取 access_token 异常(provider=%s): %s", provider, e.getMessage()));
        }
    }

    private OAuth2UserInfo getOAuth2UserInfo(String provider, OAuth2Properties.Provider providerConfig, String accessToken)
    {
        String responseBody = requestUserInfo(providerConfig.getUserInfoUri(), accessToken);
        if (StringUtils.isEmpty(responseBody))
        {
            throw new ServiceException("OAuth2 获取用户信息为空");
        }
        JSONObject jsonObject = JSON.parseObject(responseBody);
        if (jsonObject == null)
        {
            throw new ServiceException("OAuth2 用户信息格式错误");
        }

        OAuth2UserInfo userInfo = new OAuth2UserInfo();
        userInfo.setProvider(provider);
        userInfo.setProviderUserId(extractField(jsonObject, providerConfig.getUserIdField()));
        userInfo.setLoginName(extractField(jsonObject, providerConfig.getLoginNameField()));
        userInfo.setUserName(extractField(jsonObject, providerConfig.getUserNameField()));
        userInfo.setEmail(extractField(jsonObject, providerConfig.getEmailField()));

        if (StringUtils.isEmpty(userInfo.getProviderUserId()))
        {
            throw new ServiceException("OAuth2 用户标识为空，无法登录");
        }
        return userInfo;
    }

    private String requestUserInfo(String userInfoUri, String accessToken)
    {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        try
        {
            ResponseEntity<String> response = restTemplate.exchange(userInfoUri, HttpMethod.GET, new HttpEntity<>(headers),
                    String.class);
            if (response.getStatusCode().is2xxSuccessful())
            {
                return response.getBody();
            }
        }
        catch (HttpStatusCodeException e)
        {
            // 某些 OAuth2 提供方要求 access_token 走 query 参数，下面会降级重试
        }

        String uriWithToken = UriComponentsBuilder.fromHttpUrl(userInfoUri)
                .queryParam("access_token", accessToken)
                .build()
                .encode()
                .toUriString();
        try
        {
            ResponseEntity<String> response = restTemplate.getForEntity(uriWithToken, String.class);
            if (!response.getStatusCode().is2xxSuccessful())
            {
                throw new ServiceException("OAuth2 获取用户信息失败");
            }
            return response.getBody();
        }
        catch (RestClientException e)
        {
            throw new ServiceException("OAuth2 获取用户信息异常: " + e.getMessage());
        }
    }

    private String parseAccessToken(String rawResponse)
    {
        if (StringUtils.isEmpty(rawResponse))
        {
            throw new ServiceException("OAuth2 token 响应为空");
        }

        try
        {
            JSONObject jsonObject = JSON.parseObject(rawResponse);
            if (jsonObject != null)
            {
                String token = jsonObject.getString("access_token");
                if (StringUtils.isNotEmpty(token))
                {
                    return token;
                }
            }
        }
        catch (Exception ignored)
        {
            // 兼容 application/x-www-form-urlencoded 响应
        }

        String token = extractFromQuery(rawResponse, "access_token");
        if (StringUtils.isEmpty(token))
        {
            throw new ServiceException("OAuth2 token 响应未包含 access_token");
        }
        return token;
    }

    private String extractFromQuery(String rawResponse, String key)
    {
        String[] pairs = rawResponse.split("&");
        for (String pair : pairs)
        {
            String[] keyVal = pair.split("=", 2);
            if (keyVal.length != 2)
            {
                continue;
            }
            String currentKey = decodeUtf8(keyVal[0]);
            if (StringUtils.equals(currentKey, key))
            {
                return decodeUtf8(keyVal[1]);
            }
        }
        return null;
    }

    private String decodeUtf8(String value)
    {
        try
        {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        }
        catch (Exception e)
        {
            throw new ServiceException("OAuth2 参数解码失败");
        }
    }

    private String extractField(JSONObject object, String fieldPath)
    {
        if (object == null || StringUtils.isEmpty(fieldPath))
        {
            return null;
        }
        Object current = object;
        String[] fields = fieldPath.split("\\.");
        for (String field : fields)
        {
            if (!(current instanceof JSONObject))
            {
                return null;
            }
            current = ((JSONObject) current).get(field);
            if (current == null)
            {
                return null;
            }
        }
        return String.valueOf(current);
    }

    private SysUser resolveLocalUser(OAuth2UserInfo userInfo)
    {
        if (StringUtils.isNotEmpty(userInfo.getEmail()))
        {
            SysUser userByEmail = userService.selectUserByEmail(userInfo.getEmail());
            if (userByEmail != null)
            {
                return userByEmail;
            }
        }
        if (StringUtils.isNotEmpty(userInfo.getLoginName()))
        {
            SysUser userByLoginName = userService.selectUserByLoginName(userInfo.getLoginName());
            if (userByLoginName != null)
            {
                return userByLoginName;
            }
        }
        return null;
    }

    private OAuth2Properties.Provider getProvider(String provider)
    {
        if (!isProviderKeyValid(provider))
        {
            throw new ServiceException("非法 OAuth2 provider");
        }
        OAuth2Properties.Provider providerConfig = oauth2Properties.getSafeProviders().get(provider);
        if (!isProviderReady(provider, providerConfig))
        {
            throw new ServiceException("OAuth2 provider 未启用或配置不完整: " + provider);
        }
        return providerConfig;
    }

    private boolean isProviderReady(String providerKey, OAuth2Properties.Provider provider)
    {
        return isProviderKeyValid(providerKey)
                && provider != null
                && provider.isEnabled()
                && StringUtils.isNotEmpty(provider.getClientId())
                && StringUtils.isNotEmpty(provider.getClientSecret())
                && StringUtils.isNotEmpty(provider.getAuthorizeUri())
                && StringUtils.isNotEmpty(provider.getTokenUri())
                && StringUtils.isNotEmpty(provider.getUserInfoUri())
                && StringUtils.isNotEmpty(provider.getRedirectUri());
    }

    private boolean isProviderKeyValid(String provider)
    {
        return StringUtils.isNotEmpty(provider) && provider.matches("^[a-zA-Z0-9_-]+$");
    }

    private String buildStateSessionKey(String provider)
    {
        return SESSION_STATE_KEY_PREFIX + provider;
    }
}
