package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.LprQueryResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.domain.StageOrderExtendInfo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.StageOrderExtendInfoMapper;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.lend.query.ILendQueryService;
import cn.caijiajia.fundcore.service.fundcore.lend.query.LendQueryServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.fundcore.lpr.impl.DefaultLprInfoResolveService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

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
public class LendQueryProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private LendQueryServiceFactory lendQueryServiceFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;
    @Autowired
    private StageOrderExtendInfoMapper stageOrderExtendInfoMapper;
    @Autowired
    private FundLimitRateService fundLimitRateService;
    @Autowired
    private TransLogService transLogService;



    private static final String REDISTRIBUTE_FLAG = "redistributeFlag";
    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_QUERY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }
    /**
     * 查询放款结果
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        QuotaHandleResult result = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.LEND_NOTIFY, lendForm.getBizSerial(), QuotaHandleResult.class);
        if (result == null && !redisSerivce.fundgwCallbackFlag(lendForm.getBank(), BizSupportEnum.LEND_NOTIFY, lendForm.getBizSerial())) {
            //防止日切问题，放款查询黑暗期放款。
            if (commonService.isDarkness(lendForm.getBank())) {
                return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
            }

            if (fundLimitRateService.ifLimit(lendForm.getBank(), lendTransBo.getBizSupport())) {
                return createPausedProcessResult(lendForm.getBank() + "资方限流，稍后执行");
            }

            if (!lendTransBo.isUltraOrderFixProcess() && StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
                return createPausedProcessResult("Please wait a moment and lend check again");
            }
        }
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        String bankSupport = lendForm.getBank();
        String applyNo = lendTransBo.getLendProcess().getLendResult().getApplyNo();
        String lendRetCode = lendTransBo.getLendProcess().getLendResult().getRetCode();
        String lendRetMsg = lendTransBo.getLendProcess().getLendResult().getRetMsg();
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();

        ILendQueryService lendQueryService = lendQueryServiceFactory.getService(bankSupport);
        try {
            if (result == null || result.getStatus() == null) {
                if (configs.getGetBankTokenInfo().containsKey(bankSupport)) {
                    String accessToken = commonService.getAccessToken(bankSupport);
                    if (StringUtils.isNotBlank(accessToken)) {
                        lendTransBo.getDataJson().put(TOKEN, accessToken);
                    } else {
                        return createPausedProcessResult("Token not obtained");
                    }
                }

                QuotaHandleQueryBo quotaHandleQueryBo = QuotaHandleQueryBo.builder()
                        .uid(uid).orderNo(orderNo).applyNo(applyNo).bank(bankSupport)
                        .loanNo(lendResult.getLoanNo()).contractNo(lendResult.getContractNo())
                        .lendForm(lendForm).dataJson(lendTransBo.getDataJson())
                        .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                        .idCardNo(lendTransBo.getUserIdCardNo())
                        .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                        .quotaHandleResult(lendResult)
                        .loanBizNo(lendResult.getLoanBizNo())
                        .bankAccountNo(lendTransBo.getLendProcess().getFundLendOrderReq() == null ? null : lendTransBo.getLendProcess().getFundLendOrderReq().getBankAccountNo())
                        .creditResult(lendTransBo.getLendProcess().getCreditResult())
                        .build();
                result = lendQueryService.queryLendResult(quotaHandleQueryBo);
                log.info("用户{}放款查询结果：{}", uid, result);
            }
            // 支用查询结果为null时，设置结果为未明
            if (result == null) {
                result = QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS).orderNo(orderNo).applyNo(applyNo)
                        .build();
            }

            // 超时查询多次仍为不存在则确认失败
            if (result.getStatus() == StatusEnum.NOT_EXIST) {
                // 为了记录支用时返回的错误信息
                result.setRetCode(Strings.isNullOrEmpty(lendRetCode) ? result.getRetCode() : lendRetCode);
                result.setRetMsg(Strings.isNullOrEmpty(lendRetMsg) ? result.getRetMsg() : lendRetMsg);
                boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null);
                if (isOverTimeLimit) {
                    log.info("用户{}的放款订单{}多次查询仍未查询到，设置为失败", uid, orderNo);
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
            //  放款查询接口中保存lpr及资金成本费率（年）
            if (result.getStatus() == StatusEnum.SUCCESS) {
                saveStageOrderExtendInfo(lendTransBo, result, new HashMap());
            }
            if (result.getStatus() == StatusEnum.SUCCESS
                    || result.getStatus() == StatusEnum.FAIL) {
                if (lendTransBo.isUltraOrderFixProcess() && result.getStatus() == StatusEnum.FAIL) {
                    throw CommonExceptionFactory.ultraOrderProcessException;
                }
                // 补建工单，使用提交工单填写的起息日作为放款成功时间
                if (lendTransBo.isUltraOrderFixProcess() && lendTransBo.getUltraOrderLoanInterestStartDate() != null) {
                    result.setActualLendDt(lendTransBo.getUltraOrderLoanInterestStartDate());
                }
                lendTransBo.getLendProcess().setLendResult(result);
                // 默认使用订单号作为担保号
                lendTransBo.getLendProcess().setInsurancePolicyNm(orderNo);

                lendTransBo.getLendProcess().setRepayCardNo(lendForm.getDebitCardNo());
                // 如果未设置借据号则设置借据号信息
                if (!Strings.isNullOrEmpty(result.getLoanNo())) {
                    lendTransBo.getLendProcess().setLoanNo(result.getLoanNo());
                }
                if (!Strings.isNullOrEmpty(result.getLoanBizNo())) {
                    lendTransBo.getLendProcess().setLoanBizNo(result.getLoanBizNo());
                }
                if (StatusEnum.FAIL.equals(result.getStatus())) {
                    lendTransBo.setRejectPhase(RejectPhaseEnum.LEND_FAILED_OUT.name());
                }
                // 设置资方状态
                lendTransBo.setFundStatus(result.getStatus() == StatusEnum.SUCCESS ? OrderStatusExEnum.LENDING : OrderStatusExEnum.FAILED);
                // 设置输入项，成功进入成功路径，失败进入失败路径
                context.addFact(DecisionInputConstant.FACT_LEND_STATUS, result.getStatus());
                context.addFact(DecisionInputConstant.FACT_CONTRACT_TO_UPLOAD, StatusEnum.SUCCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            } else if (Objects.equals(result.getStatus(), StatusEnum.BACK_TRACKING)) {
                // 补录中
                // 添加补录再分发标识
                String redistributeFlag = result.getLendExtParam().get(REDISTRIBUTE_FLAG);
                addRedistributeFlag(lendTransBo.getLendProcess().getLendResult(), redistributeFlag);
                context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.BACK_TRACKING);
                return createSuccessProcessResult();
            }
            //卡单的时候先将trans_log表的message更新下
            transLogService.updateTransLogByBizSerials(lendForm.getBizSerial(),result);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult(String.format("查询用户%s放款结果未明，等待重试", uid));
        } catch (Exception e) {
            log.warn(String.format("用户%s的放款订单%s查询结果失败，状态未明", uid, orderNo), e);
        }
        // 设置输入项，进入重试路径
        log.info("查询用户{}在资方{}的放款结果未明，等待重试", uid, bankSupport);
        context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.PAUSED)
                .build();
    }

    private void addRedistributeFlag(QuotaHandleResult lendResult, String redistributeFlag) {
        log.info("LendQueryProcess addRedistributeFlag 添加一键用信标识, redistributeFlag:{}", redistributeFlag);
        Map<String, String> lendExtParam = lendResult.getLendExtParam();
        log.info("LendQueryProcess addRedistributeFlag 添加一键用信标识已有lendExtParam:{}", JSON.toJSONString(lendExtParam));
        if (Objects.isNull(lendExtParam)) {
            lendExtParam = new HashMap<>(2);
            lendExtParam.put(REDISTRIBUTE_FLAG, redistributeFlag);
            lendResult.setLendExtParam(lendExtParam);
            return;
        }
        lendExtParam.put(REDISTRIBUTE_FLAG, redistributeFlag);
        log.info("LendQueryProcess addRedistributeFlag 添加一键用信标识后, lendExtParam:{}", JSON.toJSONString(lendExtParam));
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 保存lpr订单协议相关信息进数据库
     *
     * @param lendTransBo
     * @param rsvmap
     */
    public void saveStageOrderExtendInfo(LendTransBo lendTransBo, QuotaHandleResult lendResult, Map rsvmap) {
        Map paramsMap = new HashMap();
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        if(BankEnum.YGXJCFC.name().equals(lendForm.getBank())){
            return;
        }
        try {
            // LPR浮动费率信息
            LprQueryResult lprResult = fundStandardContractObtainDataService.getLprInfoDefault(lendTransBo);
            if(Optional.ofNullable(lprResult).isPresent()){
                StageOrderExtendInfo stageOrderExtendInfo=StageOrderExtendInfo.builder()
                        .baseRate(lprResult.getBaseRate())
                        .fiveBaseRate(lprResult.getFiveBaseRate())
                        .lprEndDate(lprResult.getLprEndDate())
                        .effDate(lprResult.getEffDate())
                        .fivePublishDate(lprResult.getFivePublishDate())
                        .publishDate(lprResult.getPublishDate())
                        .build();

                paramsMap.put("uid", uid);//用户标识uid
                paramsMap.put("stage_order_no", orderNo);//订单号
                String lendExtParam = "";
                if (lendResult != null) {
                    lendExtParam = JSONObject.toJSONString(lendResult.getLendExtParam());
                }
                paramsMap.put("extend_info", lendExtParam);
                paramsMap.put("rsv1", rsvmap.get("rsv1"));
                paramsMap.put("rsv2", rsvmap.get("rsv2"));
                paramsMap.put("rsv3", rsvmap.get("rsv3"));
                paramsMap.put("rsv4", rsvmap.get("rsv4"));
                paramsMap.put("rsv5", rsvmap.get("rsv5"));
                int count = stageOrderExtendInfoMapper.selectStageOrderExtendInfo(orderNo);
                if (count > 0) {
                    stageOrderExtendInfoMapper.updateStageOrderExtendInfo(paramsMap, stageOrderExtendInfo);
                    log.info("paramsMap={}，stageOrderContractMapper更新从redis中获取的lpr信息,stageOrderExtendInfo={}", paramsMap, stageOrderExtendInfo);
                } else {
                    stageOrderExtendInfoMapper.insertStageOrderExtendInfo(paramsMap, stageOrderExtendInfo);
                    log.info("paramsMap={}，stageOrderContractMapper保存从redis中获取的lpr信息,stageOrderExtendInfo={}", paramsMap, stageOrderExtendInfo);
                }
            }
        } catch (Exception e) {
            log.warn("bank={}，assetId={}，获取redis中lpr费率为异常，mssage={}", lendForm.getBank(), lendForm.getAssetId(), e);
        }
    }
}
