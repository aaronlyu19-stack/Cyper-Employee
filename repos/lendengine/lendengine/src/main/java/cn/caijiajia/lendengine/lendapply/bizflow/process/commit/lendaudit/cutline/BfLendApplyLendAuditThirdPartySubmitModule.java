package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline;

import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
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
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * 断直连数禾风控审核提交节点
 *
 * @author 付晓飞
 * @date 2022/11/21 5:42 下午
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_THIRD_PARTY_SUBMIT)
public class BfLendApplyLendAuditThirdPartySubmitModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private LendApplyCutLineAuditCommonService lendApplyCutLineAuditCommonService;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        // 1. 构建数据
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.fetchTime().setDoLendAuditTime(Date.from(Instant.now()));
        LendApplyBo.CutLineInfo cutLineInfo = lendApplyBo.fetchCutLineInfo();
        cutLineInfo.setCutLineLendBizSerial(IDUtils.genId());
        CipherRequest loanAuditDto = lendApplyCutLineAuditCommonService.buildFundLoanAuditReq(input, lendApplyBo);

        // 3. 提交审核
        LeLoanAuditResp leLoanAuditResp = loanMapService.cutLineFocusLendAuditThird(() -> loanAuditSubmitV2(loanAuditDto, lendApplyBo), input.getUid(), input.getBizSerial());
        lendApplyBo.setLendResultReason(leLoanAuditResp.getLoanAuditResp().getRefuseReason());

        // 4. 更新数据(插入断直连资方的lend_record数据)
        lendApplyCutLineAuditCommonService.updateCacheForResult(input, leLoanAuditResp, LendBizCacheEnum.LEND_AUDIT_THIRD_PARTY_RESULT);
        LoanAuditResp loanAuditResp = leLoanAuditResp.getLoanAuditResp();
        LendRecord lendRecord = buildLendRecord(input, lendApplyBo);
        facadeLendApplySpecialRepository.saveLendDataAfterLoanAudit(input, lendRecord, auditEnum().getAuditingDes());

        // 5. 监控消息
        facadeMonitorProducer.sendAuditResultMonitorMsg(input, lendApplyBo, loanAuditResp);
        // 6. 更新数据
        lendApplyBo.fetchLoanAudit().setAuditStatus(auditEnum(), loanAuditResp.getLoanAuditStatus());
        lendApplyBo.fetchLoanAudit().setReLoanAuditSubmitV2(false);
        lendApplyBo.updateLendResultReason(loanAuditResp.getRefuseReason());
        // 7. 返回
        return createSuccessProcessResult();
    }


    public LeLoanAuditResp loanAuditSubmitV2(CipherRequest request, LendApplyBo lendApplyBo) {
        try {
            Map<String, Object> auditResult = bankGatewayProxyService.lend(request);
            return lendApplyCutLineAuditCommonService.resolveFundAuditResult(auditResult);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("资方风控审核提交失败", lendApplyBo.getStageOrderNo()));
            return LeLoanAuditResp.failNew();
        }
    }

    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.LEND_AUDIT_THIRD_PARTY_RESULT;
    }

    public LoanAuditEnum auditEnum() {
        return LoanAuditEnum.CUT_LINE_FUND_AUDIT;
    }

    public LendRecord buildLendRecord(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendRecord lendRecord = LendApplyRepositoryBuilder.buildLendRecordCutLine(input, lendApplyBo, lendApplyBo.getCutLineInfo().getCutLineBank(), lendApplyBo.getCutLineInfo().getCutLineAssetId());
        return lendRecord;
    }

}
