package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.RepayIncomeInfo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.service.repo.RepaymentBillService;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款入账
 * @description: 还款入账
 * @author: wuqingwu
 * @create: 2024/09/23 17:28
 */
@Component
public class RepayIncomeService {


    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private RepayApplyService repayApplyService;
    @Autowired
    private RepaymentBillService repaymentBillService;
    @Autowired
    private LoanCoreClientService loanCoreClientService;

    /**
     * 入账处理
     * @param repayApply 还款申请
     * @param repayTrialRespBoList 试算明细
     */
    public void repayIncome(RepayApply repayApply,List<RepayTrialRespBo> repayTrialRespBoList){
        //查询所有扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApply.getRepayApplyNo());
        //过滤出待处理扣款单
        List<DeductBill> deductFinishedList = deductBillList.stream().filter(item -> item.getDeductStatus().isDeductFinished()).collect(Collectors.toList());
        //不存在，结束
        if(CollectionUtils.isEmpty(deductFinishedList)){
            return;
        }
        //扣款失败的扣款单直接置为入账失败
        deductBillService.batchUpdateRecordStatus(deductFinishedList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .collect(Collectors.toList()),
                DeductStatus.RECORD_FAILED);

        List<DeductBill> deductSuccessBillList = deductFinishedList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());

        //扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }

        //入账
        loanCoreClientService.repayIncome(RepayIncomeInfo.builder()
                .deductBillList(deductSuccessBillList)
                .orderItemList(rebuildOrderInfo(repayApply.getStagePlanItemList(),repayTrialRespBoList))
                .repayApplyNo(repayApply.getRepayApplyNo())
                .uid(repayApply.getUid())
                .build());


        //更新入账成功
        deductBillService.batchUpdateRecordStatus(deductSuccessBillList,DeductStatus.RECORD_SUCCESS);
    }


    /**
     * 构建订单明细
     * @param stagePlanItemList 分期信息
     * @param repayTrialRespBoList 试算结果
     * @return 订单明细
     */
    private List<OrderItemBo>  rebuildOrderInfo(List<RepayApplyStagePlanItem> stagePlanItemList, List<RepayTrialRespBo> repayTrialRespBoList) {
        Map<String, List<RepayApplyStagePlanItem>> orderMap = stagePlanItemList.stream().collect(Collectors.groupingBy(RepayApplyStagePlanItem::getStageOrderNo));
        List<OrderItemBo> orderItemBoList = Lists.newArrayList();
        orderMap.forEach((orderNo,planItemList) -> {
            OrderItemBo orderItemBo = new OrderItemBo();
            orderItemBo.setOrderNo(orderNo);
            orderItemBo.setPlanItemBoList(buildPlanItemList(planItemList,repayTrialRespBoList));
            orderItemBoList.add(orderItemBo);
        });
        return orderItemBoList;

    }

    /**
     * 构建分期
     * @param planItemList 分期
     * @param repayTrialRespBoList 试算结果
     * @return 分期
     */
    private List<PlanItemBo> buildPlanItemList(List<RepayApplyStagePlanItem> planItemList, List<RepayTrialRespBo> repayTrialRespBoList) {
        //还款场景按照分期分组
        Map<String, String> repaySceneByPlanNoMap = repayTrialRespBoList.stream().map(RepayTrialRespBo::getStagePlanTrialResultList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(RepayTrialRespBo.StagePlanTrialResult::getStagePlanNo, RepayTrialRespBo.StagePlanTrialResult::getRepayScene));

        return planItemList.stream().map(item -> {
            PlanItemBo repayTerm = new PlanItemBo();
            repayTerm.setPlanNo(item.getStagePlanNo());
            repayTerm.setRepayScene(repaySceneByPlanNoMap.get(item.getStagePlanNo()));
            return repayTerm;
        }).collect(Collectors.toList());

    }

    /**
     * 入账后更新还款状态
     * 目前只针对单还款单进行处理，如多还款单此处需要添加逻辑
     * @param repayApplyNo 还款申请流水号
     * @return 还款状态
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public RepayStatus dealRepayStatusAfterIncome(String repayApplyNo){
        //查询所有扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyNo);
        if(deductBillList.stream().anyMatch(item -> !item.getDeductStatus().isRepayFinished())){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }

        //实际已扣款金额
        int realDeductAmt = deductBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum();

        //还款申请单
        RepayApply repayApply = repayApplyService.getByBizSerial(repayApplyNo, false);

        //计算还款状态
        RepayStatus repayStatus = getRepayApplyStatus(repayApply.getRepayAmount(),realDeductAmt);

        //更新还款申请单状态
        repayApplyService.updateAmountAndStatus(repayApply.getRepayApplyNo(),realDeductAmt,repayStatus);

        //获取还款单
        List<RepaymentBill> repaymentBillList = repaymentBillService.getByRepayApplyNo(repayApplyNo,false);

        //更新还款单状态
        repaymentBillList.forEach(repaymentBill -> {
            repaymentBillService.updateLeftDeductAmountAndStatus(repaymentBill.getRepaymentBillNo(),realDeductAmt,repayStatus);
        });
        return repayStatus;
    }

    /**
     * 计算还款状态
     * @param repayAmount 还款金额
     * @param realDeductAmt 实际扣款金额
     * @return 还款状态
     */
    private RepayStatus getRepayApplyStatus(Integer repayAmount, int realDeductAmt) {
        if(realDeductAmt >= repayAmount){
            return RepayStatus.SUCCESS;
        }
        if(realDeductAmt > 0){
            return RepayStatus.PART_SUCCESS;
        }
        return RepayStatus.FAILURE;
    }


    /**
     * 扣款TC记账
     * @param repayApply 还款申请
     */
    public void deductIncome(RepayApply repayApply){
        //查询扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApply.getRepayApplyNo())
                .stream().filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS).collect(Collectors.toList());

        //无成功记录直接返回
        if(CollectionUtils.isEmpty(deductBillList)){
            return;
        }

        //通知记账
        loanCoreClientService.deductIncome(repayApply.getUid(),deductBillList);
    }

}
