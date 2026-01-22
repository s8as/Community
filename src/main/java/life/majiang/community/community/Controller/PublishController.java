package life.majiang.community.community.Controller;

import life.majiang.community.community.Mapper.QuestionMapper;
import life.majiang.community.community.Mapper.UserMapper;
import life.majiang.community.community.Model.Question;
import life.majiang.community.community.Model.User;
import life.majiang.community.community.dto.QuestionDTO;
import life.majiang.community.community.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;

@Controller
public class PublishController {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private QuestionService questionService;

    @GetMapping("/publish/{id}")
    public String edit(@PathVariable("id") Integer id, Model model) {
        QuestionDTO question = questionService. getById(id);
        model.addAttribute("title", question.getTitle());
        model.addAttribute("description", question.getDescription());
        model.addAttribute("tag", question.getTag());
        model.addAttribute("id", question.getId());
    return "publish";
    }

    @GetMapping("/publish")
    public String publish() {
        return "publish";
    }

    @PostMapping("/publish")
    public String doPublish(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "tag", required = false) String tag,
            @RequestParam(name = "id", required = false) Integer id,
            HttpServletRequest request,
            Model model
    ) {
        // 表单验证
        if (title == null || title.trim().equals("")) {
            model.addAttribute("errorMsg", "问题标题不能为空");
            return "publish";
        }
        if (description == null || description.trim().equals("")) {
            model.addAttribute("errorMsg", "问题补充不能为空");
            return "publish";
        }
        if (tag == null || tag.trim().equals("")) {
            model.addAttribute("errorMsg", "标签不能为空");
            return "publish";
        }
        
        String token = null;
        User user = null;
        
        // 获取用户信息
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    user = userMapper.findByToken(token);
                    if (user != null) {
                        model.addAttribute("user", user);
                    }
                    break;
                }
            }
        }
        
        // 检查用户是否登录
        // 在PublishController中，确认user不为null后再创建问题
        if (user == null) {
            model.addAttribute("errorMsg", "用户未登录");
            return "publish";
        }
        
        // 然后再创建问题
        Question question = new Question();
        question.setTitle(title);
        question.setDescription(description);
        question.setTag(tag);
        question.setCreator(user.getId());  // 这里确保user.getId()不为null
        question.setId(id);
        
         questionService.createOrUpdate(question);
        return "redirect:/"; // 发布成功后重定向到首页
    }
}