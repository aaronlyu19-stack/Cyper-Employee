package cn.caijiajia.repayengine.service.income.util;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.service.income.repository.dto.IncomeBill;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillExtend;
import cn.caijiajia.repayengine.service.income.repository.dto.billextend.IncomeBillIncomeComponent;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.feignclient.model.tfc.IncomeBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import com.google.common.collect.Lists;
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
public class IncomeBillRecordV3Builder {

    private IncomeBillRecordV3Builder() {
    }

    public static List<IncomeBill> buildIncomeBillList(RepayApplyBo repayApplyBo, Map<String, DeductBill> deductBillMap, RepayIncomeReqFeign repayIncomeReqFeign, RepayIncomeResp repayIncomeResp) {
        Map<String, IncomeBoFeign> incomeBoFeignMap = repayIncomeReqFeign.getRepayIncomeBos().stream()
                .collect(Collectors.toMap(IncomeBoFeign::getExtBizOrderId, Function.identity()));

        List<IncomeBill> incomeBillList = Lists.newArrayList();
        for (RepayDetailBo repayDetailBo : repayIncomeResp.getRepayDetailBos()) {
            DeductBill deductBill = deductBillMap.get(repayDetailBo.getIncomeDetail());
            Map<String, IncomeOrderTrialFeign> incomeOrderTrialFeignMap = incomeBoFeignMap.get(repayDetailBo.getIncomeDetail()).getIncomeOrderTrialList().stream()
                    .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));
            if (CollectionUtils.isEmpty(repayDetailBo.getRepayDetailPlanList())) {
                continue;
            }
            Map<String, List<RepayDetailBo.RepayDetailPlan>> planDetailMap = repayDetailBo.getRepayDetailPlanList().stream().collect(Collectors.groupingBy(RepayDetailBo.RepayDetailPlan::getOrderNo));
            planDetailMap.forEach((stageOrderNo, planList) -> {
                IncomeOrderTrialFeign incomeOrderTrialFeign = incomeOrderTrialFeignMap.get(stageOrderNo);

                IncomeBill incomeBill = IncomeBill.builder()
                        .incomeBillNo(repayDetailBo.getIncomeDetail())
                        .uid(repayApplyBo.getUid())
                        .deductBillNo(deductBill.getDeductBillNo())
                        .repayApplyNo(deductBill.getRepayApplyNo())
                        .repaymentBillNo(deductBill.getRepaymentBillNo())
                        .deductSeqNo(deductBill.getDeductSeqNo())
                        .couponAmount(0L)
                        .repayCategory(RepayCategory.STAGE)
                        .repayContractNo(stageOrderNo)
                        .incomeStatus(repayDetailBo.getRepayStatus().name())
                        .deductAmount(NumberUtils.longValue(incomeOrderTrialFeign.getRepayAmount()))
                        .incomeAmount(NumberUtils.longValue(planList.stream()
                                .map(RepayDetailBo.RepayDetailPlan::getRealRepayAmount)
                                .filter(Objects::nonNull)
                                .mapToInt(Integer::intValue)
                                .sum()))
                        .incomeComponent(IncomeBillIncomeComponent.builder()
                                .stagePlanList(
                                        planList.stream()
                                                .map(IncomeBillRecordV3Builder::buildStagePlanIncomeComponent)
                                                .collect(Collectors.toList())
                                ).build()
                        )
                        .earlySettle(deductBill.fetchExtInfo().getEarlySettle())
                        .incomeTime(TradeUtils.nvl(repayIncomeResp.getIncomeDate(), DateUtil.toDate(LocalDateTime.now())))
                        .extend(new IncomeBillExtend())
                        .build();
                incomeBillList.add(incomeBill);
            });
        }
        return incomeBillList;
    }

    private static IncomeBill.StagePlanIncomeComponent buildStagePlanIncomeComponent(RepayDetailBo.RepayDetailPlan plan) {
        return IncomeBill.StagePlanIncomeComponent.builder()
                .stagePlanNo(plan.getStagePlanNo())
                .stageNo(plan.getStageNo())
                .realRepayAmount(plan.getRealRepayAmount())
                .componentMap(ComponentsEnumConverter.parse(plan))
                .build();
    }

}
