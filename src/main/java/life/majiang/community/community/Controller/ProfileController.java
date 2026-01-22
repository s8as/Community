package life.majiang.community.community.Controller;

import life.majiang.community.community.Mapper.UserMapper;
import life.majiang.community.community.Model.User;
import life.majiang.community.community.dto.PaginationDTO;
import life.majiang.community.community.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Controller
public class ProfileController {
    @Autowired
    private QuestionService questionService;
    @GetMapping("/profile/{action}")
    public String profile(HttpServletRequest request, HttpSession session,
                          @PathVariable("action") String action,
                          @RequestParam(value = "page", defaultValue = "1") Integer page,
                          @RequestParam(value = "size", defaultValue = "5") Integer size,
                          Model model) {
        // 检查用户是否登录
        User user = (User) session.getAttribute("user");
        
        // 如果session中没有用户信息，检查cookie
        if (user == null) {
            String token = null;
            Cookie[] cookies = request.getCookies();

        }
        user = (User) request.getSession().getAttribute("user");
        
        // 如果用户仍未登录，重定向到首页
        if (user == null) {
            return "redirect:/";
        }
        
        model.addAttribute("user", user);
        
        if("questions".equals(action)){
            model.addAttribute("section", "questions");
            model.addAttribute("sectionName", "我的提问");
            // 调用QuestionService的list方法获取用户的提问，并将结果添加到model中
            PaginationDTO pagination = questionService.list(user.getId(), page, size);
            model.addAttribute("pagination", pagination);
        } else if("replies".equals(action)) {
            model.addAttribute("section", "replies");
            model.addAttribute("sectionName", "我的回复");
        }

        return "profile";
    }
}