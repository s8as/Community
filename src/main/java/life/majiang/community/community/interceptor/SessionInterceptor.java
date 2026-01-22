package life.majiang.community.community.interceptor;

import life.majiang.community.community.Mapper.UserMapper;
import life.majiang.community.community.Model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Service
public class SessionInterceptor implements HandlerInterceptor {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private HttpSession session;



    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    String  token = cookie.getValue();
                    User user = userMapper.findByToken(token);
                    if (user != null) {
                        // 如果用户的头像URL为空，则设置一个默认头像
                        if (user.getAvatarUrl() == null || user.getAvatarUrl().isEmpty()) {
                            user.setAvatarUrl("https://foruda.gitee.com/avatar/1763539162117012899/7599397_good_dev_1763539162.png");
                        }
                        request.setAttribute("user", user);
                        session.setAttribute("user", user); // 设置到Session
                    }
                    break;
                }
            }
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}
