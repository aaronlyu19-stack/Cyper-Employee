package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRepositoryBuilder;
import cn.caijiajia.lendengine.lendapply.service.cutline.LendApplyCutLineAuditCommonService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.safetyrpc.client.CutLineLoanAuditClient;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditTypeEnum;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.riskbizcore.common.constant.ExecuteModeEnum;
import cn.caijiajia.riskbizcore.common.req.LoanAuditReq;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Date;

/**
 * 断直连数禾风控审核提交节点
 *
 * @author 付晓飞
 * @date 2022/11/21 5:42 下午
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_INNER_SUBMIT)
public class BfLendApplyLendAuditInnerSubmitModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private CutLineLoanAuditClient cutLineLoanAuditClient;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private LendApplyCutLineAuditCommonService lendApplyCutLineAuditCommonService;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        // 1. 构建数据
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.fetchTime().setDoLendAuditTime(Date.from(Instant.now()));
        CardBo lendCardBo = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        LoanAuditTypeEnum loanAuditTypeEnum = calcLoanAuditTypeEnum(lendApplyBo);
        LoanAuditReq loanAuditDto = lendApplyCutLineAuditCommonService.buildInnerLoanAuditReq(input, lendApplyBo, lendCardBo, userInfo, ExecuteModeEnum.NORMAL);

        // 2. 发送消息
        sendLendStepMonitorMsg(input, lendApplyBo, lendCardBo, userInfo, loanAuditTypeEnum);
        // 3. 提交审核
        LeLoanAuditResp leLoanAuditResp = loanMapService.cutLineLendAuditFirst(() -> loanAuditSubmitV2(loanAuditDto), input.getUid(), input.getBizSerial());
        lendApplyBo.setLendResultReason(leLoanAuditResp.getLoanAuditResp().getRefuseReason());
        // 4. 更新数据
        lendApplyCutLineAuditCommonService.updateCacheForResult(input, leLoanAuditResp, LendBizCacheEnum.LEND_AUDIT_INNER_RESULT);
        LoanAuditResp loanAuditResp = leLoanAuditResp.getLoanAuditResp();
        LendRecord lendRecord = LendApplyRepositoryBuilder.buildLendRecord(input, lendApplyBo);
        facadeLendApplySpecialRepository.saveLendDataAfterLoanAudit(input, lendRecord, LoanAuditEnum.CUT_LINE_INNER_AUDIT.getAuditingDes());

        // 5. 监控消息
        facadeMonitorProducer.sendLendConfirmMsg(input, lendApplyBo);
        sendAuditingMsgIfAuditing(input, lendApplyBo, loanAuditResp);
        // 6. 更新数据
        lendApplyBo.fetchLoanAudit().setAuditStatus(LoanAuditEnum.CUT_LINE_INNER_AUDIT, loanAuditResp.getLoanAuditStatus());
        lendApplyBo.fetchLoanAudit().setReLoanAuditSubmitV2(false);
        lendApplyBo.updateLendResultReason(loanAuditResp.getRefuseReason());
        // 7. 返回
        return createSuccessProcessResult();
    }

    private void sendAuditingMsgIfAuditing(LendApplyCommitInput input, LendApplyBo lendApplyBo, LoanAuditResp loanAuditResp) {
        if (loanAuditResp.getLoanAuditStatus() != LoanAuditStatusEnum.AUDIT) {
            return;
        }
        if (BooleanUtils.isTrue(lendApplyBo.getPollingHold())) {
            return;
        }
        CardBo lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        lendengineProducer.sendLoanAuditingMsg(lendApplyCutLineAuditCommonService.buildLoanAuditMsg(lendApplyBo, input, lendCard));
    }

    private void sendLendStepMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo, LoanAuditTypeEnum loanAuditTypeEnum) {
        try {
            facadeMonitorProducer.sendLendStepMonitorMsg(MonitorStepEnum.LOAN_AUDIT, lendApplyCutLineAuditCommonService.buildLendStepMonitorMsg(input, lendApplyBo, lendCardBo, userInfo, loanAuditTypeEnum));
        } catch (Exception e) {
            LELog.warn(log, e, () -> "发送调用风控审核监控消息异常");
        }
    }

    protected LoanAuditTypeEnum calcLoanAuditTypeEnum(LendApplyBo lendApplyBo) {
        BizTypeCode bizTypeCode = lendApplyBo.fetchAccount().getBizType();
        if (bizTypeCode == BizTypeCode.FLASH_PAY) {
            return LoanAuditTypeEnum.QUICK_SYNC;
        }
        return LoanAuditTypeEnum.ASYNC;
    }

    public LeLoanAuditResp loanAuditSubmitV2(LoanAuditReq loanAuditReq) {
        try {
            return cutLineLoanAuditClient.loanAuditInnerSubmit(loanAuditReq, true);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("数禾风控审核提交失败", loanAuditReq));
            return LeLoanAuditResp.failNew();
        }
    }

}
