package cn.caijiajia.channelcore.components.domain.repay;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayTrialOrderInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialBo extends BaseInfoBo {
    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 还款申请时间
     * 使用场景：算费计算利息会使用，拿该字段和分期还款日比较
     */
    private Date repayApplyTime;

    /**
     * 还款订单信息
     */
    private List<RepayOrderInfoBo> repayOrderInfoBoList;

    /**
     * 试算结果-本次还款总金额
     */
    private Integer repayTotalAmount;

    /**
     * 试算结果-本次还款明细
     */
    private List<RepayTrialOrderInfoBo> repayTrialOrderInfoBoList;

    /**
     * 刷新还款订单信息
     *
     * @param repayOrderInfoBoList
     */
    public void refreshRepayOrderInfo(List<RepayOrderInfoBo> repayOrderInfoBoList) {
        // 还款订单信息
        setRepayOrderInfoBoList(repayOrderInfoBoList);
    }

    /**
     * 刷新还款试算结果信息
     *
     * @param repayTotalAmount
     * @param repayTrialOrderInfoBoList
     */
    public void refreshRepayTrialResultInfo(List<RepayTrialOrderInfoBo> repayTrialOrderInfoBoList, Integer repayTotalAmount) {
        // 本次应还总金额
        setRepayTotalAmount(repayTotalAmount);
        // 订单明细信息
        setRepayTrialOrderInfoBoList(repayTrialOrderInfoBoList);
    }

}
