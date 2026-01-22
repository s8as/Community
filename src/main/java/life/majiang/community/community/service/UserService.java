package life.majiang.community.community.service;

import life.majiang.community.community.Mapper.UserMapper;
import life.majiang.community.community.Model.User;
import life.majiang.community.community.dto.GitUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;
    public void createOrUpdate(GitUser gitUser, HttpServletResponse response, HttpSession session) {
        User user = userMapper.findByAccountId(String.valueOf(gitUser.getId()));
        if (gitUser != null) {
            // 查找是否已有该用户
            User existingUser = userMapper.findByAccountId(String.valueOf(gitUser.getId()));

            if (existingUser != null) {
                // 更新现有用户信息
                existingUser.setName(gitUser.getName());
                existingUser.setGmtModified(System.currentTimeMillis());
                existingUser.setAvatarUrl(gitUser.getAvatarUrl());

                // 保存更新后的用户信息
                userMapper.update(existingUser);

                // 设置token到Cookie
                Cookie cookie = new Cookie("token", existingUser.getToken());
                cookie.setPath("/");
                cookie.setMaxAge(60 * 60 * 24 * 30);
                response.addCookie(cookie);
            } else {
                // 创建本地用户对象
                User newUser = new User();
                // 生成唯一token
                String token = UUID.randomUUID().toString();

                // 设置用户信息
                newUser.setName(gitUser.getName());
                newUser.setAccountId(String.valueOf(gitUser.getId()));
                newUser.setToken(token);
                newUser.setGmtCreate(System.currentTimeMillis());
                newUser.setGmtModified(System.currentTimeMillis());
                newUser.setAvatarUrl(gitUser.getAvatarUrl());

                // 保存用户到数据库
                userMapper.insert(user);

                // 设置token到Cookie
                Cookie cookie = new Cookie("token", token);
                cookie.setPath("/"); // 设置Cookie路径，确保全站可访问
                cookie.setMaxAge(60 * 60 * 24 * 30); // 设置Cookie有效期为30天
                response.addCookie(cookie);
            }

            // 将用户信息存入Session
            // 在callback方法中，登录成功后获取最新的用户信息并保存到Session
            User currentUser = userMapper.findByAccountId(String.valueOf(gitUser.getId()));
            if (currentUser != null) {
                System.out.println("当前用户信息: " + currentUser);
                System.out.println("当前用户头像URL: " + currentUser.getAvatarUrl());
                session.setAttribute("user", currentUser);
            }
        }


    }


}
