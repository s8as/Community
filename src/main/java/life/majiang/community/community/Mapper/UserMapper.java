// 修改UserMapper.java
package life.majiang.community.community.Mapper;

import life.majiang.community.community.Model.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    @Insert("insert into users(name, account_id, token, gmt_create, gmt_modified, avatar_url) " +
            "values(#{name}, #{accountId}, #{token}, #{gmtCreate}, #{gmtModified}, #{avatarUrl})") // 改为avatarUrl
    void insert(User user);
    
    @Update("update users set name=#{name}, token=#{token}, gmt_modified=#{gmtModified}, avatar_url=#{avatarUrl} " +
            "where account_id=#{accountId}") // 改为avatarUrl和accountId
    void update(User user);
    
    @Select("select * from users where token = #{token}")
    User findByToken(@Param("token") String token);

    @Select("select * from users where id = #{id}")
    User findById(Integer id);
    
    @Select("select * from users where account_id = #{accountId}")
    User findByAccountId(String accountId);
}