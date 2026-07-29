package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author huchen
 * description: 本息罚结清推送场景
 */
@Slf4j
@Service
public class StandIncomePrincipalInterestDamageFeePreFilter implements StandIncomeNotifyPreFilter {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    protected RepayDetailLogService repayDetailLogService;

    @Autowired
    protected StandIncomeHelper standIncomeHelper;

    @Override
    public List<StandIncomeNotifyContext.StageIncomePlanBo> filter(StandIncomeNotifyContext context) {
        context.getSceneType().add(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF);

        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : context.getIncomeNotify().getNotifyPlans()) {
            if (filterNormalPayOffPlan(notifyPlan)) {
                stageIncomePlanBos.add(buildStageIncomePlanBo(notifyPlan, StandIncomeSceneType.NORMAL_PAY_OFF));
                continue;
            }
            if (filterPriIntDamagePayOffPlan(notifyPlan)) {
                stageIncomePlanBos.add(buildStageIncomePlanBo(notifyPlan, StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF));
                continue;
            }
            // 首先校验是否本息结清 对比资方试算金额 如果满足资方试算金额推送 若满足本息结清，但资方试算异常 也按本息结清推送
            if (filterPriIntPayOffPlan(notifyPlan)) {
                try {
                    StagePlan plan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
                    if (!standIncomeHelper.checkFundPayOff2DebtRepay(plan,context.getIncomeRule()).getLeft()
                            && checkRepayTrialAmount(notifyPlan)) {
                        stageIncomePlanBos.add(buildStageIncomePlanBo(notifyPlan, StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF));
                    }
                } catch (Exception e) {
                    stageIncomePlanBos.add(buildStageIncomePlanBo(notifyPlan, StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF));
                }
            }
        }
        return stageIncomePlanBos;
    }

    /**
     * 校验用户的还款总额 是否覆盖资方本息罚
     *
     * @param notifyPlan
     * @return
     */
    private boolean checkRepayTrialAmount(IncomeNotify.NotifyPlan notifyPlan) {
        String stageOrderNo = notifyPlan.getStageOrderNo();
        Integer stageNo = notifyPlan.getStageNo();
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(stageOrderNo, stageNo);
        int sum = repayDetailLogs.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum();
        Integer repayTrialAmount = getRepayTrialAmount(notifyPlan);
        int totalAmount = sum + notifyPlan.getRealRepayAmount();
        return totalAmount >= repayTrialAmount;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        if (context.isFundConfigCheckFlag()) {
            // 灰度内，资方本息罚结清推送资方入账
            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
            String pushWhenFundSettle = fundConfigFundRepayRule.getFundIncomePushRuleModule().getPushWhenFundSettle();
            return PushRuleEnum.PUSH_WHEN_FUND_PIP_SETTLE.name().equals(pushWhenFundSettle);
        }
        List<String> checkItems = context.getCheckItems();
        return checkItems.contains(RepayCheckEnum.PRINCIPAL_INTEREST_DAMAGE_FEE_PAY_OFF_PUSH_FUND.name());
    }

    @Override
    public PreFilterScene scene() {
        return PreFilterScene.PRINCIPAL_INTEREST_PAY_OFF;
    }

    /**
     * 过滤本息罚结清的分期
     *
     * @param notifyPlan
     * @return
     */
    private boolean filterPriIntDamagePayOffPlan(IncomeNotify.NotifyPlan notifyPlan) {
        return notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                && notifyPlan.getLeftInterest() == 0
                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0 || notifyPlan.getInterest() > 0
                || notifyPlan.getFeeFree() > 0 || notifyPlan.getInterestFree() > 0);
    }

    private boolean filterPriIntPayOffPlan(IncomeNotify.NotifyPlan notifyPlan) {
        return notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                && notifyPlan.getRealRepayAmount() > 0;
    }


    private Integer getRepayTrialAmount(IncomeNotify.NotifyPlan notifyPlan) {
        String stageOrderNo = notifyPlan.getStageOrderNo();
        Integer stageNo = notifyPlan.getStageNo();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        StagePlan plan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        Map<String, Integer> repayTypeMap = getRepayScene(plan, stageNo, order);
        Map<String, String> repayExtParam = Maps.newHashMap();
        repayExtParam.put("settleFlat", "0");
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(order.getFund())
                .loanNo(order.getLoanReceiptNo())
                .orderNo(stageOrderNo)
                .uid(order.getUid())
                .resultMap(repayTypeMap)
                .repayExtParam(repayExtParam)
                .stageNoList(Arrays.asList(stageNo))
                .build();

        JSONObject dataJson = new JSONObject();
        // 获取试算需要的参数
        dataJson.putAll(obtainDataFlowService.obtainDate(order.getFund(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo));

        repayTransBo.setDataJson(dataJson);
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.REPAY_TRIAL, JSON.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }
        return repayTrialResp.getTrialAmount().intValue();
    }

    private Map<String, Integer> getRepayScene(StagePlan plan, Integer stageNo, StageOrder order) {
        Date now = new Date();
        Map<String, Integer> resultMap = new HashMap<>(8);
        int compareValue = DateUtils.compareDate(now, plan.getRepayDate());
        if (order.getTotalStage().equals(stageNo) && compareValue < 0) {
            resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
            resultMap.put(RepayCheckEnum.LAST_STAGE_REPAY_ADVANCE.name(), 1);
        } else {
            switch (compareValue) {
                case -1:// 提前还当期试算
                    resultMap.put(RepayCheckEnum.REPAY_ADVANCE.name(), 1);
                    break;
                case 0:// 还款日走试算
                    resultMap.put(RepayCheckEnum.ON_REPAY_DATE_NEED_REPAY_TRIAL.name(), 1);
                    break;
                case 1:// 逾期走试算
                    resultMap.put(RepayCheckEnum.IN_GRACE_NEED_REPAY_TRIAL.name(), 1);
                    resultMap.put(RepayCheckEnum.OVERDUE.name(), 1);
                    break;
                default:
            }
        }
        resultMap.put(RepayCheckEnum.ALL_SCENES_NEED_REPAY_TRIAL.name(), 1);
        return resultMap;
    }

    public StandIncomeNotifyContext.StageIncomePlanBo buildStageIncomePlanBo(IncomeNotify.NotifyPlan notifyPlan, StandIncomeSceneType sceneType) {
        return StandIncomeNotifyContext.StageIncomePlanBo.builder()
                .stageNo(notifyPlan.getStageNo())
                .notifyPlan(notifyPlan)
                .incomeSceneType(sceneType)
                .build();
    }
}
