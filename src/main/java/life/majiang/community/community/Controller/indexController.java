package life.majiang.community.community.Controller;

import life.majiang.community.community.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class indexController {
    
    @Autowired
    private QuestionService questionService;
    
    @Value("${github.login.url}")
    private String githubLoginUrl;
    
    @Value("${github.client.id}")
    private String clientId;

    @Value("${github.redirect.uri}")
    private String redirectUri;

    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(name="page", defaultValue = "1") Integer page,
                        @RequestParam(name="size", defaultValue = "5") Integer size) {
        // 动态替换占位符
        String loginUrl = githubLoginUrl
            .replace("{client_id}", clientId)
            .replace("{redirect_uri}", redirectUri);
        model.addAttribute("githubLoginUrl", loginUrl);
        
        // 获取问题列表分页数据
        model.addAttribute("pagination", questionService.list(page, size));

        return "index";
    }
}