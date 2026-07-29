package cn.caijiajia.channelcore.components.integration.tradeengine;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.*;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.domain.lend.*;
import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.service.contract.ContractConverter;
import cn.caijiajia.channelcore.components.service.credit.CreditConverter;
import cn.caijiajia.channelcore.components.service.lend.LendConverter;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;

import cn.caijiajia.channelcore.components.service.limit.LimitConverter;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.vo.TrialStageOrderVO;
import cn.caijiajia.channelcore.vo.TrialSubOrderVO;
import cn.caijiajia.riskaccountengine.common.req.standard.CreateLimitsReq;
import cn.caijiajia.tradengine.apply.common.bo.LoanAccountBo;
import cn.caijiajia.tradengine.apply.common.req.*;
import cn.caijiajia.tradengine.apply.common.resp.AccountSyncResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyFileResp;
import cn.caijiajia.tradengine.apply.common.resp.ApplyResp;
import cn.caijiajia.tradengine.apply.feignclient.TradengineApplyFeignClient;
import cn.caijiajia.tradengine.lend.common.req.LendAuditSyncReq;
import cn.caijiajia.tradengine.lend.common.req.LendSchemeTrialReq;
import cn.caijiajia.tradengine.lend.common.req.LendSubmitReq;
import cn.caijiajia.tradengine.lend.common.resp.LendAuditSyncResp;
import cn.caijiajia.tradengine.lend.common.resp.LendItemResp;
import cn.caijiajia.tradengine.lend.common.resp.LendSchemeTrialResp;
import cn.caijiajia.tradengine.lend.common.resp.LendSubmitResp;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 交易中心代理类
 * @author xiayu
 */
@Service
@Slf4j
@Setter
public class TradeEngineProxy {

    @Autowired
    private TradengineApplyFeignClient tradengineApplyFeignClient;

    @Autowired
    private LimitConverter limitConverter;

    @Autowired
    private CreditConverter creditConverter;


    @Autowired
    private LendConverter lendConverter;
    @Autowired
    private ContractConverter contractConverter;

