package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.config.QueryDictConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.configuration.DictConfigService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.payment.PaymentService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.payment.common.constant.TransType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 还款查询
 *
 * @author liuchenglong
 * @date 2021/12/29 下午5:13
 */
@Slf4j
@Service
public class FundStandardOutRepayQueryProcess extends AbstractStandardFundFlowControlProcess<RepayTransBo> {

    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private IRepayService repayService;

    @Autowired
    private DictConfigService dictConfigService;
    @Autowired
    private FundLimitRateService fundLimitRateService;

    @Autowired
    private BankTokenService bankTokenService;

    @Autowired
    private PaymentService paymentService;


    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.PROCESS);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, repayTransBo);
        fundTransFlowContext.setBizNo(repayTransBo.getRepayApplyNo());
        return fundTransFlowContext;
    }

    @Override
    protected Object afterRecord(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        return repayTransBo.getRepayResult();
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        if (repayService.alreadyPayOffNotInvokeFund(repayTransBo)) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        RepayResult result = redisSerivce.getResultByCache(repayTransBo.getBank(), BizSupportEnum.REPAY_NOTIFY,
                repayTransBo.getBizSerial(), RepayResult.class);
        if (result == null && StringUtils.isNotBlank(redisSerivce.get(repayTransBo.getRepayPausedRedisKey()))) {
            //减轻资方系统压力，给他们一点反应时间，先等待
            return createPausedProcessResult("Please wait a moment and repay check again");
        }
        if (fundLimitRateService.ifLimit(repayTransBo.getBank(), repayTransBo.getBizSupport())) {
            return createPausedProcessResult(repayTransBo.getBank() + "资方限流，稍后执行");
        }
        try {
            if (Objects.isNull(result)) {
                repayTransBo.setAccessToken(bankTokenService.getBankToken(repayTransBo.getBank()));
                result = repayService.repayQuery(repayTransBo);
            }

            // 根据响应码映射状态值
            StatusEnum tradeStatus = dictConfigService.getTradeStatusByCode(QueryDictConfigBo.builder()
                    .bank(repayTransBo.getBank())
                    .originStatus(result.getStatus())
                    .fundRespCode(result.getRetCode())
                    .fundStatusCode(result.getFundStatusCode())
                    .fundRespMsg(result.getRetMsg())
                    .bizType(BizSupportEnum.REPAY.name())
                    .build());
            result.setStatus(tradeStatus);

            if (Objects.isNull(result.getPaySignInfos())) {
                RepayResult finalResult = result;
                Optional.ofNullable(repayTransBo.getCreditContractInfo()).ifPresent(contractInfo -> {
                    contractInfo.setCardVo(null);
                    finalResult.setPaySignInfos(JSONObject.parseObject(JSONObject.toJSONString(contractInfo)));
                });
            }

            if (Objects.equals(result.getStatus(), StatusEnum.NOT_EXIST)) {
                handleNotExists(processContext, repayTransBo, result);
            }
            // 根据结果设置fact
            if (!Objects.equals(result.getStatus(), StatusEnum.SUCCESS)
                    && !Objects.equals(result.getStatus(), StatusEnum.FAIL)) {
                return createPausedProcessResult("No repayment result was found");
            }
            if (result.getStatus() == StatusEnum.FAIL) {
                repayTransBo.setRejectPhase(RejectPhaseEnum.REPAY_FAILED_OUT.name());
            }

            // 检查是否需要校验结果，依据网关脚本返回判断,目前应用于小贷与payment状态核对
            if (YesNoEnum.YES.equals(result.getNeedCheckPaymentRepayResult()) && !paymentService.checkFocusLoanXdResult(result.getChannelDeductSerial(), result.getStatus(), TransType.USER_PAY)) {
                LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_REPAY_RESULT_DISCREPANCY_BY_PAYMENT, repayTransBo.getBizSerial());
                return createPausedProcessResult("资方返回结果不一致，待处理");
            }

            repayTransBo.setRepayResult(result);
            Optional.ofNullable(result).map(RepayResult::getRepayAmount).map(Long::intValue).ifPresent(repayTransBo::setAmount);
            Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> repayTransBo.getRepayResult().setRetMsg(retMsg));
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, result.getStatus());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款结果查询异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("Failed to check repayment result");
        }
    }

    private void handleNotExists(ProcessContext<RepayTransBo> processContext,
                                 RepayTransBo repayTransBo,
                                 RepayResult result) {
        RepayResult repayResult = repayTransBo.getRepayResult() != null ? repayTransBo.getRepayResult() : new RepayResult();
        String repayRetCode = repayResult.getRetCode();
        String repayRetMsg = repayResult.getRetMsg();
        // 为了记录支用时返回的错误信息
        result.setRetCode(Strings.isNullOrEmpty(repayRetCode) ? result.getRetCode() : repayRetCode);
        result.setRetMsg(Strings.isNullOrEmpty(repayRetMsg) ? result.getRetMsg() : repayRetMsg);

        final boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(repayTransBo.getBizSerial(), getName(), processContext.getFacts(), null);
        if (isOverTimeLimit) {
            log.info("用户还款订单多次查询仍未查询到，设置为失败,bizSerial={}", repayTransBo.getBizSerial());
            result.setStatus(StatusEnum.FAIL);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
