package life.majiang.community.community.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

@Data
public class GitUser {
    private String name;
    private Long id;
    private String bio;
    //接受值为avatar_url
    @JSONField(name = "avatar_url")
    private String avatarUrl; // 改为驼峰命名
}