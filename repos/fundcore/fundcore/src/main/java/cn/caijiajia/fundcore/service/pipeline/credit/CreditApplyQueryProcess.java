package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.CreditApplyInfoBo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.credit.CreditApplyServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.*;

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
public class CreditApplyQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CreditApplyServiceFactory creditApplyServiceFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private FundLimitRateService fundLimitRateService;
    @Autowired
    private ContractTransitService contractTransitService;

    private static final List<StatusEnum> CREDIT_FINALLY_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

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
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        LendForm lendForm = lendTransBo.getLendForm();
        // 授信结果，默认先查询缓存
        CreditApplyResult result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.CREDIT_NOTIFY, lendForm.getBizSerial(), CreditApplyResult.class);
        if (null == result) {
            result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.CREDIT_NOTIFY_BY_LEND, lendForm.getBizSerial(), CreditApplyResult.class);
        }
        if (result == null && !redisSerivce.fundgwCallbackFlag(lendForm.getBank(), BizSupportEnum.CREDIT_NOTIFY, lendForm.getBizSerial())) {
            if (commonService.isDarkness(lendForm.getBank())) {
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
            }

            if (fundLimitRateService.ifLimit(lendForm.getBank(), lendTransBo.getBizSupport())) {
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult(lendForm.getBank() + "资方限流，稍后执行");
            }

            if (StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("等待一会再查询授信结果");
            }
        }
        if (configs.getGetBankTokenInfo().containsKey(lendForm.getBank())) {
            String accessToken = commonService.getAccessToken(lendForm.getBank());
            if (StringUtils.isNotBlank(accessToken)) {
                lendTransBo.getDataJson().put(TOKEN, accessToken);
            } else {
                return createPausedProcessResult("Token not obtained");
            }
        }

        if(contractTransitService.contractMigrateFundSwitch(lendForm.getBank(),lendTransBo)){
            //设置协议传输节点，衔接标准协议流程
            context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
            context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
            context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
        }

        String bankSupport = lendForm.getBank();
        String uid = lendForm.getUid();
        String creditApplyRetCode = lendTransBo.getLendProcess() != null &&
                lendTransBo.getLendProcess().getCreditResult() != null ?
                lendTransBo.getLendProcess().getCreditResult().getRetCode() : null;
        String creditApplyRetMsg = lendTransBo.getLendProcess() != null &&
                lendTransBo.getLendProcess().getCreditResult() != null ?
                lendTransBo.getLendProcess().getCreditResult().getRetMsg() : null;
        //授信单号
        String rcOrderId = lendTransBo.getLendProcess() != null &&
                lendTransBo.getLendProcess().getCreditResult() != null ?
                lendTransBo.getLendProcess().getCreditResult().getRcOrderId() : null;


        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
        if (creditInfo == null) {
            // 没有就直接失败
            CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                    .uid(lendForm.getUid())
                    .bank(bankSupport)
                    .status(StatusEnum.FAIL)
                    .retMsg("无授信申请记录")
                    .build();
            // 将授信结果存储到上下文中
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);
            lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_IN.name());
            log.warn("用户{}在资方{}下不存在授信信息", uid, bankSupport);
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        ICreditApplyService creditApplyService = creditApplyServiceFactory.getService(bankSupport);
        try {
            String queryApplyNo = creditInfo.getRsv1();
            if (StringUtils.isNotBlank(lendTransBo.getDataJson().getString(CREDIT_APPLY_NO))) {
                queryApplyNo = lendTransBo.getDataJson().getString(CREDIT_APPLY_NO);
            }
            if (result == null) {
                //设置交易接口的返回结果
                lendTransBo.getDataJson().fluentPut("creditApplyRetCode", creditApplyRetCode);
                lendTransBo.getDataJson().fluentPut("creditApplyRetMsg", creditApplyRetMsg);
                if (rcOrderId != null) {
                    lendTransBo.getDataJson().fluentPut(RC_ORDER_ID, rcOrderId);
                }
                // 查询授信结果
                CreditApplyInfoBo creditApplyInfoBo = CreditApplyInfoBo.builder()
                        .uid(uid).bank(bankSupport).orderNo(lendForm.getStageOrderNo())
                        .amount(creditInfo.getCreditLimit()).stageTerm(lendForm.getTotalStage())
                        .applyNo(queryApplyNo)
                        .dataJson(lendTransBo.getDataJson())
                        .lendForm(lendForm).idCardNo(lendTransBo.getUserIdCardNo())
                        .lendProcessParam(lendTransBo.getLendProcess())
                        .build();

                result = creditApplyService.queryCreditApply(creditApplyInfoBo);
            }
            // 如果返回结果为空，则设置为处理中状态
            if (result == null) {
                result = CreditApplyResult.builder()
                        .uid(lendForm.getUid()).bank(bankSupport)
                        .applyNo(queryApplyNo).status(StatusEnum.PROCESS)
                        .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                        .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, TransCodeEnum.CREDIT_QUERY.getBizName()))
                        .build();
            } else {
                result.setUid(lendForm.getUid());
                result.setBank(bankSupport);
                if (Strings.isNullOrEmpty(result.getCreditNo()) && lendTransBo.getLendProcess().getCreditResult() != null) {
                    result.setCreditNo(lendTransBo.getLendProcess().getCreditResult().getCreditNo());
                }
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

                result.setStatus(bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(),
                        context.getFacts(), null)
                        ? StatusEnum.FAIL : StatusEnum.PROCESS);

            }

            // 处理返回结果，及分支选择fact
            if (CREDIT_FINALLY_STATUS.contains(result.getStatus())) {
                // 设置授信申请时间
                result.setApplyDate(Optional.ofNullable(lendTransBo.getCreditApplyInvokeDate()).orElse(lendTransBo.getLendProcess().getCreditResult().getApplyDate()));
                lendTransBo.getLendProcess().setCreditResult(result);

                if (StatusEnum.FAIL.equals(result.getStatus())) {
                    lendTransBo.setRejectPhase(RejectPhaseEnum.CREDIT_FAILED_OUT.name());
                }

                // 设置输入项，进入成功或失败路线
                context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, result.getStatus());
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }

            //授信卡单保存资方返回错误信息
            //授信卡单保存资方返回错误信息
            if (StringUtils.isBlank(creditInfo.getResponseInfo()) && StringUtils.isNotBlank(result.getRetMsg())) {
                CreditInfoWithBLOBs creditMsg = new CreditInfoWithBLOBs();
                creditMsg.setId(creditInfo.getId());
                creditMsg.setResponseInfo(result.getRetMsg());
                creditInfoService.updateByPrimaryKeySelective(creditMsg);
            }

            String msg = String.format("查询用户%s在资方%s的授信结果未明，等待再次处理", uid, bankSupport);
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult(msg);

        } catch (Exception e) {
            log.warn("查询授信结果失败，等待再次查询", e);
            // 设置输入项，重试查询
            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("查询授信结果失败，等待再次查询");
        }

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
