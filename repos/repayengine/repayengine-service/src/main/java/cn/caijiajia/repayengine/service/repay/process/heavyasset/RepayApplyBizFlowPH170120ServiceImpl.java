package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillOrderInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentIncomeBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 生成入账单
 * @author: wuqingwu
 * @create: 2024/04/19 10:29
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170120)
public class RepayApplyBizFlowPH170120ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170120;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

        // 所有扣款单列表
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBill.getRepaymentBillNo());

        // 获取扣款成功扣款单列表
        List<DeductBill> deductSuccessBillList = deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus())).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return createSuccessProcessResult();
        }

        RepayTrialBill repayTrialBill = repayTrialService.filterCurrRepatTrialBill(repayTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getCurrentRepaymentBaseBillNo()),repayApplyBo.getCurrentRepaymentBillNo());
        List<RepayTrialV3Resp.StageOrderRepayComponent> orderRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList();


        List<RepaymentIncomeBill> repaymentIncomeBillList = Lists.newArrayList();
        Map<String, List<StagePlanItem>> stagePlanByOrderNoMap = repaymentBill.getStageOrderItemList().stream().collect(Collectors.toMap(StageOrderItem::getStageOrderNo, StageOrderItem::getStagePlanItemList));


        for(RepayTrialV3Resp.StageOrderRepayComponent repayTrialPlanListComponent : orderRepayComponentList){
            Map<String, List<RepayTrialV3Resp.StagePlanRepayComponent>> repayPlanByRepaySceneMap = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getRepayScene));
            List<String> rechargeTypeList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().filter(item -> StringUtils.isNotBlank(item.getRechargeType()))
                    .map(RepayTrialV3Resp.StagePlanRepayComponent::getRechargeType).distinct().collect(Collectors.toList());
            StagePlanItem stagePlanItem = stagePlanByOrderNoMap.get(repayTrialPlanListComponent.getStageOrderNo()).get(0);
            repayPlanByRepaySceneMap.forEach((repayScene,stagePlanRepayComponentList) -> {
                repaymentIncomeBillList.add(RepaymentIncomeBill.builder()
                        .uid(repayApplyBo.getUid())
                        .incomeBillNo(IDUtils.genUUID())
                        .repayApplyNo(repayApplyBo.getRepayApplyNo())
                        .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                        .incomeSeqNo(RepaySceneEnum.valueOf(repayScene).getOrder())
                        .incomeType(IncomeBillTypeEnum.TO_FUND)
                        .synchStatus(IncomeBillSynchStatusEnum.INIT)
                        .incomeStatus(configFunctions.needFundIncomeEarly(stagePlanItem.getAssetBank(),stagePlanItem.getAssetId()) ?
                                RepaymentIncomeBillUtils.getIncomeStatus(rechargeTypeList)
                                : IncomeBillStatusEnum.INCOME_SUCCESS)
                        .assetBank(stagePlanItem.getAssetBank())
                        .assetId(stagePlanItem.getAssetId())
                        .incomeOrderList(buildIncomeOrderList(stagePlanRepayComponentList))
                        .repayScene(repayScene)
                        .build());
            });
        }
        refreshIncomeBillSeq(repaymentIncomeBillList);
        repaymentIncomeBillService.batchSaveIncomeBill(repaymentIncomeBillList);
        return createSuccessProcessResult();

    }

    private List<IncomeBillOrderInfo> buildIncomeOrderList(List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList) {
        Map<String, List<RepayTrialV3Resp.StagePlanRepayComponent>> planListByOrderNoMap = stagePlanRepayComponentList.stream().collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getStageOrderNo));
        List<IncomeBillOrderInfo> incomeBillOrderInfoList = Lists.newArrayList();
        planListByOrderNoMap.forEach((orderNo,planRepayComponentList) -> {
            incomeBillOrderInfoList.add(IncomeBillOrderInfo.builder()
                    .orderNo(orderNo)
                    .planInfoList(planRepayComponentList.stream().map(this::buildPlanList).collect(Collectors.toList()))
                    .build());
        });
        return incomeBillOrderInfoList;
    }


    private IncomeBillOrderInfo.IncomeBillPlanInfo buildPlanList(RepayTrialV3Resp.StagePlanRepayComponent planRepayComponent) {
        return IncomeBillOrderInfo.IncomeBillPlanInfo.builder().planNo(planRepayComponent.getStagePlanNo()).build();
    }


    private void refreshIncomeBillSeq(List<RepaymentIncomeBill> repaymentIncomeBillList) {
        int num = 1;
        repaymentIncomeBillList.sort(Comparator.comparingInt(RepaymentIncomeBill::getIncomeSeqNo));
        for (RepaymentIncomeBill repaymentIncomeBill : repaymentIncomeBillList) {
            repaymentIncomeBill.setIncomeSeqNo(num++);
        }
    }
}
