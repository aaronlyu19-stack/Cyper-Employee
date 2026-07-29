package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.common.QuotaHandleQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.config.QueryDictConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.configuration.DictConfigService;
import cn.caijiajia.fundcore.service.fundcore.lend.query.ILendQueryService;
import cn.caijiajia.fundcore.service.fundcore.lend.query.LendQueryServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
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
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 放款结果查询process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 19:38
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_QUERY)
public class FundStandardOutLendQueryProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private LendQueryServiceFactory lendQueryServiceFactory;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private DictConfigService dictConfigService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FundLimitRateService fundLimitRateService;
    @Autowired
    private PaymentService paymentService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_QUERY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.LEND, FundTransFLowStatusEnum.PROCESS);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, lendTransBo);
        fundTransFlowContext.setBizNo(lendTransBo.getLendProcess().getApplyNo());
        return fundTransFlowContext;
    }

    @Override
    protected Object afterRecord(ProcessContext<LendTransBo> processContext, LendTransBo context) {
        return context.getLendProcess().getLendResult();
    }

    /**
     * 查询放款结果
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        QuotaHandleResult result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.LEND_NOTIFY, lendForm.getBizSerial(), QuotaHandleResult.class);
        // 如果回调缓存没有设置值，并且也没有回调（主要是针对，有些资方会有回调，但不把结果设置缓存）
        if (result == null && !redisSerivce.fundgwCallbackFlag(lendForm.getBank(), BizSupportEnum.LEND_NOTIFY, lendForm.getBizSerial())) {

            if (!lendTransBo.isUltraOrderFixProcess() && StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
                return createPausedProcessResult("Please wait a moment and lend check again");
            }

            if (fundLimitRateService.ifLimit(lendForm.getBank(), lendTransBo.getBizSupport())) {
                return createPausedProcessResult(lendForm.getBank() + "资方限流，稍后执行");
            }
        }
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        String bank = lendForm.getBank();
        String applyNo = lendTransBo.getLendProcess().getLendResult().getApplyNo();
        String lendRetCode = lendTransBo.getLendProcess().getLendResult().getRetCode();
        String lendRetMsg = lendTransBo.getLendProcess().getLendResult().getRetMsg();
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        String loanNo = lendTransBo.getLendProcess().getLoanNo();

        ILendQueryService lendQueryService = lendQueryServiceFactory.getService(bank);
        try {
            if (result == null || result.getStatus() == null) {
                QuotaHandleQueryBo quotaHandleQueryBo = QuotaHandleQueryBo.builder()
                        .uid(uid).orderNo(orderNo).applyNo(applyNo).bank(bank)
                        .loanNo(lendResult.getLoanNo() != null ? lendResult.getLoanNo() : loanNo)
                        .contractNo(lendResult.getContractNo())
                        .lendForm(lendForm).dataJson(lendTransBo.getDataJson())
                        .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                        .idCardNo(lendTransBo.getUserIdCardNo())
                        .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                        .quotaHandleResult(lendResult)
                        .loanBizNo(lendResult.getLoanBizNo())
                        .bankAccountNo(lendTransBo.getLendProcess().getFundLendOrderReq() == null ? null : lendTransBo.getLendProcess().getFundLendOrderReq().getBankAccountNo())
                        .creditResult(lendTransBo.getLendProcess().getCreditResult())
                        .lendProcessParam(lendTransBo.getLendProcess())
                        .build();
                result = lendQueryService.queryLendResult(quotaHandleQueryBo);
                QuotaHandleResult resultTemp = result;
                log.info("用户放款查询结果,uid={},orderNo={},result={}", uid, orderNo, JSONObject.toJSONString(resultTemp));
            }
            // 放款查询结果为null时，设置结果为未明
            if (result == null) {
                result = QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS).orderNo(orderNo).applyNo(applyNo)
                        .build();
            }

            // 根据响应码映射状态值
            StatusEnum tradeStatus = dictConfigService.getTradeStatusByCode(QueryDictConfigBo.builder()
                    .bank(bank)
                    .originStatus(result.getStatus())
                    .fundRespCode(result.getRetCode())
                    .fundRespMsg(result.getRetMsg())
                    .fundStatusCode(result.getFundStatusCode())
                    .bizType(BizSupportEnum.LEND.name())
                    .build());
            result.setStatus(tradeStatus);

            // 查询如果不返回响应，则以申请的返回描述为查询响应描述
            if (StringUtils.isBlank(result.getRetMsg()) && result.getStatus() != StatusEnum.SUCCESS) {
                result.setRetMsg(lendRetMsg);
            }
            // 超时查询多次仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                // 为了记录支用时返回的错误信息
                result.setRetCode(Strings.isNullOrEmpty(lendRetCode) ? result.getRetCode() : lendRetCode);
                boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null);
                if (isOverTimeLimit) {
                    log.info("用户放款订单多次查询仍未查询到，设置为失败,uid={},orderNo={},bizSerial={}", uid, orderNo, lendForm.getBizSerial());
                    result.setStatus(StatusEnum.FAIL);
                }
            }

            // 如果返回中不存在放款申请号则设置
            if (Strings.isNullOrEmpty(result.getApplyNo())) {
                result.setApplyNo(applyNo);
            }

            // 如果资方未返回实际放款日期，则使用当前日期
            if (result.getActualLendDt() == null) {
                result.setActualLendDt(new Date());
            }

            if (result.getStatus() == StatusEnum.SUCCESS
                    || result.getStatus() == StatusEnum.FAIL) {
                if (lendTransBo.isUltraOrderFixProcess() && result.getStatus() == StatusEnum.FAIL) {
                    throw CommonExceptionFactory.ultraOrderProcessException;
                }

                // 检查是否需要校验放款结果，依据网关脚本返回判断,目前应用于小贷与payment状态核对
                if (YesNoEnum.YES.equals(result.getNeedCheckLendResult()) && !paymentService.checkFocusLoanXdResult(result.getApplyNo(), result.getStatus(), TransType.MERCH_PAY)) {
                    LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_LEND_RESULT_DISCREPANCY_BY_PAYMENT, lendForm.getStageOrderNo());
                    return createPausedProcessResult("资方返回结果不一致，待处理");
                }
                // 判断资方返回描述长度是否大于最大限制
                result.setRetMsg(result.getRetMsg() != null && result.getRetMsg().length() >= 45 ? result.getRetMsg().substring(0, 45) : result.getRetMsg());

                // 补建工单，使用提交工单填写的起息日作为放款成功时间
                if (lendTransBo.isUltraOrderFixProcess() && lendTransBo.getUltraOrderLoanInterestStartDate() != null) {
                    result.setActualLendDt(lendTransBo.getUltraOrderLoanInterestStartDate());
                }

                lendTransBo.getLendProcess().setLendResult(result);
                lendTransBo.getLendProcess().setRepayCardNo(lendForm.getDebitCardNo());
                // 如果未设置借据号则设置借据号信息
                if (!Strings.isNullOrEmpty(result.getLoanNo())) {
                    lendTransBo.getLendProcess().setLoanNo(result.getLoanNo());
                }
                if (!Strings.isNullOrEmpty(result.getLoanBizNo())) {
                    lendTransBo.getLendProcess().setLoanBizNo(result.getLoanBizNo());
                }
                // 设置资方合同号
                if (!Strings.isNullOrEmpty(result.getContractNo())) {
                    lendTransBo.getLendProcess().setContractNo(result.getContractNo());
                }
                //如果有联合贷标识,则做保存
                if (!Strings.isNullOrEmpty(result.getUniteFlag())) {
                    lendTransBo.getLendProcess().setUniteFlag("1".equals(result.getUniteFlag()));
                }
                if (result.getFundRatio() != null) {
                    lendTransBo.getLendProcess().setFundRatio(result.getFundRatio());
                }
                if (!Strings.isNullOrEmpty(result.getUniteFunderName())) {
                    lendTransBo.getLendProcess().setUniteFunderName(result.getUniteFunderName());
                }
                if (!Strings.isNullOrEmpty(result.getUniteFunderCode())) {
                    lendTransBo.getLendProcess().setUniteFunderCode(result.getUniteFunderCode());
                }
                //资方返回的资方内部放款申请号,与还呗放款申请号不一致
                if (!Strings.isNullOrEmpty(result.getFundLendApplyNo())) {
                    lendTransBo.getLendProcess().setFundLendApplyNo(result.getFundLendApplyNo());
                }
                if (StatusEnum.FAIL.equals(result.getStatus())) {
                    lendTransBo.setRejectPhase(RejectPhaseEnum.LEND_FAILED_OUT.name());
                }
                // 设置资方状态
                lendTransBo.setFundStatus(result.getStatus() == StatusEnum.SUCCESS ? OrderStatusExEnum.LENDING : OrderStatusExEnum.FAILED);
                // 设置输入项，成功进入成功路径，失败进入失败路径
                context.addFact(DecisionInputConstant.FACT_LEND_STATUS, result.getStatus());
                // 资方返回code，比如返回不存在，可以重新走申请节点，目前小贷在用
                context.addFact(DecisionInputConstant.FACT_RETRY_LEND_APPLY_CODE, result.getRetryLendApplyCode());
                return createSuccessProcessResult();
            }
            //卡单的时候先将trans_log表的message更新下
            transLogService.updateTransLogByBizSerials(lendForm.getBizSerial(), result);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);

            return createPausedProcessResult(String.format("查询用户%s放款结果未明，等待重试", uid));
        } catch (Exception e) {
            log.warn("用户放款订单查询结果失败，状态未明,uid={},orderNo={}", uid, orderNo, e);
        }
        // 设置输入项，重试
        log.info("查询用户在资方的放款结果未明，等待重试,uid={},bank={}", uid, bank);
        context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
        return createPausedProcessResult("查询用户在资方的放款结果未明，等待重试");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
