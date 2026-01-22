// 修改User.java实体类
package life.majiang.community.community.Model;

import lombok.Data;

@Data
public class User {
    private Integer id;
    private String name;
    private String accountId;    // 改为驼峰命名
    private String token;
    private Long gmtCreate;
    private Long gmtModified;
    private String avatarUrl;    // 改为驼峰命名
}