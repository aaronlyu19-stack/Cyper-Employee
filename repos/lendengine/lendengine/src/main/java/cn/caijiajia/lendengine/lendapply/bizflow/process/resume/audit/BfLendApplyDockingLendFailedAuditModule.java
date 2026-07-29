package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.audit;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.constants.LendDescPrefixEnum;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendapply.service.risk.dto.LeLendReAuditResp;
import cn.caijiajia.lendengine.lendapply.service.risk.dto.LendReAuditParamDto;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskbizcore.common.req.lend.LendReauditReq;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.util.LendDescUtils.wrapPrefix;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DOCKING_LEND_FAILED_AUDIT)
public class BfLendApplyDockingLendFailedAuditModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private RiskBizCoreService riskBizCoreService;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private LendEngineLogSupport support;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SECOND_LOAN_AUDIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();
        LendApplyBo.BankRoute.RouteBankInfo currentRouteBankInfo = bankRoute.getBankInfo();

        LendReauditReq req = buildReq(input, lendApplyBo, lendRecordDataBo, account, currentRouteBankInfo);
        Map<String, String> bizData = Maps.newHashMap();
        bizData.put("lendRecordId", req.getSerialNo());
        FlowTraceContextThreadLocal.addBizData(bizData);
        LeLendReAuditResp auditResp = riskBizCoreService.lendReAudit(req);

        if (!auditResp.getStatus().fetchVal().isPresent()) {
            LELog.warn(log, null, () -> LogPayLoadInvoke.of("二次风控/lend/reAudit接口响应状态未能识别", req, auditResp));
            return createPausedProcessResult("二次风控/lend/reAudit接口响应异常");
        }

        lendApplyBo.updateLendResultReason(calcReAuditResultDesc(auditResp));
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LEND_FAILED_AUDIT_RESULT, auditResp.getStatus().fetchVal()
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.ENUM_CONVERT_EXCEPTION)));
        //log
        support.saveReAudit(lendRecordDataBo.getBizSerial(), "二次风控结果:".concat(auditResp.getStatus().getDesc()), auditResp);
        return createSuccessProcessResult();
    }

    private String calcReAuditResultDesc(LeLendReAuditResp auditResp) {
        StringBuilder builder = new StringBuilder();
        builder.append(wrapPrefix(LendDescPrefixEnum.AUDIT_AFTER_DOCKING_FAILED)).append(auditResp.getStatus().getDesc());
        if (StringUtils.isNotBlank(auditResp.getRefuseReason())) {
            builder.append(":").append(auditResp.getRefuseReason());
        }
        return builder.toString();
    }

    private LendReauditReq buildReq(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendApplyBo.LendRecordDataBo lendRecordDataBo, LendApplyBo.Account account, LendApplyBo.BankRoute.RouteBankInfo currentRouteBankInfo) {
        LendReauditReq req = LendReauditReq.builder()
                .serialNo(lendRecordDataBo.getBizSerial())
                .orderNo(lendApplyBo.getStageOrderNo())
                .uid(input.getUid())
                .businessType(EnumUtils.safetyConvert(BusinessTypeEnum.class, account.getAccountType()).name())
                .product(EnumUtils.convertToString(account.getProduct()))
                .amount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .requestChannel(LendSourceService.transferToAlias(input.getLendSource()))
                .build();
        FundConfigBasicConfig basicConfig = fundConfigService.getBasicConfig(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
        List<LendRecord> lendRecordList = facadeLendApplySpecialRepository.fetchLendRecordFailedAfterSwitchBank(lendApplyBo, Boolean.TRUE);
        assembleLendParams(req, lendRecordList, basicConfig);
        assembleCurrentBank(req, lendApplyBo.fetchBankRoute().getBankInfo());
        return req;
    }

    private void assembleLendParams(LendReauditReq req, List<LendRecord> lendRecordList, FundConfigBasicConfig basicConfig) {
        LendReAuditParamDto paramDto = new LendReAuditParamDto();
        assembleLendParams(paramDto, lendRecordList);
        paramDto.setGuaranteeCompany(basicConfig == null ? null : basicConfig.getPartnerBasicConfigModule().getGuaranteeCompany());
        req.setLendParams(JSON.parseObject(JSON.toJSONString(paramDto)));
    }

    private void assembleLendParams(LendReAuditParamDto paramDto, List<LendRecord> lendRecordList) {
        for (LendRecord lendRecord : lendRecordList) {
            LendReAuditParamDto.FailAssetBank failAssetBank = buildFromLendRecord(lendRecord, LendApplyEntranceBuilder.restoreLendApplyBo(lendRecord.getLendSnapshot()));
            paramDto.addFailAsset(failAssetBank);
        }
    }

    private void assembleCurrentBank(LendReauditReq req, LendApplyBo.BankRoute.RouteBankInfo bankInfo) {
        req.setCurrentBank(bankInfo.getBank());
        req.setCurrentAssetId(bankInfo.getAssetId());
    }

    private LendReAuditParamDto.FailAssetBank buildFromLendRecord(LendRecord lendRecord, LendApplyBo lendApplyBo) {
        LendReAuditParamDto.FailAssetBank failAssetBank = new LendReAuditParamDto.FailAssetBank();
        failAssetBank.setAssetBank(lendRecord.getAssetBank());
        failAssetBank.setFailMsg(StringUtils.trimToEmpty(lendApplyBo.fetchLendRecordDataBo().fetchDockingResult().getRawReason()));
        return failAssetBank;
    }
}
