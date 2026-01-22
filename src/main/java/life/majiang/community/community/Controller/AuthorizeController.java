package life.majiang.community.community.Controller;

import life.majiang.community.community.Model.User;
import life.majiang.community.community.Mapper.UserMapper;
import life.majiang.community.community.dto.AccessTokenDTO;
import life.majiang.community.community.dto.GitUser;
import life.majiang.community.community.provider.GithubProvider;
import life.majiang.community.community.service.QuestionService;
import life.majiang.community.community.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.UUID;

@Controller
public class AuthorizeController {
    @Autowired
    private GithubProvider githubProvider;

    @Autowired
    private UserService userService;

    
    @GetMapping("/callback")
    public String callback(@RequestParam("code") String code,
                           @RequestParam("state") String state,
                           HttpServletRequest request,
                           HttpServletResponse response,
                           HttpSession session) {
        AccessTokenDTO accessTokenDTO = new AccessTokenDTO();
        accessTokenDTO.setCode(code);
        accessTokenDTO.setState(state);
        accessTokenDTO.setClient_id("Ov23li7EPHx3osz1vwmm");
        accessTokenDTO.setClient_secret("d849f135060df4a5c7cd2bddc6445472bee50ca2");
        accessTokenDTO.setRedirect_uri("http://localhost:8080/callback");
        
        String accessToken = githubProvider.getAccessToken(accessTokenDTO);
        GitUser gitUser = githubProvider.getUser(accessToken);
        
        // 处理用户登录或注册
        userService.createOrUpdate(gitUser, response, session);

        return "redirect:/";
    }
    
    // 退出登录方法
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        // 清除Session
        session.removeAttribute("user");
        
        // 清除Cookie
        Cookie cookie = new Cookie("token", null);
        cookie.setPath("/");
        cookie.setMaxAge(0); // 设置Cookie立即过期
        response.addCookie(cookie);
        
        return "redirect:/";
    }
}