package cn.sunline.feignclient.model.tfc;

import java.util.List;

/**
 * @Author: Qin Ling
 * @Description: 入账明细
 * @Date:Create：in 2020/4/24 18:05
 */
public class RepayDetailFeign {

    /**
     * 入账流水号（外部交易流水号）
     */
    private String extBizOrderId;

    /**
     * 入账明细
     */
    private List<RepayDetailPlanFeign> repayDetailPlanList;

    /**
     * 提前结清减免金额
     */
    private Integer earlySettleAmount;


    public List<RepayDetailPlanFeign> getRepayDetailPlanList() {
        return repayDetailPlanList;
    }

    public void setRepayDetailPlanList(List<RepayDetailPlanFeign> repayDetailPlanList) {
        this.repayDetailPlanList = repayDetailPlanList;
    }

    public String getExtBizOrderId() {
        return extBizOrderId;
    }

    public void setExtBizOrderId(String extBizOrderId) {
        this.extBizOrderId = extBizOrderId;
    }

    public Integer getEarlySettleAmount() {
        return earlySettleAmount;
    }

    public void setEarlySettleAmount(Integer earlySettleAmount) {
        this.earlySettleAmount = earlySettleAmount;
    }
}
