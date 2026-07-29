package cn.caijiajia.repayengineapi.integration.bo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 子订单入账明细
 *
 * @author: wuqingwu
 * @create: 2025/05/30 17:54
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeSubOrderDetail {


    /**
     * 子订单号
     */
    private String subOrderNo;
    /**
     * 子订单资金包
     */
    private String subAssetId;
    /**
     * 还款总金额
     */
    private Integer repayAmount;
    /**
     * 还款本金
     */
    private Integer repayPrincipal;
    /**
     * 还款利息
     */
    private Integer repayInterest;
    /**
     * 还款担保费
     */
    private Integer repayGuaranteeFee;
    /**
     * 还款罚息
     */
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    private Integer repayPreFee;

}
