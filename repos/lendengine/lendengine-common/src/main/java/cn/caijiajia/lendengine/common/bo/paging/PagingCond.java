package cn.caijiajia.lendengine.common.bo.paging;

import lombok.Data;

/**
 * @Auther: houjun
 * @Date: 2018/7/11 15:17
 * @Description:
 */
@Data
public class PagingCond extends Paging {
    private String orderBy;
    private String orderDirection = "desc";
}
