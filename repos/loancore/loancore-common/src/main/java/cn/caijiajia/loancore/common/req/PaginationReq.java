package cn.caijiajia.loancore.common.req;

import lombok.Getter;
import lombok.Setter;

/**
 * 分页查询通用请求
 *
 * @author zfl
 * @date 2025/3/21 10:38
 */
@Getter
@Setter
public class PaginationReq {

    /**
     * 当前页
     */
    private Integer currentPage = 1;

    /**
     * 每页记录数
     */
    private Integer pageSize = 10;
}