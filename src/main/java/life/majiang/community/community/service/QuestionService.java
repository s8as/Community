// 修改 QuestionService.java
package life.majiang.community.community.service;

import life.majiang.community.community.Mapper.QuestionMapper;
import life.majiang.community.community.Mapper.UserMapper;
import life.majiang.community.community.Model.Question;
import life.majiang.community.community.Model.User;
import life.majiang.community.community.dto.PaginationDTO;
import life.majiang.community.community.dto.QuestionDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private UserMapper userMapper;
    
    public PaginationDTO list(Integer page, Integer size) {
        // 计算分页参数：offset = (page - 1) * size
        Integer offset=size*(page-1);
        List<Question> questionList = questionMapper.list(offset,size);
        List<QuestionDTO> questionDTOList = new ArrayList<>();
        PaginationDTO paginationDTO=new PaginationDTO();
        
        for (Question question : questionList) {
            System.out.println("Question ID: " + question.getId() + ", Creator: " + question.getCreator());
            
            QuestionDTO questionDTO = new QuestionDTO();
            BeanUtils.copyProperties(question, questionDTO);
            
            if (question.getCreator() != null) {
                User user = userMapper.findById(question.getCreator());
                System.out.println("Found User: " + user);
                
                // 确保用户对象不为空
                if (user != null) {
                    // 如果用户的头像URL为空，则设置一个默认头像
                    if (user.getAvatarUrl() == null || user.getAvatarUrl().isEmpty()) {
                        user.setAvatarUrl("https://foruda.gitee.com/avatar/1763539162117012899/7599397_good_dev_1763539162.png");
                    }
                    questionDTO.setUser(user);
                }
            }
            
            questionDTOList.add(questionDTO);
        }
        paginationDTO.setQuestionList(questionDTOList); // 改为setQuestionList

        Integer totalCount = questionMapper.count();
        paginationDTO.setPagination(totalCount,page,size);
        return paginationDTO;
    }
    
    public PaginationDTO list(Integer userId, Integer page, Integer size) {
        Integer offset = size * (page - 1);
        List<Question> questionList = questionMapper.listByUserId(userId, offset, size);
        List<QuestionDTO> questionDTOList = new ArrayList<>();
        PaginationDTO paginationDTO = new PaginationDTO();

        for (Question question : questionList) {
            System.out.println("Question ID: " + question.getId() + ", Creator: " + question.getCreator());

            QuestionDTO questionDTO = new QuestionDTO();
            BeanUtils.copyProperties(question, questionDTO);

            if (question.getCreator() != null) {
                User user = userMapper.findById(question.getCreator());
                System.out.println("Found User: " + user);

                // 确保用户对象不为空
                if (user != null) {
                    // 如果用户的头像URL为空，则设置一个默认头像
                    if (user.getAvatarUrl() == null || user.getAvatarUrl().isEmpty()) {
                        user.setAvatarUrl("https://foruda.gitee.com/avatar/1763539162117012899/7599397_good_dev_1763539162.png");
                    }
                    questionDTO.setUser(user);
                }
            }
            questionDTOList.add(questionDTO);
        }
        
        paginationDTO.setQuestionList(questionDTOList);
        Integer totalCount = questionMapper.countByUserId(userId);
        paginationDTO.setPagination(totalCount, page, size);
        return paginationDTO;
    }

    public QuestionDTO getById(Integer id) {
        Question question = questionMapper.getById(id);
        QuestionDTO questionDTO = new QuestionDTO();
        BeanUtils.copyProperties(question, questionDTO);
        User user = userMapper.findById(question.getCreator());
        questionDTO.setUser(user);
        return questionDTO;
    }

    public void createOrUpdate(Question question) {
        if (question.getId() == null) {
            // 新增问题
            question.setGmtCreate(System.currentTimeMillis());
            question.setGmtModified(System.currentTimeMillis());
            questionMapper.create(question);
        } else {
            // 更新问题
            question.setGmtModified(System.currentTimeMillis());
            questionMapper.update(question);
        }
    }
}