package cn.caijiajia.repayengine.service.route.decisionroute.repaychannel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.calendar.ICalendarService;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.route.decisionroute.DecisionRouteFactCreator;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款渠道选择决策，输入项构建器
 *
 * @author liMingLiang
 * @date 2021/1/5
 */
@Slf4j
@Service
public class RepayChannelStrategyInputAssembler {

    @Autowired
    protected FundConfig fundConfig;
    @Autowired
    private ICalendarService calendarService;

    /**
     * 计算并返回蚁盾输入项
     */
    public Map<String, Object> assembleFacts(RepayApplyBo repayApplyBo,List<PayToolItem> payToolItemList, List<StagePlanItem> stagePlanItemList, RepayTrialBill repayTrialBill, BankStageOrderBo bankStageOrderBo, List<StageOrderWrapper> stageOrderWrapperList) {
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        StagePlanItem stagePlanItem = stagePlanItemList.stream()
                .min(Comparator.comparing(StagePlanItem::getRepaymentDate))
                .orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND));
        boolean planAllPayOff = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .map(RepayTrialV3Resp.StagePlanRepayComponent::getPlanAllPayOff)
                .allMatch(BooleanUtils::isTrue);
        boolean anyBgStagePlanListPayOff = anyBgStagePlanListPayOff(stagePlanItemList, bankStageOrderBo.getStagePlans());
        String assetKey = stagePlanItem.getAssetBank().name() + Constant.MIDDLE_LINE_SPLIT_CHAR + stagePlanItem.getAssetId();

        Map<String, Object> routeFacts = Maps.newHashMap();
        routeFacts.put(RouteFactConstants.ASSET_BANK, stagePlanItem.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, stagePlanItem.getAssetId());
        routeFacts.put(RouteFactConstants.UID, repayApplyBo.getUid());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, getPayType(payToolItemList));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, planAllPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, stagePlanItemList.stream()
                .map(planItem -> stagePlanMap.get(planItem.getStagePlanNo()))
                .anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_ALL_COMPONENTS,  stagePlanItemList.stream()
                .map(planItem -> stagePlanMap.get(planItem.getStagePlanNo()))
                .anyMatch(DecisionRouteFactCreator::calcDownAllAmount));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, anyBgStagePlanListPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlanItem.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME, fundConfig.getIsOverdueLimitTime(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, fundConfig.getCompensator(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROJECT_IS_END, fundConfig.checkProjectEnd(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_BUSINESS_TYPE, stagePlanItem.getBusinessType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_ORDER_NO, stagePlanItem.getStageOrderNo());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY, false);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_EARLY_SETTLE, repayTrialBill.getEarlySettle());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_WORK_DAY, calendarService.checkFundcoreWorkDayConf(stagePlanItem.getAssetBank(), DateUtil.toShortDateString()));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_BOTH_WARRANTYFEE_ORDER, BooleanUtils.isTrue(stagePlanItem.getBothWarrantyFeeOrder()));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_FLAG, getDeductFlag(bankStageOrderBo,stagePlanItemList));
        return routeFacts;
    }

    private String getDeductFlag(BankStageOrderBo bankStageOrderBo, List<StagePlanItem> stagePlanItemList) {
        if(bankStageOrderBo == null){
            return null;
        }
        if (CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, bankStageOrderBo.getOrderNo());
        }

        List<BankStagePlanBo> repayStagePlanList = bankStageOrderBo.getStagePlans().stream()
                .filter(t -> stagePlanItemList.stream().anyMatch(t2 -> t2.getStageNo() == t.getStageNo()) && StringUtils.isNotBlank(t.getDeductFlag()))
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(repayStagePlanList) || repayStagePlanList.get(0) == null){
            return null;
        }
        return repayStagePlanList.get(0).getDeductFlag();

    }


    /**
     * 计算并返回蚁盾输入项
     */
    public Map<String, Object> assembleFactsBill(PayToolItem payToolItem, RepayTrialPlanListComponent repayTrialPlanListComponent, Map<String, StageOrderContext> stageOrderContextMap, List<StageOrderWrapper> stageOrderWrapperList) {
        List<StagePlanRepayComponent> stagePlanRepayComponentList = repayTrialPlanListComponent.getStagePlanRepayComponentList();
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        Map<String, StageOrderContext.StagePlanContext> stagePlanContextMap = stageOrderContextMap.values().stream()
                .map(StageOrderContext::getStagePlanContextList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderContext.StagePlanContext::getStagePlanNo, Function.identity()));
        StageOrderWrapper.StagePlan stagePlan = stagePlanRepayComponentList.stream()
                .map(item -> stagePlanMap.get(item.getStagePlanNo()))
                .min(Comparator.comparing(StageOrderWrapper.StagePlan::getRepaymentDate))
                .orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND));
        boolean planAllPayOff = stagePlanRepayComponentList.stream()
                .map(item -> stagePlanContextMap.get(item.getStagePlanNo()))
                .map(StageOrderContext.StagePlanContext::getPlanAllPayOff)
                .allMatch(BooleanUtils::isTrue);
        boolean anyBgStagePlanListPayOff = anyBgStagePlanListPayOff(stagePlanRepayComponentList, stagePlanContextMap);
        String assetKey = repayTrialPlanListComponent.getAssetBank().name() + Constant.MIDDLE_LINE_SPLIT_CHAR + repayTrialPlanListComponent.getAssetId();

        Map<String, Object> routeFacts = Maps.newHashMap();
        routeFacts.put(RouteFactConstants.ASSET_BANK, repayTrialPlanListComponent.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, repayTrialPlanListComponent.getAssetId());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payToolItem.getPayType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, planAllPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, stagePlanRepayComponentList.stream()
                .map(planItem -> stagePlanMap.get(planItem.getStagePlanNo()))
                .anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, anyBgStagePlanListPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlan.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME, fundConfig.getIsOverdueLimitTime(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, fundConfig.getCompensator(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROJECT_IS_END, fundConfig.checkProjectEnd(assetKey));
        return routeFacts;
    }

    private boolean anyBgStagePlanListPayOff(List<StagePlanRepayComponent> stagePlanRepayComponentList, Map<String, StageOrderContext.StagePlanContext> stagePlanContextMap) {
        return stagePlanRepayComponentList.stream()
                .map(item -> stagePlanContextMap.get(item.getStagePlanNo()))
                .map(StageOrderContext.StagePlanContext::getFundPayOff)
                .anyMatch(BooleanUtils::isTrue);
    }

    private boolean anyBgStagePlanListPayOff(List<StagePlanItem> stagePlanItemList, List<BankStagePlanBo> stagePlans) {
        return stagePlans.stream()
                .filter(t -> stagePlanItemList.stream().anyMatch(t2 -> t2.getStageNo() == t.getStageNo()))
                .anyMatch(item -> StagePlanStatusEnum.PAY_OFF.name().equals(item.getFundStatus()));
    }

    private String getPayType(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0).getPayType().name();
    }
}
