package cn.caijiajia.repayfront.audit.service.mgr.process.dto;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Data
public class AuditPolicyUpdateBpmContext {

    private DbUpdateContext dbUpdateContext;

    private BpmSubmitContext bpmSubmitContext;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BpmSubmitContext {

        private BpmSimpleForm bpmSimpleForm;

        private String bpmOrderNo;

        private String bizSerial;

        private String uid;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DbUpdateContext {

        private AuditPolicyMain policyMain;

        private List<AuditPolicyArticleDbPost> dbPostList;

        private String operator;
    }
}
