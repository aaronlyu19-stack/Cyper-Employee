package cn.caijiajia.repayengine.domain.base;

import lombok.Data;

/**
 * 分页查询领域定义，统一承载页码和页大小。
 *
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
public class BasePagingDef {

    /**
     * 当前页，从1开始
     */
    private Integer pageNum;

    /**
     * 每页的记录数
     */
    private Integer pageSize;
}
