package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 还款试算结果订单对象
 *
 * @author wuqingwu
 * @create 2025/02/11 20:20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayTrialOrderBO extends BaseBO {

    /**
     * 还款订单号
     */
    private String orderNo;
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
    /**
     * 还款滞纳金
     */
    private Integer repayLateFee;
    /**
     * 还款试算分期列表
     */
    private List<RepayTrialPlanBO> repayTrialPlanList;
}
