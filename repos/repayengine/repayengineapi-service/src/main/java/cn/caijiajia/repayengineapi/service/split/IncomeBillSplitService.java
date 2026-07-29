package cn.caijiajia.repayengineapi.service.split;

import cn.caijiajia.feecalculator.common.constant.RepaySceneEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillSynchStatusEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillTypeEnum;
import cn.caijiajia.repayengineapi.bo.IncomeBillOrderInfo;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.bo.RepaymentIncomeBill;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.repo.RepaymentIncomeBillService;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 入账单拆分
 * @description: 入账单拆分
 * @author: wuqingwu
 * @create: 2024/09/06 14:29
 */
@Component
public class IncomeBillSplitService {

    @Autowired
    private RepaymentIncomeBillService repaymentIncomeBillService;

    /**
     * 创建入账单并保存
     * @param repaymentBill 还款单
     * @param repayTrialRespBoList 试算结果
     */
    public void createIncomeBillAndSave(RepaymentBill repaymentBill, List<RepayTrialRespBo> repayTrialRespBoList){
        List<RepaymentIncomeBill>  repaymentIncomeBillList = createIncomeBill(repaymentBill,repayTrialRespBoList);
        repaymentIncomeBillService.batchSaveIncomeBill(repaymentIncomeBillList);
    }

    /**
     * 拆分入账单
     * @param repaymentBill 还款单
     * @param repayTrialRespBoList 试算结果
     * @return 入账单列表
     */
    public List<RepaymentIncomeBill> createIncomeBill(RepaymentBill repaymentBill, List<RepayTrialRespBo> repayTrialRespBoList){

        List<RepaymentIncomeBill> repaymentIncomeBillList = Lists.newArrayList();
        Map<String, List<RepayTrialRespBo.StagePlanTrialResult>> byRepaySceneMap = repayTrialRespBoList.stream().map(RepayTrialRespBo::getStagePlanTrialResultList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(RepayTrialRespBo.StagePlanTrialResult::getRepayScene));

        byRepaySceneMap.forEach((repayScene,stagePlanTrialResultList) ->{
            repaymentIncomeBillList.add(RepaymentIncomeBill.builder()
                    .uid(repaymentBill.getUid())
                    .incomeBillNo(IDUtils.genUUID())
                    .repayApplyNo(repaymentBill.getRepayApplyNo())
                    .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                    .incomeSeqNo(RepaySceneEnum.valueOf(repayScene).getOrder())
                    .incomeType(IncomeBillTypeEnum.TO_FUND)
                    .synchStatus(IncomeBillSynchStatusEnum.SYNCH_SUCCESS)
                    .incomeStatus(IncomeBillStatusEnum.INCOME_SUCCESS)
                    .assetBank(repaymentBill.getAssetBank())
                    .assetId(repaymentBill.getAssetId())
                    .incomeOrderList(buildIncomeOrderList(stagePlanTrialResultList))
                    .repayScene(repayScene)
                    .build());
        });
        return repaymentIncomeBillList;
    }

    /**
     * 构建入账单订单明细
     * @param stagePlanRepayComponentList 订单信息
     * @return 订单明细
     */
    private List<IncomeBillOrderInfo> buildIncomeOrderList(List<RepayTrialRespBo.StagePlanTrialResult> stagePlanRepayComponentList) {
        Map<String, List<RepayTrialRespBo.StagePlanTrialResult>> planListByOrderNoMap = stagePlanRepayComponentList.stream().collect(Collectors.groupingBy(RepayTrialRespBo.StagePlanTrialResult::getStageOrderNo));
        List<IncomeBillOrderInfo> incomeBillOrderInfoList = com.google.common.collect.Lists.newArrayList();
        planListByOrderNoMap.forEach((orderNo,planRepayComponentList) -> {
            incomeBillOrderInfoList.add(IncomeBillOrderInfo.builder()
                    .orderNo(orderNo)
                    .planInfoList(planRepayComponentList.stream().map(this::buildPlanList).collect(Collectors.toList()))
                    .build());
        });
        return incomeBillOrderInfoList;
    }


    /**
     * 构建入账单分期信息
     * @param planRepayComponent 分期信息
     * @return 分期明细
     */
    private IncomeBillOrderInfo.IncomeBillPlanInfo buildPlanList(RepayTrialRespBo.StagePlanTrialResult planRepayComponent) {
        return IncomeBillOrderInfo.IncomeBillPlanInfo.builder().planNo(planRepayComponent.getStagePlanNo()).build();
    }
}
