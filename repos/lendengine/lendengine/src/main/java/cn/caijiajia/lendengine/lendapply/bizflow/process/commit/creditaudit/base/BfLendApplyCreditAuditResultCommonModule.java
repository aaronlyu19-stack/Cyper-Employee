package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.base;

import cn.caijiajia.applycenter.common.bo.FundFlowAuditResultReq;
import cn.caijiajia.applycenter.common.bo.FundFlowAuditResultResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant.CreditAuditResultEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant.IParamValueWithApplyCreditContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author handian
 * @Date 2022/4/6 10:40
 * @Description:
 */
@Slf4j
public abstract class BfLendApplyCreditAuditResultCommonModule extends AbstractLendApplyCommitBizFlowService implements IParamValueWithApplyCreditContext {


    @Autowired
    protected LoanMapService loanMapService;
    @Autowired
    private LendengineFunctions function;
    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;
    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;
    @Autowired
    private Configs configs;


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        FundFlowAuditResultResp fundResp = applycenterFeignClient.queryFundResult(getFundFlowAuditResultReq(context));
        // 授信添加轻资产轮询灰度
        processContext.getFacts().put(BizFlowConstants.LIGHT_RE_ROUTE_LENT_FLAG,
                LEGraySwitchUtil.isSwitchOn(
                        LEFunSwitchCode.LIGHT_RE_ROUTE_LENT_GRAY,
                        context.getInput().getUid(),
                        configs.getFunGraySwitchNew()));
        if (fundResp == null) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.CREDIT_AUDIT_RESULT_ERROR.getMsg(), lendApplyBo.getStageOrderNo()));
            throw ExceptionUtils.newClientException(ErrorRspCode.CREDIT_AUDIT_RESULT_ERROR, lendApplyBo.getStageOrderNo());
        }
        BizFlowFactEnum bizFlowFactEnum = getCreditAuditBo().getBizFlowFactEnum();
        String finalStatus = fundResp.getFinalStatus();
        if (CreditAuditResultEnum.isSuccess(finalStatus)) {
            lendEngineLogSupport.saveForCreateAuditResult(lendApplyBo.getStageOrderNo(), JSONObject.toJSONString(fundResp), null);
            BizFlowContextUtils.addFact(processContext, bizFlowFactEnum, Boolean.TRUE);
            return createSuccessProcessResult();
        }

        boolean orderOvertime = function.isOverTimeByHours(null == lendApplyBo.getCreditAuditSubmitTime()
                ? lendApplyBo.fetchTime().getApplyTime()
                : lendApplyBo.getCreditAuditSubmitTime());
        if (CreditAuditResultEnum.isFailure(finalStatus) ||
                CreditAuditResultEnum.isExpired(finalStatus) ||
                orderOvertime) {
            loanMapHandle(input.getUid(), input.getBizSerial());
            String msg = orderOvertime ? "授信超时置失败" : "授信失败:" + finalStatus;
            if (LendTypeCode.isLightPreLoan(input.getLendType())) {
                lendApplyBo.setLendResultReason(msg);
            }
            lendEngineLogSupport.saveForCreateAuditResult(lendApplyBo.getStageOrderNo(), JSONObject.toJSONString(fundResp), msg);
            BizFlowContextUtils.addFact(processContext, bizFlowFactEnum, Boolean.FALSE);
            return createSuccessProcessResult();
        }
        BizFlowContextUtils.removeFact(processContext, bizFlowFactEnum);
        return createPausedProcessResult("授信结果查询中:" + finalStatus);
    }


    private FundFlowAuditResultReq getFundFlowAuditResultReq(LendApplyCommitContext context) {
        FundFlowAuditResultReq resultReq = new FundFlowAuditResultReq();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();

        // 重转轻轮询场景替换seqNo
        if (CollectionUtils.isNotEmpty(lendApplyBo.fetchPollingBanksBos())) {
            resultReq.setSeqNo(bankInfo.getBizSerial());
        } else {
            resultReq.setSeqNo(input.getBizSerial());
        }

        resultReq.setFundTag("LIGHT_TAG");
        resultReq.setUid(input.getUid());
        resultReq.setAssetId(bankInfo.getAssetId());
        return resultReq;
    }


}
