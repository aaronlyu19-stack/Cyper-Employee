package cn.caijiajia.channelcore.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 类描述
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayIncomeTermDetailSub {

    /**
     * 期次
     */
    private Integer stageNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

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


}