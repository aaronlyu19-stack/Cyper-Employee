package cn.caijiajia.repayengine.domain.bo.adjustment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HeavyAssetAdjustmentBo {

    /**
     * uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 账户号
     */
    private String accountNo;

    /**
     * 调额金额
     */
    private Integer amount;

    /**
     * 还款单流水号
     */
    private String repaymentBillNo;

    /**
     * 还款申请
     */
    private String repayApplyNo;

    /**
     * 扣款单流水号
     */
    private String deductBillNo;

    /**
     * 此处的 businessType 更准确的说应该是额度账户类型，区别于订单的 businessType
     */
    private String businessType;

    /**
     * 流水号
     */
    private String transSerial;

    /**
     * 获取扩展域信息
     */
    public String obtainTransSerial() {
        return deductBillNo + "_" + orderNo;
    }

}
