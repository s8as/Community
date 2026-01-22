package life.majiang.community.community.Mapper;

import life.majiang.community.community.Model.Question;
import life.majiang.community.community.dto.QuestionDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface QuestionMapper {
    /**
     * 创建问题
     * @param question 问题
     */
    @Insert("insert into question(title, description, gmt_create, gmt_modified, creator, tag)" +
            " values(#{title}, #{description}, #{gmtCreate}, #{gmtModified}, #{creator}, #{tag})")
    void create(Question question);
    /**
     * 查询所有问题
     * @return 问题列表
     */
    @Select("select * from question limit #{offset}, #{size}")// 查询所有问题,分页查询
    List<Question> list(@Param("offset") Integer offset, @Param("size") Integer size);
    /**
     * 查询所有问题数量
     * @return 问题数量
     */
    @Select("select count(1) from question")
    Integer count();
    /**
     * 根据用户id查询用户创建的所有问题
     * @param userId 用户id
     * @param offset 分页偏移量
     * @param size 每页数量
     * @return 问题列表
     */
    @Select("select * from question where creator = #{userId} limit #{offset}, #{size}")
    List<Question> listByUserId(@Param("userId") Integer userId, @Param("offset") Integer offset, @Param("size") Integer size);
    /**
     * 查询用户创建的所有问题数量
     * @param userId 用户id
     * @return 问题数量
     */
    @Select("select count(1) from question where creator = #{userId}")
    Integer countByUserId(@Param("userId") Integer userId);
    /**
     * 根据id查询问题
     * @param id 问题id
     * @return 问题详情
     */
    @Select("select * from question where id = #{id}")
    Question getById(@Param("id") Integer id);
    /**
     * 更新问题
     * @param question 问题
     */
    @Update("update question set title = #{title}, description = #{description}, gmt_modified = #{gmtModified}, tag = #{tag} where id = #{id}")
    void update(Question question);
}