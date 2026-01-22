package life.majiang.community.community.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PaginationDTO {
    private List<QuestionDTO> questionList;
    private boolean showPrevious;
    private boolean showFirstPage;
    private boolean showNext;
    private boolean showEndpage;
    private Integer page;
    private Integer totalPage; // 添加总页数属性，方便模板使用
    private List<Integer> pages;

    public void setPagination(Integer totalCount, Integer page, Integer size) {
        // 初始化pages列表
        pages = new ArrayList<>();

        // 计算总页数
        if (totalCount == 0) {
            totalPage = 1; // 当没有数据时，总页数为1
        } else if (totalCount % size == 0) {
            totalPage = totalCount / size;
        } else {
            totalPage = totalCount / size + 1;
        }

        if(page<1){
            page=1;
        }
        if(page>totalPage){
            page=totalPage;
        }

        // 确保page在有效范围内
        if (page < 1) {
            page = 1;
        } else if (page > totalPage) {
            page = totalPage;
        }

        this.page = page;

        // 分页页码逻辑 - 显示当前页前后各2页，共5个页码
        pages.add(page);
        for (int i = 1; i <= 2; i++) {
            if (page - i > 0) {
                pages.add(0, page - i); // 从前面添加
            }
            if (page + i <= totalPage) {
                pages.add(page + i); // 从后面添加
            }
        }

        // 是否展示上一页
        showPrevious = page != 1;

        // 是否展示下一页
        showNext = page != totalPage;

        // 是否展示第一页
        showFirstPage = !pages.contains(1);

        // 是否展示最后一页
        showEndpage = !pages.contains(totalPage);
    }
}