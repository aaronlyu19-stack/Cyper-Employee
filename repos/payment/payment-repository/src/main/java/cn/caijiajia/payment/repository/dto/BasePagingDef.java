package cn.caijiajia.payment.repository.dto;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
public class BasePagingDef {

    /**
     * 当前页，从1开始
     */
    private int pageNum;

    /**
     * 每页的记录数
     */
    private int pageSize;
}
