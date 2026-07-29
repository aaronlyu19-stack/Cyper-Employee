package cn.caijiajia.accountingoperation.bo.offlinerepay;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.SplitFactBo;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 *
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class OfflineProcessExt {

    private String custSatus;

    private List<RepayOrderInfo> repayOrderLists;

    private Integer repayAmount;

    private boolean newMatchChargeUpLogSwitch;

    private SplitFactBo splitFactBo;

    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class RepayOrderInfo {
        // 订单号
        private String orderNo;
        // 起息日
        private Date withDrowDate;
        // 订单结清时间
        private Date paidOutDate;
        // 订单状态
        private String loanStatus;
    }
}
