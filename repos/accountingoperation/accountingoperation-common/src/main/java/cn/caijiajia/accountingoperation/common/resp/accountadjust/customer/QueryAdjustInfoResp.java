package cn.caijiajia.accountingoperation.common.resp.accountadjust.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @description: 经办当月调整信息-查询resp
 * @author: xiajiyun
 * @createDate: 2022-11-07 4:33 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryAdjustInfoResp implements Serializable {

    private static final long serialVersionUID = -4278707819334962403L;
    /**
     * 已减免客户数量
     */
    private Integer paidAdjustNum;

    /**
     * 剩余减免客户数量
     */
    private Integer unpaidAdjustNum;

    /**
     * 额度使用率
     */
    private BigDecimal adjustAmountRate;

    /**
     * 使用中额度
     */
    private Integer usedAdjustAmount;

    /**
     * 已使用额度
     */
    private Integer paidAdjustAmount;

    /**
     * 剩余可用额度
     */
    private Integer availableAdjustAmount;

    /**
     * 可减免客户数量
     */
    private Integer canAdjustNum;

    /**
     * 可减免额度
     */
    private Integer canAdjustAmount;

    /**
     * 是否包含逾期订单
     */
    private Boolean containExceedPlan;

}
