package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.config.QueryDictConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.configuration.DictConfigService;
import cn.caijiajia.fundcore.service.fundcore.credit.CreditApplyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.RC_ORDER_ID;

/**
 * 授信异步返回结果处理process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:18
 * @Version 1.0
 **/

@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_QUERY)
public class FundStandardOutCreditApplyQueryProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditApplyServiceFactory creditApplyServiceFactory;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private RedisSerivce redisSerivce;

    @Autowired
    private DictConfigService dictConfigService;

    private static final List<StatusEnum> CREDIT_FINALLY_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.CREDIT, FundTransFLowStatusEnum.PROCESS);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, lendTransBo);
        fundTransFlowContext.setBizNo(lendTransBo.getLendProcess().getCreditApplyNo());
        return fundTransFlowContext;
    }

    @Override
    protected Object afterRecord(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        return lendTransBo.getLendProcess().getCreditResult();
    }

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CREDIT_QUERY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    /**
     * 授信申请结果查询
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        // 授信结果，默认先查询缓存
        CreditApplyResult result = getCreditApplyResultFromCache(lendForm);
        if (result == null && !redisSerivce.fundgwCallbackFlag(lendForm.getBank(), BizSupportEnum.CREDIT_NOTIFY, lendForm.getBizSerial())) {
            // 减轻资方系统压力，给他们一点反应时间，先等待两分钟
            if (StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
                return createPausedProcessResult("等待一会再查询授信结果");
            }
        }

        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null) {
            // 没有就直接失败
            CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                    .uid(lendForm.getUid())
                    .bank(lendForm.getBank())
                    .status(StatusEnum.FAIL)
                    .retMsg("无授信申请记录")
                    .build();
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            log.warn("用户在授信查询后无授信记录,uid={},bank={}", lendForm.getUid(), lendForm.getBank());
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }
        return invokeCreditQuery(context, lendTransBo, creditInfo, result);
    }

    /**
     * 授信查询
     *
     * @param context
     * @param lendTransBo
     * @param creditInfo
     * @param result
     * @return
     */
    private ProcessResult invokeCreditQuery(ProcessContext<LendTransBo> context, LendTransBo lendTransBo, CreditInfoWithBLOBs creditInfo, CreditApplyResult result) {
        LendForm lendForm = lendTransBo.getLendForm();
        String bank = lendForm.getBank();
        String uid = lendForm.getUid();

        String creditApplyRetCode = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(lendProcessParam -> lendProcessParam.getCreditResult())
                .map(CreditApplyResult::getRetCode).orElse(null);

        String creditApplyRetMsg = Optional.ofNullable(lendTransBo.getLendProcess())
                .map(lendProcessParam -> lendProcessParam.getCreditResult())
                .map(CreditApplyResult::getRetMsg).orElse(null);
        //授信单号
        String rcOrderId = lendTransBo.getLendProcess() != null &&
                lendTransBo.getLendProcess().getCreditResult() != null ?
                lendTransBo.getLendProcess().getCreditResult().getRcOrderId() : null;

        ICreditApplyService creditApplyService = creditApplyServiceFactory.getService(bank);
        try {
            String queryApplyNo = creditInfo.getRsv1();
            if (result == null) {
                //设置交易接口的返回结果
                lendTransBo.getDataJson().fluentPut("creditApplyRetCode", creditApplyRetCode);
                lendTransBo.getDataJson().fluentPut("creditApplyRetMsg", creditApplyRetMsg);
                if (rcOrderId != null) {
                    lendTransBo.getDataJson().fluentPut(RC_ORDER_ID, rcOrderId);
                }
                // 查询授信结果
                CreditApplyInfoBo creditApplyInfoBo = CreditApplyInfoBo.builder()
                        .uid(uid).bank(bank).orderNo(lendForm.getStageOrderNo())
                        .amount(creditInfo.getCreditLimit()).stageTerm(lendForm.getTotalStage())
                        .applyNo(queryApplyNo)
                        .dataJson(lendTransBo.getDataJson())
                        .lendForm(lendForm).idCardNo(lendTransBo.getUserIdCardNo())
                        .lendProcessParam(lendTransBo.getLendProcess())
                        .build();

                result = creditApplyService.queryCreditApply(creditApplyInfoBo);
                log.info("授信结果查询返回结果：{}", JSONObject.toJSONString(result));
            }

            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = CreditApplyResult.builder()
                        .uid(lendForm.getUid()).bank(bank)
                        .applyNo(queryApplyNo).status(StatusEnum.PROCESS)
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, TransCodeEnum.CREDIT_QUERY.getBizName()))
                        .build();
            } else {
                result.setUid(lendForm.getUid());
                result.setBank(bank);
                if (Strings.isNullOrEmpty(result.getCreditNo()) && lendTransBo.getLendProcess().getCreditResult() != null) {
                    result.setCreditNo(lendTransBo.getLendProcess().getCreditResult().getCreditNo());
                }
            }

            // 根据响应码映射状态值
            StatusEnum tradeStatus = dictConfigService.getTradeStatusByCode(QueryDictConfigBo.builder()
                    .bank(bank)
                    .originStatus(result.getStatus())
                    .fundRespCode(result.getRetCode())
                    .fundStatusCode(result.getFundStatusCode())
                    .fundRespMsg(result.getRetMsg())
                    .bizType(BizSupportEnum.CREDIT.name())
                    .build());
            result.setStatus(tradeStatus);

            // 查询如果不返回响应，则以申请的返回描述为查询响应描述
            if (StringUtils.isBlank(result.getRetMsg()) && StatusEnum.SUCCESS != result.getStatus()) {
                result.setRetMsg(creditApplyRetMsg);
            }

            // 超出时间仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                // 为了防止查询时不存在的消息覆盖了实际错误原因
                result.setRetCode(Strings.isNullOrEmpty(creditApplyRetCode) ? result.getRetCode() : creditApplyRetCode);
                // 优先使用reason作为错误描述
                result.setRetMsg(Strings.isNullOrEmpty(creditApplyRetMsg) ?
                        (Strings.isNullOrEmpty(result.getReason()) ? result.getRetMsg() : result.getReason()) :
                        creditApplyRetMsg);
                result.setReason(Strings.isNullOrEmpty(creditApplyRetMsg) ?
                        (Strings.isNullOrEmpty(result.getReason()) ? result.getRetMsg() : result.getReason()) :
                        creditApplyRetMsg);

                result.setStatus(bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null)
                        ? StatusEnum.FAIL : StatusEnum.PROCESS);
            }
            // 处理返回结果，及分支选择fact
            if (CREDIT_FINALLY_STATUS.contains(result.getStatus())) {
                // 设置授信申请时间
                result.setApplyDate(Optional.ofNullable(lendTransBo.getCreditApplyInvokeDate()).orElse(lendTransBo.getLendProcess().getCreditResult().getApplyDate()));
                // 将授信结果存储到上下文中
                lendTransBo.getLendProcess().setCreditResult(result);
                if (StatusEnum.FAIL.equals(result.getStatus())) {
                    lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_OUT.name());
                }
                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, result.getStatus());
                // 这边新设置资方状态码，判断是否需要重新授信
                context.addFact(DecisionInputConstant.RETRY_CREDIT_APPLY_CODE, result.getRetryCreditApplyCode());
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }
            //授信卡单保存资方返回错误信息
            if (StringUtils.isBlank(creditInfo.getResponseInfo()) && StringUtils.isNotBlank(result.getRetMsg())) {
                CreditInfoWithBLOBs creditMsg = new CreditInfoWithBLOBs();
                creditMsg.setId(creditInfo.getId());
                creditMsg.setResponseInfo(result.getRetMsg());
                creditInfoService.updateByPrimaryKeySelective(creditMsg);
            }

            String msg = String.format("查询用户%s在资方%s的授信结果未明，等待再次处理", uid, bank);
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);

            //  以下两个输入项，组成一个授信后
            Map<String, Object> facts = context.getFacts();
            facts.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT);
            facts.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
            return createPausedProcessResult(msg);

        } catch (Exception e) {
            log.warn("查询授信结果失败，等待再次查询", e);
            // 设置输入项，重试查询
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("查询授信结果失败，等待再次查询");
        }
    }

    /**
     * 从缓存查询授信结果
     *
     * @param lendForm
     * @return
     */
    private CreditApplyResult getCreditApplyResultFromCache(LendForm lendForm) {
        CreditApplyResult result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.CREDIT_NOTIFY, lendForm.getBizSerial(), CreditApplyResult.class);
        if (result == null) {
            result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.CREDIT_NOTIFY_BY_LEND, lendForm.getBizSerial(), CreditApplyResult.class);
        }
        return result;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