    public CreditApplyResp apply(CreditApplyInfoBo creditApplyInfoBo) {
        try {
            ApplyReq applyReq = creditConverter.buildApplyReq(creditApplyInfoBo);
            ApplyResp applyResp = tradengineApplyFeignClient.chanelApply(applyReq);
            return creditConverter.convertApplyResp(applyResp,creditApplyInfoBo);
        } catch (Exception e) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求ac异常", e);
        }
    }

    /**
     *
     * @param fileSyncBO fileSyncBO
     */
    public void chanelFileAsync(FileSyncBO fileSyncBO) {
        try {
            FileSyncReq applyFileReq = creditConverter.buildApplyFileReq(fileSyncBO);
            ApplyFileResp applyResp = tradengineApplyFeignClient.fileSync(applyFileReq);
            Checker.checkTrueThrowSeverException(applyResp != null && StringUtils.isNotBlank(applyResp.getSyncStatus()), ChannelBusinessErrorEnum.SUBMIT_FAIL);
        } catch (Exception e) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求ac异常", e);
        }
    }

    public AccountSyncResp syncAuditResult(CreditApplyInfoBo creditApplyInfoBo, ChannelConfigBo configBo) {
        try {
            AuditSyncReq applyReq = buildAuditSyncReq(creditApplyInfoBo, configBo);
            return tradengineApplyFeignClient.syncAuditResult(applyReq);
        } catch (Exception e) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求ac异常", e);
        }
    }


    public LendApplyResp syncAuditResult(LendApplyInfoBo lendApplyInfoBo) {
        try {
            LendAuditSyncReq auditSyncReq = lendConverter.buildAuditSyncReq(lendApplyInfoBo);
            LendAuditSyncResp lendAuditSyncResp =  tradengineApplyFeignClient.auditSync(auditSyncReq);
            return lendConverter.convertSyncRes(lendAuditSyncResp);
        } catch (Exception e) {
            log.warn("请求ac异常", e);
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求ac异常", e);
        }
    }

    private AuditSyncReq buildAuditSyncReq(CreditApplyInfoBo creditApplyInfoBo, ChannelConfigBo configBo) {
        SyncAuditResultBO syncAuditResultBO = creditApplyInfoBo.getSyncAuditResultBO();
        SubmitStatusEnum applyResultStatus = syncAuditResultBO.getCreditStatus();
        AuditSyncReq auditSyncReq = new AuditSyncReq();
        auditSyncReq.setUid(creditApplyInfoBo.getUid());
        auditSyncReq.setLawId(creditApplyInfoBo.getLawId());
        if (applyResultStatus == SubmitStatusEnum.ACCEPTED) {
            auditSyncReq.setStatus(AuditResultEnum.ACCEPTED.name());
            List<CreateLimitsReq.NodeInfoReq> nodeInfoReqs = syncAuditResultBO.getAccountBalanceDetailList().stream().map(e -> limitConverter.convertAccountBalanceDetail(e, syncAuditResultBO, configBo.getAssetType())).collect(Collectors.toList());
            List<LoanAccountBo> loanAccountBos = syncAuditResultBO.getAccountBalanceDetailList().stream().map(e -> limitConverter.convertLoanAccountBos(e, syncAuditResultBO, configBo.getAssetId())).collect(Collectors.toList());
            auditSyncReq.setNodeInfoReqs(nodeInfoReqs);
            auditSyncReq.setProductCdList(loanAccountBos);
        } else if (applyResultStatus == SubmitStatusEnum.DENIED){
            auditSyncReq.setStatus(AuditResultEnum.DENIED.name());
            auditSyncReq.setErrCode(auditSyncReq.getErrCode());
            auditSyncReq.setReason(auditSyncReq.getReason());
        }
        return auditSyncReq;
    }







    public LendApplyResp lendApply(LendApplyInfoBo lendApplyInfoBo, ChannelConfigBo configBo) {
        try {
            LendSubmitReq lendSubmitReq = lendConverter.buildApplyReq(lendApplyInfoBo);
            LendSubmitResp lendSubmitResp = tradengineApplyFeignClient.lendSubmit(lendSubmitReq);
            LendApplyResp lendApplyResp = lendConverter.convertApplyResp(lendSubmitResp);
            if (LendSubmitStatusEnum.needRetry(lendApplyResp.getLendSubmitStatusEnum())) {
                // 重试抛出异常
                throw Checker.newSeverException(ChannelBusinessErrorEnum.LEND_SUBMIT_RETRY);
            }
            return lendApplyResp;
        } catch (Exception e) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求LE异常", e);
        }
    }

    public LendApplyResp queryLendApplyResult(LendApplyInfoBo lendApplyInfoBo) {
        try {
            LendSubmitResp lendResult = tradengineApplyFeignClient.getLendResult(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getOrderNo());

            LendApplyResp lendApplyResp = lendConverter.convertApplyResp(lendResult);
            if (lendApplyResp.getLendSubmitStatusEnum() == LendSubmitStatusEnum.LENDING) {
                // 重试抛出异常
                throw Checker.newSeverException(ChannelBusinessErrorEnum.LEND_SUBMIT_RETRY);
            }
            return lendApplyResp;
        } catch (Exception e) {
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "请求LE异常");
        }
    }

    public StageOrderBO queryLendPlan(LendPlanInfoBo lendPlanInfoBo) {
        LendItemResp planList = tradengineApplyFeignClient.getPlanList(lendPlanInfoBo.getUid(), lendPlanInfoBo.getOrderNo());
        return lendConverter.convertQueryLendPlanResp(planList,lendPlanInfoBo);
    }

    public void accountAdjustApply(AccountAdjustBO accountAdjustBO) {
        try {
            ApplyAuthReq applyAuthReq = creditConverter.getApplyAuthReq(accountAdjustBO);
            tradengineApplyFeignClient.accountAdjustApply(applyAuthReq);
        } catch (Exception e) {
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, "额度请求异常");
        }
    }



    public void supplement(CreditSupplementInfoBo creditSupplementInfoBo) {
        try {
            CustomerSupplementReq customerSupplementReq = creditConverter.convertCustomerSupplementReq(creditSupplementInfoBo);
            tradengineApplyFeignClient.customerSupplement(customerSupplementReq);
        } catch (Exception e) {
            log.info("补充信息异常", e);
            Checker.throwSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, e.getMessage());
        }
    }

    public TrialStageOrderVO lendTrial(LendTrialBo lendTrialBo) {
        try {
            LendSchemeTrialReq trialReq = TradeEngineMapper.INSTANCE.convert(lendTrialBo);
            LendSchemeTrialResp trialResp = tradengineApplyFeignClient.trial(trialReq);
            TrialStageOrderVO trialStageOrderVO = TradeEngineMapper.INSTANCE.convertTrialStageOrderVO(trialResp);
            trialStageOrderVO.setTrialStagePlanVOList(TradeEngineMapper.INSTANCE.convertTrialStagePlanVO(trialResp.getTermList()));
            trialStageOrderVO.setTotalTerm(lendTrialBo.getStage());
            if(CollectionUtils.isNotEmpty(trialResp.getSubLoanTrialList())) {
                List<TrialSubOrderVO> trialSubOrderVOList = trialResp.getSubLoanTrialList().stream().map(it -> {
                    TrialSubOrderVO trialSubOrderVO = new TrialSubOrderVO();
                    trialSubOrderVO.setSubStageOrderInfo(TradeEngineMapper.INSTANCE.convertTrialSubOrderVO(it));
                    trialSubOrderVO.setTrialStagePlanVOList(TradeEngineMapper.INSTANCE.convertSubPlan(it.getSubTermTrials()));
                    return trialSubOrderVO;
                }).collect(Collectors.toList());
                trialStageOrderVO.setTrialSubOrderVOList(trialSubOrderVOList);
            }
            return trialStageOrderVO;
        } catch (Exception e) {
            log.info("lendTrial error.", e);
            throw Checker.newSeverException(ChannelBusinessErrorEnum.SERVICE_ERROR, e.getMessage());
        }
    }
}
