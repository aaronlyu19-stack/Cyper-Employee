package cn.caijiajia.channelcore.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 类描述
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayIncomeOrderDetailSub {

    /**
     *
     *子订单号
     */
    private String subOrderNo;

    /**
     * 子资金包
     */
    private String subAssetId;


    /**
     * 还款总金额
     * 
     */
    private Integer repayAmount;

    /**
     * 还款本金
     * 
     */
    private Integer repayPrincipal;

    /**
     * 还款利息
     * 
     */
    private Integer repayInterest;

    /**
     * 还款担保费
     * 
     */
    private Integer repayGuaranteeFee;

    /**
     * 还款罚息
     * 
     */
    private Integer repayPen;

    /**
     * 还款提前结清手续费
     * 
     */
    private Integer repayPreFee;

    /**
     * 联合贷分期入账明细
     *
     */
    private List<RepayIncomeTermDetailSub> subRepayIncomeStageDetail;
}