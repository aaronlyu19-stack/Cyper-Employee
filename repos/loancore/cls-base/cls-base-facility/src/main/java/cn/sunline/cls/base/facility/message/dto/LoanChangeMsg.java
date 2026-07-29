package cn.sunline.cls.base.facility.message.dto;

import cn.sunline.common.enums.Indicator;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 借据变更消息包含事件（退汇、出让打标、出让结清、调账、订单重建、逾期变更）
 *
 * @author zfl
 * @date 2025/5/15 10:16
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoanChangeMsg {

    /**
     * 事件
     */
    private LoanChangeMsgEvent event;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;

    /**
     * 交易时间
     */
    private Date tradeAt;

    /**
     * 个性化信息
     */
    private ExtraInfo extraInfo;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ExtraInfo {

        /*************************  出让个性化字段 ******************************/
        //出让方
        private String soldTo;

        /*************************  重建订单个性化字段 ******************************/
        //重建前流水号
        private String rebuildBillNo;

        /*************************  逾期变更个性化字段 ******************************/
        // 逾期变更前逾期状态
        private String preOverdueStage;
        // 逾期变更后逾期状态
        private String postOverdueStage;
        // 逾期天数
        private Integer overdueDays;

        /*************************  调账个性化字段 ******************************/
        // 调账后订单是否结清
        private Indicator loanPayOff;
        // 调账总金额
        private Integer adjustAmount;
        // 调账分期信息
        private List<TermDetail> termDetails;


        @Getter
        @Setter
        @AllArgsConstructor
        @NoArgsConstructor
        public static class TermDetail {
            private Integer termNo;

            //应还本金 （前值）
            private Integer preSchdTotalPrin;

            //应还利息 （前值）
            private Integer preSchdTotalInt;

            //应还担保费 （前值）
            private Integer preSchdTotalGuarFee;

            //应还罚息 （前值）
            private Integer preSchdTotalPen;

            //应还提前结清手续费 （前值）
            private Integer preSchdTotalPreFee;

            //应还总额 （前值）
            private Integer preSchdTotalAmount;

            //本金调整金额
            private Integer adjPrinAdjust;

            //利息调整金额
            private Integer adjIntAdjust;

            //担保费调整金额
            private Integer adjGuarFeeAdjust;

            // 罚息调整金额
            private Integer adjPenAdjust;

            // 罚息调整金额
            private Integer adjPreFeeAdjust;

            //调整总金额
            private Integer adjAmtAdjust;

            // 调账后分期是否结清
            private Indicator postTermPayOff;
        }

    }
}
