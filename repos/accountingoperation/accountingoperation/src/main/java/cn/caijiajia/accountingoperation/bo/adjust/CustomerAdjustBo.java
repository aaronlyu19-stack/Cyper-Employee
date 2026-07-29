package cn.caijiajia.accountingoperation.bo.adjust;

import lombok.Data;

import java.util.List;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2022-11-08 5:03 下午
 */
@Data
public class CustomerAdjustBo {

    /**
     * 使用中额度
     */
    private Integer usedAdjustAmount;

    /**
     * 使用中额度订单的客户数量
     */
    private List<String> usedAdjustNum;

    /**
     * 已使用额度
     */
    private Integer paidAdjustAmount;

    /**
     * 已使用额度订单的客户数量
     */
    private List<String> paidAdjustNum;



}
