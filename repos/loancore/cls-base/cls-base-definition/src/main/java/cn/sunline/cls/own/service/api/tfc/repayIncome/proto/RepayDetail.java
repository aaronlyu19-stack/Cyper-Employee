package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: Qin Ling
 * @Description: 入账明细
 * @Date:Create：in 2020/4/24 18:05
 */
@ApiModel("入账明细")
public class RepayDetail {

    /**
     * 入账流水号（外部交易流水号）
     */
	@ApiModelProperty("入账流水号（外部交易流水号）")
    private String extBizOrderId;

    /**
     * 入账明细
     */
	@ApiModelProperty("入账明细")
    private List<RepayDetailPlan> repayDetailPlanList;

    /**
     * 提前结清减免金额
     */
	@ApiModelProperty("提前结清减免金额")
    private BigDecimal earlySettleAmount;


    public List<RepayDetailPlan> getRepayDetailPlanList() {
        return repayDetailPlanList;
    }

    public void setRepayDetailPlanList(List<RepayDetailPlan> repayDetailPlanList) {
        this.repayDetailPlanList = repayDetailPlanList;
    }

    public String getExtBizOrderId() {
        return extBizOrderId;
    }

    public void setExtBizOrderId(String extBizOrderId) {
        this.extBizOrderId = extBizOrderId;
    }

    public BigDecimal getEarlySettleAmount() {
        return earlySettleAmount;
    }

    public void setEarlySettleAmount(BigDecimal earlySettleAmount) {
        this.earlySettleAmount = earlySettleAmount;
    }
}
