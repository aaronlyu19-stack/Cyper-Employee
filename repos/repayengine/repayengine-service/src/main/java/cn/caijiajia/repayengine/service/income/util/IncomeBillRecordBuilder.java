package cn.caijiajia.repayengine.service.income.util;

import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.bo.RepayIncomeBo;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillBgwIncomeComponent;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillExtend;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillIncomeComponent;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/8
 */
public class IncomeBillRecordBuilder {

    private IncomeBillRecordBuilder() {
    }

    public static List<IncomeBill> buildIncomeBillList(RepayApplyBo repayApplyBo, Map<String, BaseDeductBill> deductBillMap, RepayIncomeReq repayIncomeReq, RepayIncomeResp repayIncomeResp) {
        if (CollectionUtils.isEmpty(repayIncomeResp.getRepayDetailBos())) {
            return Lists.newArrayList();
        }

        Map<String, RepayIncomeBo> repayIncomeReqMap = repayIncomeReq.getRepayIncomeBos().stream()
                .collect(Collectors.toMap(RepayIncomeBo::getIncomeSerial, Function.identity()));

        List<IncomeBill> incomeBillList = Lists.newArrayList();
        for (RepayDetailBo repayDetailBo : repayIncomeResp.getRepayDetailBos()) {
            BaseDeductBill baseDeductBill = deductBillMap.get(repayDetailBo.getIncomeDetail());
            Map<String, IncomeOrderTrial> incomeOrderReqMap = repayIncomeReqMap.get(repayDetailBo.getIncomeDetail()).getIncomeOrderTrials().stream()
                    .collect(Collectors.toMap(IncomeOrderTrial::getOrderNo, Function.identity()));
            if (CollectionUtils.isEmpty(repayDetailBo.getRepayDetailPlanList())) {
                continue;
            }
            Map<String, List<RepayDetailBo.RepayDetailPlan>> planDetailMap = repayDetailBo.getRepayDetailPlanList().stream().collect(Collectors.groupingBy(RepayDetailBo.RepayDetailPlan::getOrderNo));
            planDetailMap.forEach((stageOrderNo, planList) -> {
                IncomeOrderTrial incomeOrderReq = incomeOrderReqMap.get(stageOrderNo);

                IncomeBill incomeBill = IncomeBill.builder()
                        .incomeBillNo(repayDetailBo.getIncomeDetail())
                        .uid(repayApplyBo.getUid())
                        .deductBillNo(baseDeductBill.getDeductBillNo())
                        .repayApplyNo(baseDeductBill.getRepayApplyNo())
                        .repaymentBillNo(baseDeductBill.getRepaymentBillNo())
                        .deductSeqNo(baseDeductBill.getDeductSeqNo())
                        .couponAmount(0L)
                        .repayCategory(RepayCategory.STAGE)
                        .repayContractNo(stageOrderNo)
                        .incomeStatus(repayDetailBo.getRepayStatus().name())
                        .deductAmount(NumberUtils.longValue(incomeOrderReq.getRepayAmount()))
                        .incomeAmount(NumberUtils.longValue(planList.stream()
                                .map(RepayDetailBo.RepayDetailPlan::getRealRepayAmount)
                                .filter(Objects::nonNull)
                                .mapToInt(Integer::intValue)
                                .sum()))
                        .incomeComponent(IncomeBillIncomeComponent.builder()
                                .stagePlanList(
                                        planList.stream()
                                                .map(IncomeBillRecordBuilder::buildStagePlanIncomeComponent)
                                                .collect(Collectors.toList())
                                ).build()
                        ).bgwIncomeComponent(IncomeBillBgwIncomeComponent.builder()
                                .bgwStagePlanList(
                                        calcDockingStagePlanRepayComponentList(repayApplyBo).stream()
                                                .map(IncomeBillRecordBuilder::buildDockingStagePlanIncomeComponent)
                                                .collect(Collectors.toList())
                                ).build())
                        .earlySettle(baseDeductBill.fetchExtInfo().getEarlySettle())
                        .incomeTime(TradeUtils.nvl(repayIncomeResp.getIncomeDate(), DateUtil.toDate(LocalDateTime.now())))
                        .extend(new IncomeBillExtend())
                        .build();
                incomeBill.setBgwIncomeAmount((long) incomeBill.getBgwIncomeComponent().getBgwStagePlanList().stream().mapToInt(IncomeBill.StagePlanIncomeComponent::getRealRepayAmount).sum());
                incomeBillList.add(incomeBill);
            });
        }
        return incomeBillList;
    }

    private static List<StagePlanRepayComponent> calcDockingStagePlanRepayComponentList(RepayApplyBo repayApplyBo) {
        List<StagePlanRepayComponent> dockingStagePlanRepayComponentList = repayApplyBo.getStagePlanRepayComponentList();
        if (dockingStagePlanRepayComponentList == null) {
            dockingStagePlanRepayComponentList = Lists.newArrayList();
        }
        return dockingStagePlanRepayComponentList;
    }

    private static IncomeBill.StagePlanIncomeComponent buildStagePlanIncomeComponent(RepayDetailBo.RepayDetailPlan plan) {
        return IncomeBill.StagePlanIncomeComponent.builder()
                .stagePlanNo(plan.getStagePlanNo())
                .stageNo(plan.getStageNo())
                .realRepayAmount(plan.getRealRepayAmount())
                .componentMap(ComponentsEnumConverter.parse(plan))
                .build();
    }

    private static IncomeBill.StagePlanIncomeComponent buildDockingStagePlanIncomeComponent(StagePlanRepayComponent component) {
        IncomeBill.StagePlanIncomeComponent incomeComponent = IncomeBill.StagePlanIncomeComponent.builder()
                .stagePlanNo(component.getStagePlanNo())
                .stageNo(component.getStageNo())
                .componentMap(parse(component.getRepayComponentInfoList()))
                .build();
        incomeComponent.setRealRepayAmount(incomeComponent.getComponentMap().values().stream().mapToInt(Integer::intValue).sum());
        return incomeComponent;
    }

    private static Map<ComponentsEnum, Integer> parse(List<RepayComponentInfo> repayComponentInfoList) {
        if (CollectionUtils.isEmpty(repayComponentInfoList)) {
            return Maps.newHashMap();
        }
        return repayComponentInfoList.stream().collect(Collectors.toMap(RepayComponentInfo::getComponentsEnum, item -> NumberUtils.intValue(item.getRepayAmount())));
    }
}
