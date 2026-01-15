package life.majiang.community.community.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HelloController {
    @GetMapping("hello")
    public String hello(@RequestParam("name") String name, Model model) {
        //把浏览器传过来的值放到model中,command+p键可以查看方法参数
        model.addAttribute("name", name);
        return "hello";
    }
}

