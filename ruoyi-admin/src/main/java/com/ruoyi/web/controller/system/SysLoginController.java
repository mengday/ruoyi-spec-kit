package com.ruoyi.web.controller.system;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.UriUtils;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.oauth2.service.OAuth2LoginService;
import com.ruoyi.framework.shiro.authc.OAuth2AuthenticationToken;
import com.ruoyi.framework.web.service.ConfigService;

/**
 * 登录验证。
 *
 * @author ruoyi
 */
@Controller
public class SysLoginController extends BaseController
{
    /**
     * 是否开启记住我功能。
     */
    @Value("${shiro.rememberMe.enabled: false}")
    private boolean rememberMe;

    @Autowired
    private ConfigService configService;

    @Autowired
    private OAuth2LoginService oauth2LoginService;

    @GetMapping("/login")
    public String login(HttpServletRequest request, HttpServletResponse response, ModelMap mmap)
    {
        if (ServletUtils.isAjaxRequest(request))
        {
            return ServletUtils.renderString(response, "{\"code\":\"1\",\"msg\":\"未登录或登录超时。请重新登录\"}");
        }
        mmap.put("isRemembered", rememberMe);
        mmap.put("isAllowRegister", Convert.toBool(configService.getKey("sys.account.registerUser"), false));

        Map<String, String> oauth2Providers = oauth2LoginService.getEnabledProviders();
        mmap.put("oauth2Providers", oauth2Providers);
        mmap.put("oauth2Enabled", !oauth2Providers.isEmpty());
        return "login";
    }

    @PostMapping("/login")
    @ResponseBody
    public AjaxResult ajaxLogin(String username, String password, Boolean rememberMe)
    {
        UsernamePasswordToken token = new UsernamePasswordToken(username, password, rememberMe);
        Subject subject = SecurityUtils.getSubject();
        try
        {
            subject.login(token);
            return success();
        }
        catch (AuthenticationException e)
        {
            String msg = "用户或密码错误";
            if (StringUtils.isNotEmpty(e.getMessage()))
            {
                msg = e.getMessage();
            }
            return error(msg);
        }
    }

    @GetMapping("/oauth2/authorization/{provider}")
    public String oauth2Authorize(@PathVariable("provider") String provider, HttpServletRequest request)
    {
        try
        {
            String redirectUrl = oauth2LoginService.buildAuthorizationUrl(provider, request.getSession());
            return "redirect:" + redirectUrl;
        }
        catch (Exception e)
        {
            return buildLoginErrorRedirect(e.getMessage());
        }
    }

    @GetMapping("/oauth2/callback/{provider}")
    public String oauth2Callback(@PathVariable("provider") String provider, String code, String state, String error,
            String error_description, HttpServletRequest request)
    {
        if (StringUtils.isNotEmpty(error))
        {
            String message = StringUtils.isNotEmpty(error_description) ? error + ": " + error_description : error;
            return buildLoginErrorRedirect("OAuth2 授权失败: " + message);
        }

        try
        {
            OAuth2AuthenticationToken token = oauth2LoginService.buildAuthenticationToken(provider, code, state,
                    request.getSession());
            Subject subject = SecurityUtils.getSubject();
            subject.login(token);
            return "redirect:/index";
        }
        catch (AuthenticationException e)
        {
            return buildLoginErrorRedirect(StringUtils.defaultIfEmpty(e.getMessage(), "OAuth2 登录失败"));
        }
        catch (Exception e)
        {
            return buildLoginErrorRedirect(StringUtils.defaultIfEmpty(e.getMessage(), "OAuth2 登录失败"));
        }
    }

    @GetMapping("/unauth")
    public String unauth()
    {
        return "error/unauth";
    }

    private String buildLoginErrorRedirect(String msg)
    {
        String encodedMsg = UriUtils.encode(StringUtils.defaultIfEmpty(msg, "OAuth2 登录失败"), StandardCharsets.UTF_8);
        return "redirect:/login?oauth2Error=" + encodedMsg;
    }
}
