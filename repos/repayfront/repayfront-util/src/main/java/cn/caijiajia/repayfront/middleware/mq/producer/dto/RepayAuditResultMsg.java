package cn.caijiajia.repayfront.middleware.mq.producer.dto;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.repository.auditrecord.constants.ApproverType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditBizType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 该消息主要用于对客短信
 *
 * @author liMingLiang
 * @date 2020/3/12
 */
@Data
public class RepayAuditResultMsg {

    /**
     * 消息中心需指定的trigger，固定值
     */
    @NotBlank(message = "trigger 不能为空")
    private String trigger = "repayfront.repayAuditResult";

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 还款类型
     */
    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    /**
     * 需要审批的还款成分单号
     */
    @NotBlank(message = "repayElementNo 不能为空")
    private String repayElementNo;

    /**
     * 需进行审核的业务类型
     */
    @NotNull(message = "auditBizType 不能为空")
    private AuditBizType auditBizType;

    /**
     * 审批状态
     */
    @NotNull(message = "auditStatus 不能为空")
    private AuditStatus auditStatus;

    /**
     * 批准人类型
     */
    @NotNull(message = "approverType 不能为空")
    private ApproverType approverType;

    /**
     * 原始借款金额字符串「单位：元」
     */
    @NotBlank(message = "amountStr 不能为空")
    private String amountStr;

    /**
     * 还款审核提交日期「yyyy年MM月dd日」
     */
    @NotBlank(message = "auditSubmitDateStr 不能为空")
    private String auditSubmitDateStr;

    /**
     * 规则匹配备注
     */
    @NotNull(message = "comment 不能为空")
    private String comment;

    /**
     * 订单渠道
     */
    private String channel;
}
