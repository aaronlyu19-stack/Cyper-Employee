package cn.caijiajia.hbloandeal.common.resp.enjoypay;

import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 还享花 还款提交查询
 *
 * @author wangtingting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreRepaySubmitResp {

    /**
     * 账单金额信息
     */
    List<BillAmountExtItem> billAmountExtItemList;

    /**
     * 还款金额
     */
    Integer repayAmount;

    /**
     * 还款金额字串
     */
    String repayAmountStr;

    /**
     * 溢缴款
     */
    OverPayment overPayment;

    /**
     * 微信还款方式
     */
    WechatPayMethod wechatPayMethod;

    /**
     * 还款账期列表
     */
    List<String> billCycleList;

    /**
     * 弹框信息
     */
    private PopInfo popInfo;

    /**
     * 需要客服审核的还款账期列表
     */
    private List<String> manualAuditBillCycleList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OverPayment {
        /**
         * 是否默认选中
         */
        boolean defaultSelected;
        /**
         * 溢缴款金额
         */
        Integer overPaymentAmount;
        /**
         * 溢缴款描述
         */
        String overPaymentDesc;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WechatPayMethod {

        /** */
        String subject;

        /** */
        String outTradeNo;

        /** */
        String passbackParams;

        /**
         * 支付方式
         */
        String thirdPayType = "WeChat";

        /** */
        String body;

        /**
         * 业务code
         */
        String bizCode;

        /**
         * 客户端地址
         */
        String clientIp;

        /**
         * 业务流水号
         */
        String bizSerial;

        /**
         * 交易明细
         */
        String transDetail;
    }
}

