package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.sync.plan.SyncPlanToLocalFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 还款成功后同步资方还款计划
 *
 * @author zengxiaojie
 */
@Service
public class FundStandardOutRepayDoneSyncPlanProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private SyncPlanToLocalFactory syncPlanToLocalFactory;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Autowired
    private StagePlanService stagePlanService;

    private static List<String> COMPONENT_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL.name(),
            ComponentsEnum.FEE.name(),
            ComponentsEnum.INTEREST.name(),
            ComponentsEnum.AMOUNT.name());

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:repay:sync:%s";

    private Logger logger = LoggerFactory.getLogger(FundStandardOutRepayDoneSyncPlanProcess.class);


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(new JSONObject());
            }

            // 设置入账明细
            setIncomeDetail(repayTransBo, repayTransBo.getRepayResult());

            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

            JSONObject jsonObject = Optional.ofNullable(repayTransBo.getDataJson()).orElseGet(JSONObject::new);
            jsonObject.put("currentRepayAmountDetail", repayTransBo.getRepayResult().getAmountDetails());
            jsonObject.put("repaymentType", repayTransBo.getRepaymentType());
            jsonObject.put("stagePlansWithBlobs", stagePlanService.getStagePlansWithBlobs(repayTransBo.getOrderNo(), repayTransBo.getStageNoList()));
            jsonObject.put("bizFlowBizSerial", repayTransBo.getBizSerial());

            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(stageOrder.getUid())
                    .orderNo(repayTransBo.getOrderNo())
                    .bank(bank)
                    .assetId(stageOrder.getAssetId())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .totalStage(stageOrder.getTotalStage())
                    .dataJson(jsonObject)
                    .applyNo(stageOrder.getTransSerial())
                    .lendForm(LendForm.builder().stageOrderNo(repayTransBo.getOrderNo()).build())
                    .build();

            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(bank);
            RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                String syncKey = String.format(PLAN_SYNC_PREFIX, repayTransBo.getOrderNo());
                boolean isLocked = distributedLock.tryLock(syncKey);
                if (isLocked) {
                    try {
                        //更新还款计划
                        List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                        if (!CollectionUtils.isEmpty(plans)) {
                            plans.sort(Comparator.comparing(repayPlan -> repayPlan.getStageNo()));
                            syncPlanToLocalFactory.sysStagePlan(plans, repayTransBo);

                            // 二清还款计划 还款成功更新应还
                            try {
                                clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
                            } catch (Exception e) {
                                logger.warn("还款成功,二清数据处理异常,请求参数:{}, {}", bank, JSONObject.toJSONString(repayTransBo));
                            }

                            return createSuccessProcessResult();
                        }
                    } finally {
                        distributedLock.unlock(syncKey);
                    }
                }
            }
            logger.warn("{}未获取到还款计划，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
        } catch (Exception e) {
            logger.warn("同步还款计划异常", e);
        }
        return createPausedProcessResult("未获取到还款计划，等待重试,请求参数");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 设置入账明细
     * 由于客账要求，实还分期 与 应还分期要一致，所以实还分期还需要包含【未来期】，即未还款的分期，成份都为0
     */
    private void setIncomeDetail(RepayTransBo repayTransBo, RepayResult repayResult) {

        if (repayResult.getRepayExts() == null) {
            return;
        }

        Map<String, String> exts = repayResult.getRepayExts();
        List<PreRepayResp.AmountDetail> components = Lists.newArrayList();

        // 设置最小期实还成份
        Integer minStage = repayTransBo.getStageNoList().stream().min(Integer::compareTo).get();
        COMPONENT_LIST.forEach(component -> {
            components.add(buildAmountDetail(minStage, component, exts));
        });

        // 未来期实还
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getOrderNo());

        stagePlans.stream().filter(stagePlan -> stagePlan.getStageNo() > minStage).forEach(stagePlan -> {
            COMPONENT_LIST.forEach(component -> {
                components.add(buildAmountDetail(stagePlan.getStageNo(), component, null));
            });
        });

        repayResult.setAmountDetails(components);
    }

    private PreRepayResp.AmountDetail buildAmountDetail(Integer stage, String repayBalanceType, Map<String, String> repayExt) {
        Integer amount = Optional.ofNullable(repayExt).map(ext -> new BigDecimal(ext.getOrDefault(repayBalanceType, "0")).intValue()).orElse(0);
        return PreRepayResp.AmountDetail.builder()
                .stage(stage)
                .repayBalanceType(repayBalanceType)
                .amount(amount)
                .build();
    }

}
