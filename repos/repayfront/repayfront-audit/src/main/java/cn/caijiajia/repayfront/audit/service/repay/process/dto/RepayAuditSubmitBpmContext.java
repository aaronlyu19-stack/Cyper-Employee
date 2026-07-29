package cn.caijiajia.repayfront.audit.service.repay.process.dto;

import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Data
public class RepayAuditSubmitBpmContext {

    @Valid
    @NotNull(message = "repayPolicyUserInfo 不能为空")
    private ArticleMatchInfo articleMatchInfo;

    @Valid
    @NotNull(message = "repayPolicyUserInfo 不能为空")
    private RepayPolicyUserInfo repayPolicyUserInfo;

    @NotNull(message = "repayPolicyUserInfo 不能为空")
    private BpmSubmitContext bpmSubmitContext;

    @NotNull(message = "auditSubmitTime 不能为空")
    private Date auditSubmitTime;

    private Date autoDealTime;

    private AuditStatus auditStatus;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BpmSubmitContext {

        /**
         * 不需要人工审批时，此项为空
         */
        private BpmSimpleForm bpmSimpleForm;

        private String bpmOrderNo;

        private String auditSubmitNo;
    }
}
