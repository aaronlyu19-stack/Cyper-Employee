package cn.caijiajia.channelcore.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2025/5/29 17:27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayIncomeOrderVo {

    /**
     * 小贷订单号
     */
    private String orderNo;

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
     * 入账分期总明细
     *
     */
    private List<RepayIncomeTermDetail> repayIncomeTermList;
    /**
     * 联合贷入账订单明细
     *
     */
    private List<RepayIncomeOrderDetailSub> subRepayIncomeOrderDetail;

}
