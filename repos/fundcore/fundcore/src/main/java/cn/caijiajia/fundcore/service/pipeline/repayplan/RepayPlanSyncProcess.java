package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.TOKEN;

/**
 * 还款计划同步process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 19:46
 * @Version 1.0
 **/
@Slf4j
@Component
public class RepayPlanSyncProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;
    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;
    @Autowired
    private CommonService commonService;
    @Autowired
    private Configs configs;
    @Autowired
    private DistributedLock distributedLock;

    @Resource
    private CreditInfoService creditInfoService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    private ConfigsService configsService;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_SYNC_PLAN, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    /**
     * 还款计划同步
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();

            boolean useLoanCorePlan = configsService.useLoanCorePlan(lendForm.getBank(), lendForm.getAssetId());
            if (useLoanCorePlan) {
                processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.SUCCESS);
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }

            if (commonService.isDarkness(lendForm.getBank())) {
                return createPausedProcessResult(lendForm.getBank() + "资方黑暗期，暂停业务");
            }
            String bank = lendForm.getBank();
            QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
            List<StagePlanBo> planBos = lendForm.getPlanList();
            String applyNo = lendTransBo.getLendProcess().getApplyNo();

            if (configs.getGetBankTokenInfo().containsKey(bank)) {
                String accessToken = commonService.getAccessToken(bank);
                if (StringUtils.isNotBlank(accessToken)) {
                    lendTransBo.getDataJson().put(TOKEN, accessToken);
                } else {
                    return createPausedProcessResult("Token not obtained");
                }
            }

            if (contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(), lendTransBo)) {
                //  放款后上传协议
                processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.LEND.name());
                processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
                processContext.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
            }

            String openId = creditInfoService.obtainFundOpenId(lendTransBo.getCreditInfoCondition());
            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(lendForm.getUid()).orderNo(lendForm.getStageOrderNo()).bank(bank)
                    .applyNo(applyNo)
                    .loanNo(lendTransBo.getLendProcess().getLoanNo())
                    .totalStage(lendForm.getTotalStage())
                    .dataJson(lendTransBo.getDataJson())
                    .actualLendDt(quotaHandleResult.getActualLendDt())
                    .creditNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .lendForm(lendForm)
                    .contractNo(lendTransBo.getLendProcess().getLendResult().getContractNo())
                    .repayPlans(planBos)
                    .loanApplyDate(lendTransBo.getLendProcess().getLendResult().getApplyDate())
                    .bankAccountNo(openId).fundOrderNo(lendTransBo.getLendProcess().getLoanNo())
                    .build();

            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(bank);
            RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                String syncKey = String.format(PLAN_SYNC_PREFIX, lendForm.getStageOrderNo());
                boolean isLocked = distributedLock.tryLock(syncKey);
                if (isLocked) {
                    try {
                        // 落地还款计划
                        stageService.deleteStagePlansByStageOrderNo(lendForm.getStageOrderNo());
                        List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                        if (!CollectionUtils.isEmpty(plans) && plans.size() == lendForm.getTotalStage()) {

                            // 保存还款计划
                            stagePlanService.batchInsertPlan(plans, lendForm);
                            // 设置输入项，重试查询
                            processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.SUCCESS);
                            stagePlanService.checkRepayDayAndRecordError(lendForm.getStageOrderNo(), plans);
                            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                        }
                    } finally {
                        distributedLock.unlock(syncKey);
                    }
                }
                log.warn("{}还款计划返回异常，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
            log.warn("{}未获取到还款计划，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        } catch (Exception e) {
            log.warn("同步还款计划失败，等待重试", e);

            // 设置输入项，重试查询
            processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
