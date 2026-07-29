package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.constant.ApprovalProcessKeyEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.trade.common.bpm.constant.TaskStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Setter
@Getter
public class ApprovalProcessInfoBo {

    /**
     * 是否需要审批
     */
    private Boolean needApproval;

    /**
     * 审批流key
     */
    private ApprovalProcessKeyEnum approvalProcessKeyEnum;

    /**
     * 审批流标题
     */
    private String approvalProcessTitle;

    /**
     * bpm 表单请求参数
     */
    private ApprovalProcessBizData approvalProcessBizData;

    /**
     * bpm orderNo
     */
    private String orderNo;

    /**
     * 审批结果
     */
    private TaskStatusEnum taskStatusEnum;

    @Setter
    @Getter
    public static class ApprovalProcessBizData {

        /**
         * 交易类型
         */
        private TransType transTypeEnum;

        /**
         * 单据编号，bizSerial
         */
        private String bpmNo;

        /**
         * 申请人
         */
        private String applicant;

        /**
         * 申请日期
         */
        private Date applicantDate;

        /**
         * 审批主体
         */
        private String approvalSubject;

        /**
         * 每刻编号
         */
        private String oracleBillNo;

        /**
         * 收款人姓名
         */
        private String payeeName;

        /**
         * 收款人卡号
         */
        private String payeeCardNo;

        /**
         * 金额：单位-元
         */
        private BigDecimal payeeAmount;

        /**
         * 付款备注
         */
        private String remark;

        /**
         * 触发原因
         */
        private String cfyy;

        /**
         * 实际申请人
         */
        private String sjsqr;

        /**
         * 实际申请部门
         */
        private String sjsqbm;

        /**
         * 付款账户
         */
        private String fkzh;
    }

    public static boolean isFinalStatus(String status) {
        if (TaskStatusEnum.STATUS_APPROVED.name().equals(status)
                || TaskStatusEnum.STATUS_REJECTED.name().equals(status)) {
            return true;
        }
        return false;
    }
}
