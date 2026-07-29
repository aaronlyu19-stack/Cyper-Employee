package cn.caijiajia.repayfront.audit.service;

import cn.caijiajia.repayfront.audit.dto.mgr.input.BpmAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.mgr.input.MgrAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyDetailDefinitionGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyListGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyMainGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyPostOutput;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
public interface IMgrAuditPolicyService {

    MgrAuditPolicyMainGetOutput fetchAuditPolicyMain();

    MgrAuditPolicyListGetOutput fetchAuditPolicyList();

    MgrAuditPolicyDetailDefinitionGetOutput fetchAuditPolicyDefinition();

    MgrAuditPolicyPostOutput mgrUpdateAuditPolicy(MgrAuditPolicyPostInput input);

    MgrAuditPolicyPostOutput bpmUpdateAuditPolicy(BpmAuditPolicyPostInput input);
}
