package cn.caijiajia.user.common.resp;

import cn.caijiajia.user.common.req.PageBaseReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页响应结果
 * @param <T> 返回对象类型
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PagingResp<T> {
    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 总记录数
     */
    private Long totalCount;

    /**
     * 总页数
     */
    private Integer totalPage;

    /**
     * 数据列表
     */
    private List<T> list;

    /**
     * 返回空响应
     *
     * @param req 分页请求对象，参考 {@link PageBaseReq}
     * @return 空的分页响应对象
     */
    public PagingResp<T> emptyResp(PageBaseReq req) {
        this.pageNum = req.getPageNum();
        this.pageSize = req.getPageSize();
        this.totalPage = 0;
        this.list = new ArrayList<>();
        return this;
    }
}