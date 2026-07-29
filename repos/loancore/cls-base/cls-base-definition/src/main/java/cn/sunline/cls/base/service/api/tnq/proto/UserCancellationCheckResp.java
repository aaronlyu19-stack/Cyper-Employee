package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 用户注销校验响应对象
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class UserCancellationCheckResp extends RespInfo {

    /**
     * 是否可注销
     */
    private boolean cancelable;

    /**
     * 在贷订单明细列表
     * 如果无在贷订单，则为空列表（非null）
     */
    private List<ActiveLoanDetail> activeLoanDetails;

    /**
     * 待返现订单列表
     * 如果无待返现订单，则为空列表（非null）
     */
    private List<RebateLoan> rebateLoans;

    /**
     * 在贷订单明细
     */
    @Getter
    @Setter
    public static class ActiveLoanDetail {
        /**
         * 订单号
         */
        private String billNo;

        /**
         * 资金包code
         */
        private String assetId;

        /**
         * 剩余待还总金额
         */
        private int unpaidAmount;

    }

    /**
     * 待返现订单信息
     */
    @Getter
    @Setter
    public static class RebateLoan {
        /**
         * 订单号
         */
        private String billNo;

        /**
         * 待返现金额
         */
        private int leftRebateAmt;
    }
}
