package cn.caijiajia.channelcore.components.domain.repay;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.common.DeductBillInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款申请业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepayApplyBo extends BaseInfoBo {

    //----------------------------------------------------还款申请传参-------------------------------------------------------------
    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 订单信息
     */
    private List<RepayOrderInfoBo> repayOrderInfoBoList;

    /**
     * 扣款单信息
     */
    private DeductBillInfoBo deductBillInfoBo;

    /**
     * 扣款单业务对象列表
     */
    private List<DeductBillBO> deductBillBOList;

    /**
     * 卡信息
     */
    private UserCardInfoBo userCardInfoBo;

    /**
     * 还款申请时间
     * 使用场景：算费计算利息会使用，拿该字段和分期还款日比较
     */
    private Date repayApplyTime;

    /**
     * 订单还款总金额
     * 使用场景：还款提交非空
     */
    private Integer repayTotalAmount;

    /**
     * 是否同步还款
     */
    private Indicator repaySync;

    //----------------------------------------------------还款申请结果-------------------------------------------------------------
    /**
     * 还款结果
     */
    private RepayResultBo repayResultBo;

    /**
     * 所有订单号
     *
     * @return
     */
    public List<String> listRepayOrderNo() {
        return repayOrderInfoBoList.stream().map(RepayOrderInfoBo::getOrderNo).collect(Collectors.toList());
    }

    /**
     * 刷新还款总金额
     * 逻辑：线上还款以传入金额为准，线下还款以试算结果为准
     * @param repayTrialAmount
     */
    public void refreshRepayTotalAmount(Integer repayTrialAmount) {
        DeductBillInfoBo deductBillInfoBo = getDeductBillInfoBo();
        if (deductBillInfoBo == null || deductBillInfoBo.getDeductWayEnum() == null || deductBillInfoBo.getDeductWayEnum().getOnline()) {
            // 线上还款
            return;
        }

        // 线下还款，还款总金额以试算结果为准
        setRepayTotalAmount(repayTrialAmount);
    }

    public void refreshRepayResult(RepayResultBo repayResultBo) {
        setRepayResultBo(repayResultBo);
    }
}
