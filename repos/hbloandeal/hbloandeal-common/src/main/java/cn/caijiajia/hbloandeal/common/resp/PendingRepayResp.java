package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.ButtonVo;
import cn.caijiajia.hbloandeal.common.bo.TagVo;
import lombok.*;

import java.util.List;

/**
 * 我的待还返回
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepayResp {

    private List<PendingRepayOrder> pendingRepayOrderList;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingRepayOrder {

        /**订单号*/
        private String orderNo;

        /**订单状态*/
        private String orderStatus;

        /**订单业务类型*/
        private String businessType;

        /**订单业务类型描述*/
        private String businessDesc;

        /**交易日期*/
        private String transDate;

        /**标签*/
        private TagVo tagVo;

        /**订单描述*/
        private String orderDesp;

        /**借款金额*/
        private String amountStr;

        /**订单提示*/
        private String remindInfo;

        /**还款按钮*/
        private ButtonVo buttonVo;

        /***/
        private Integer days;

        private boolean gray;

        /**还款中金额描述*/
        private String repayingAmountDesc;
    }
}
