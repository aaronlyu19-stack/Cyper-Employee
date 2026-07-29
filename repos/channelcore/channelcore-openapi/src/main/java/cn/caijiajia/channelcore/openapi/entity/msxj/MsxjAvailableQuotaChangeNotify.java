package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 调额调价回调通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MsxjAvailableQuotaChangeNotify implements Serializable {

    private static final long serialVersionUID = 3506895437365316477L;
    /**
     * 变更原因
     */
    private String changeReason;
    /**
     * 提现流水号
     */
    private String loanNo;
    /**
     * 传入的申请单号
     */
    private String applyNo;
    /**
     * 资金方申请编号
     */
    private String partnerApplyNo;
    /**
     * 资方提现流水
     */
    private String partnerLoanNo;
    /**
     * 通知类型
     * 001 额度变更（合同级） 002 利率变更合同级）003 关户合同级）004 冻结账户合同级）005 解冻合同
     */
    private String noticeType;
    /**
     * 变更信息
     */
    private ChangeNotice changeMsg;
    /**
     * 用户标识
     */
    private String uniqueId;


    /**
     * 变更信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangeNotice implements Serializable {
        private static final long serialVersionUID = -531398859179978473L;
        /**
         * 原额度
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer creditLimitOld;
        /**
         * 剩余额度
         */
        private BigDecimal remainAmtOld;
        /**
         * 新额度
         */
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer creditLimit;
        /**
         * 新剩余额度
         */
        private BigDecimal remainAmt;
        /**
         * 旧利率
         */
        private BigDecimal intRateOld;
        /**
         * 新利率
         */
        private BigDecimal intRate;
        /**
         * 截止日期
         */
        private String timeLimit;

    }
}
