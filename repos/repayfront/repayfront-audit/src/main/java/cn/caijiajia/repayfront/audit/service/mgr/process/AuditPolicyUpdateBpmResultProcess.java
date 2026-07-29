package cn.caijiajia.repayfront.audit.service.mgr.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstarctBizFlowProcess;
import cn.caijiajia.repayfront.audit.dto.mgr.input.BpmAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.service.IMgrAuditPolicyService;
import cn.caijiajia.repayfront.audit.service.mgr.process.dto.AuditPolicyUpdateBpmContext;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditPolicyUpdateBpmLockService;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto.AuditPolicyUpdateBpmLockDto;
import cn.caijiajia.repayfront.middleware.bizflow.AbstractRepayBizFlowProcess;
import cn.caijiajia.repayfront.middleware.bizflow.constants.BizFlowProcessCode;
import cn.caijiajia.repayfront.middleware.bizflow.utils.RepayBizFlowUtils;
import cn.caijiajia.repayfront.middleware.bpm.IBpmClient;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Slf4j
@Component(value = "apuBpmResult")
public class AuditPolicyUpdateBpmResultProcess extends AbstractRepayBizFlowProcess<AuditPolicyUpdateBpmContext> {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IMgrAuditPolicyService mgrAuditPolicyService;

    @Autowired
    private AuditPolicyUpdateBpmLockService auditPolicyUpdateBpmLockService;

    @Autowired
    private IBpmClient bpmClient;

    @Override
    protected ProcessResult dealProcess(AuditPolicyUpdateBpmContext context) {
        Optional<AuditPolicyUpdateBpmLockDto> pair = auditPolicyUpdateBpmLockService.lockInfo();
        if (!pair.isPresent()) {
            LOGGER.warn(null, LogPayLoad.of("还款规则更新锁不存在，更新任务失效", context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo()));
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }

        AuditPolicyUpdateBpmLockDto lockDto = pair.get();
        if (!StringUtils.equals(lockDto.getBizSerial(), context.getBpmSubmitContext().getBizSerial())) {
            LOGGER.warn(null, LogPayLoad.of("还款规则更新锁已被其他任务占用，更新任务失效:" + context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo(), lockDto));
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }

        if (lockDto.getStatus() == AuditStatus.ACCEPTED) {
            mgrAuditPolicyService.bpmUpdateAuditPolicy(BpmAuditPolicyPostInput.builder()
                .policyMain(context.getDbUpdateContext().getPolicyMain())
                .dbPostList(context.getDbUpdateContext().getDbPostList())
                .operator(context.getDbUpdateContext().getOperator())
                .build()
            );
            LOGGER.info(LogPayLoad.of("还款规则更新工单已被通过，更新任务执行成功:" + context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo(), lockDto));
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }

        if (lockDto.getStatus() == AuditStatus.REJECTED) {
            LOGGER.info(LogPayLoad.of("还款规则更新工单已被拒绝，更新任务失效:" + context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo(), lockDto));
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }

        if (lockDto.isExpired()) {
            BpmStatus bpmStatus = bpmClient.auditPolicyUpdateResult(context.getBpmSubmitContext().getBpmOrderNo());
            if (bpmStatus == BpmStatus.STATUS_APPROVED) {
                LOGGER.warn(null, LogPayLoad.of("重新查询工单状态，已被通过，更新任务执行成功:" + bpmStatus + "：" + context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo(), lockDto));
                if (auditPolicyUpdateBpmLockService.updateForBpmStatus(context.getBpmSubmitContext().getBizSerial(), AuditStatus.ACCEPTED)) {
                    mgrAuditPolicyService.bpmUpdateAuditPolicy(BpmAuditPolicyPostInput.builder()
                        .policyMain(context.getDbUpdateContext().getPolicyMain())
                        .dbPostList(context.getDbUpdateContext().getDbPostList())
                        .operator(context.getDbUpdateContext().getOperator())
                        .build()
                    );
                }
                return AbstarctBizFlowProcess.createSuccessProcessResult();
            }
            if (bpmStatus != BpmStatus.STATUS_APPROVING) {
                LOGGER.warn(null, LogPayLoad.of("重新查询工单状态，已到达终态，更新任务执行失败:" + bpmStatus + "：" + context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo(), lockDto));
                auditPolicyUpdateBpmLockService.updateForBpmStatus(context.getBpmSubmitContext().getBizSerial(), AuditStatus.REJECTED);
                return AbstarctBizFlowProcess.createSuccessProcessResult();
            }
            LOGGER.warn(null, LogPayLoad.of("还款规则更新锁已过期，但仍会重试获取BPM结果", context.getBpmSubmitContext().getBizSerial() + " : " + context.getBpmSubmitContext().getBpmOrderNo()));
        }

        return RepayBizFlowUtils.createPausedProcessResultWithContext("BPM工单未审批结束");
    }

    @Override
    protected BizFlowProcessCode processCode() {
        return BizFlowProcessCode.AUDIT_POLICY_BPM_RESULT;
    }
}
