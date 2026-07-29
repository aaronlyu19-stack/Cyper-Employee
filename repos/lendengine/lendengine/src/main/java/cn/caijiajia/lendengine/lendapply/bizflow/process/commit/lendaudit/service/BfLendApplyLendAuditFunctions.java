package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.loanaudit.LoanAuditExtendElementEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.loanaudit.LoanAuditExtendTeFlagElementResolver;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendAuditResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.FacadeMonitorProducer;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BfLendApplyLendAuditFunctions {

    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    protected FacadeMonitorProducer facadeMonitorProducer;

    @Autowired
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    private LoanAuditExtendTeFlagElementResolver loanAuditExtendTeFlagElementResolver;

    @Autowired
    private LoanAuditClient loanAuditClient;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    @Qualifier("asyncThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private Configs leConfigs;

    public void updateLoanAuditResultByMsgReceived(LendApplyCommitInput input, LendApplyBo.LoanAudit loanAudit) {
        Optional<LendAuditResultMsgResp> lendAuditResultMsgRespOptional = lendBizCacheProxyService.lendAuditResultMsgResp(input.getBizSerial(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_CACHE);
        lendAuditResultMsgRespOptional.filter(item -> BooleanUtils.isNotTrue(item.getResolved())).ifPresent(lendAuditResultMsgResp -> {
            loanAuditExtendTeFlagElementResolver.assembleExtendContext(lendAuditResultMsgResp.getExtendResult(), loanAudit.fetchExtendResult());
            loanAudit.setLoanAuditStatus(EnumUtils.getIfPresent(LoanAuditStatusEnum.class, lendAuditResultMsgResp.getLoanAuditStatus()).orElseGet(() -> {
                LELog.warn(log, null, () -> LogPayLoad.of("风控结果消息字段解析出现异常", lendAuditResultMsgResp));
                return null;
            }));
            loanAudit.setAuditSubmitFailed(lendAuditResultMsgResp.getAuditSubmitFailed());
            loanAudit.setMsgValid(Boolean.TRUE);
            // 更新降额通过标识和目标金额
            Map<String, Object> extendInfo = MapUtils.getMap(lendAuditResultMsgResp.getExtendResult(), "extendInfo");
            loanAudit.setReduceLend(BooleanUtils.toBooleanObject(MapUtils.getInteger(extendInfo, LoanAuditExtendElementEnum.PASS_REDUCE_LEND.getKey())));
            loanAudit.setLendAmountAfterReduce(MapUtils.getInteger(extendInfo, LoanAuditExtendElementEnum.PASS_REDUCE_LIMIT.getKey()));
            loanAudit.setApiRejectHlOwner(MapUtils.getString(extendInfo, LoanAuditExtendElementEnum.API_REJECT_HL_OWNER.getKey()));
            lendAuditResultMsgResp.setResolved(Boolean.TRUE);
        });
    }

    public void updateLoanAuditResultByMsgReceived(LendApplyCommitInput input, LendApplyBo lendApplyBo, LendBizCacheEnum lendBizCacheEnum, LoanAuditEnum loanAuditEnum) {
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        Optional<LendAuditResultMsgResp> lendAuditResultMsgRespOptional = lendBizCacheProxyService.lendAuditResultMsgResp(input.getBizSerial(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_CACHE, lendBizCacheEnum);
        lendAuditResultMsgRespOptional.filter(item -> BooleanUtils.isNotTrue(item.getResolved())).ifPresent(lendAuditResultMsgResp -> {
            loanAuditExtendTeFlagElementResolver.assembleExtendContext(lendAuditResultMsgResp.getExtendResult(), loanAudit.fetchExtendResult());
            loanAudit.setAuditStatus(loanAuditEnum, EnumUtils.getIfPresent(LoanAuditStatusEnum.class, lendAuditResultMsgResp.getLoanAuditStatus()).orElseGet(() -> {
                LELog.warn(log, null, () -> LogPayLoad.of("风控结果消息字段解析出现异常", lendAuditResultMsgResp));
                return null;
            }));
            loanAudit.setAuditSubmitFailed(lendAuditResultMsgResp.getAuditSubmitFailed());
            loanAudit.setMsgValid(Boolean.TRUE);
            lendApplyBo.fetchCutLineInfo().setCutLineCreditParam(lendAuditResultMsgResp.getCutLineCreditParam());
            lendAuditResultMsgResp.setResolved(Boolean.TRUE);
        });
    }

    public void updateLoanAuditExtendFromRealRisk(String stageOrderNo, LendApplyBo.LoanAudit loanAudit) {
        Map<String, Object> extend = loanAuditClient.queryLoanAuditExtInfo(stageOrderNo);
        loanAuditExtendTeFlagElementResolver.assembleExtendContext(extend, loanAudit.fetchExtendResult());
        Map<String, Object> extendResult = MapUtils.getMap(extend, "extendResult");
        // 更新降额通过标识和目标金额
        loanAudit.setReduceLend(BooleanUtils.toBooleanObject(MapUtils.getInteger(extendResult, LoanAuditExtendElementEnum.PASS_REDUCE_LEND.getKey())));
        loanAudit.setLendAmountAfterReduce(MapUtils.getInteger(extendResult, LoanAuditExtendElementEnum.PASS_REDUCE_LIMIT.getKey()));
        loanAudit.setApiRejectHlOwner(MapUtils.getString(extendResult, LoanAuditExtendElementEnum.API_REJECT_HL_OWNER.getKey()));
    }

    public void sendAuditResultMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LoanAuditResp loanAuditResp = new LoanAuditResp();
        loanAuditResp.setLoanAuditStatus(lendApplyBo.fetchLoanAudit().fetchAuditStatusBeforeDockingLend());
        loanAuditResp.setRefuseReason(lendApplyBo.getLendResultReason());
        facadeMonitorProducer.sendAuditResultMonitorMsg(input, lendApplyBo, loanAuditResp);
    }

    public void sendAuditResultMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, LoanAuditEnum loanAuditEnum) {
        LoanAuditResp loanAuditResp = new LoanAuditResp();
        loanAuditResp.setLoanAuditStatus(lendApplyBo.fetchLoanAudit().fetchAuditStatus(loanAuditEnum));
        loanAuditResp.setRefuseReason(lendApplyBo.getLendResultReason());
        facadeMonitorProducer.sendAuditResultMonitorMsg(input, lendApplyBo, loanAuditResp);
    }

    public void assembleLendFailedReason(LendApplyBo lendApplyBo, LoanAuditStatusEnum loanAuditStatusResult, boolean orderOvertime, Boolean auditSubmitFailed) {
        if (BooleanUtils.isTrue(auditSubmitFailed)) {
            lendApplyBo.updateLendResultReason("风控审核提交异常置失败");
            return;
        }

        if (orderOvertime) {
            lendApplyBo.updateLendResultReason("风控审核超时主动置失败");
            return;
        }

        if (loanAuditStatusResult == LoanAuditStatusEnum.REJECT) {
            lendApplyBo.updateLendResultReason("风控审核拒绝" + calcAuditResultReasonPostfix(lendApplyBo.getLendResultReason()));
        } else {
            lendApplyBo.updateLendResultReason("风控审核失败" + loanAuditStatusResult.name() + calcAuditResultReasonPostfix(lendApplyBo.getLendResultReason()));
        }
    }

    public void assembleLendFailedReason(LendApplyBo lendApplyBo,
                                         LoanAuditStatusEnum loanAuditStatusResult,
                                         boolean orderOvertime,
                                         Boolean auditSubmitFailed,
                                         LoanAuditEnum loanAuditEnum) {
        if (BooleanUtils.isTrue(auditSubmitFailed)) {
            lendApplyBo.updateLendResultReason(loanAuditEnum.getAuditName() + "审核提交异常置失败");
            return;
        }

        if (orderOvertime) {
            lendApplyBo.updateLendResultReason(loanAuditEnum.getAuditName() + "审核超时主动置失败");
            return;
        }

        if (loanAuditStatusResult == LoanAuditStatusEnum.REJECT) {
            lendApplyBo.updateLendResultReason(loanAuditEnum.getAuditName() + "审核拒绝" + calcAuditResultReasonPostfix(lendApplyBo.getLendResultReason()));
        } else {
            lendApplyBo.updateLendResultReason(loanAuditEnum.getAuditName() + "审核失败" + loanAuditStatusResult.name() + calcAuditResultReasonPostfix(lendApplyBo.getLendResultReason()));
        }
    }

    private String calcAuditResultReasonPostfix(String rawReason) {
        if (Strings.isBlank(rawReason)) {
            return "";
        }
        return "：" + StringUtils.trimToEmpty(rawReason);
    }

    /**
     * 异步通知资金审核结果
     * 该方法通过线程池异步执行通知任务，将贷款申请的审核结果及相关信息
     * 通知给相关的系统或服务
     *
     * @param input                 贷款申请提交输入参数，包含贷款申请的基本信息
     * @param lendApplyBo           贷款申请业务对象，包含贷款申请的详细信息
     * @param loanAuditStatusResult 贷款审核状态结果，表示贷款申请的审核结果
     */
    public void noticeFundAuditResult(LendApplyCommitInput input, LendApplyBo lendApplyBo,
                                      LoanAuditStatusEnum loanAuditStatusResult) {
        ParameterThreadLocal.setUid(input.getUid());
        Integer sendAuditMsgForCqxd = leConfigs.getSendAuditMsgForCqxd();
        if (0 == sendAuditMsgForCqxd) {
            return;
        }
        log.info("{}发送审核消息", input.getUid());

        threadPoolTaskExecutor.execute(() -> {
            LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
            Map<String, Object> notifyParams = Maps.newHashMap();
            Optional<CardBo> repayCard = bizFlowBizPojoGetter.repayCard(input, lendApplyBo);
            Optional<CardBo> lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo);
            notifyParams.put("stage", input.getStage());
            notifyParams.put("amount", input.getLendAmount());
            notifyParams.put("lnRate", FeeRateAdaptorUtils.calcFeeRate(lendRecordData.getAnnualFeeRate()));
            notifyParams.put("annualFeeRate", lendRecordData.getActualAnnualFeeRate());
            notifyParams.put("lendSource", LendSourceService.transferToAlias(input.getLendSource()));
            notifyParams.put("auditResult", loanAuditStatusResult.name());
            notifyParams.put("uid", input.getUid());
            notifyParams.put("bizSerial", lendRecordData.getBizSerial());
            notifyParams.put("lendCardNo", lendCard.map(CardBo::getCardNo).orElse(null));
            notifyParams.put("lendCardReservedPhone", lendCard.map(CardBo::getMobile).orElse(null));
            notifyParams.put("repayCardNo", repayCard.map(CardBo::getCardNo).orElse(null));
            notifyParams.put("repayCardReservedPhone", repayCard.map(CardBo::getMobile).orElse(null));
            notifyParams.put("stageOrderNo", lendApplyBo.getStageOrderNo());
            notifyParams.put("comUseType", input.getLendPurpose());
            notifyParams.put("auditTime", new Date());
            lendengineProducer.sendLendAuditResult(notifyParams);
        });
    }
}
