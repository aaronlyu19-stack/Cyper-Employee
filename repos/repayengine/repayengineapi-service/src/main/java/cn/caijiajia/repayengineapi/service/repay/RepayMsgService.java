package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.repayengine.common.api.constant.MessageTopic;
import cn.caijiajia.repayengine.common.api.msg.PlanIncomeInfo;
import cn.caijiajia.repayengine.common.api.msg.RepayResultMsg;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.integration.bo.IncomeOrderDetail;
import cn.caijiajia.repayengineapi.integration.bo.IncomePlanDetail;
import cn.caijiajia.repayengineapi.integration.bo.RepayIncomeDetail;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import cn.caijiajia.repayengineapi.producer.RabbitTemplate;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款结果消息
 * @description: 还款结果消息
 * @author: wuqingwu
 * @create: 2024/09/24 18:00
 */
@Component
public class RepayMsgService {

    @Autowired
    private RepayApplyService repayApplyService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RabbitTemplate repayengineApiRabbitTemplate;


    /**
     * 发送还款结果消息
     * @param repayApplyNo 还款申请流水号
     * @param repayIncomeDetailList 入账明细
     */
    @Deprecated
    public void sendRepayResultMsg(String repayApplyNo, List<RepayIncomeDetail> repayIncomeDetailList) {
        RepayApply repayApply = repayApplyService.getByBizSerial(repayApplyNo, true);
        RepayResultMsg repayResultMsg = RepayResultMsg.builder().build();
        modelMapper.map(repayApply,repayResultMsg);

        List<PlanIncomeInfo> planIncomeInfoList = ConvertUtil.convertByMapper(repayIncomeDetailList, PlanIncomeInfo.class, modelMapper);
        repayResultMsg.setPlanIncomeInfoList(planIncomeInfoList);
        repayResultMsg.setOrderNoList(repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList()));
        repayResultMsg.setPlanNoList(repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStagePlanNo).distinct().collect(Collectors.toList()));
        repayengineApiRabbitTemplate.sendMessage(MessageTopic.EXCHANGE_REPAY_RESULT,null,repayResultMsg);
    }

    /**
     * 发送还款结果消息
     * @param repayApplyNo 还款流水号
     * @param incomeDetailList 入账明细
     */
    public void sendResultMsg(String repayApplyNo, List<IncomeOrderDetail> incomeDetailList) {
        RepayApply repayApply = repayApplyService.getByBizSerial(repayApplyNo, true);
        RepayResultMsg repayResultMsg = RepayResultMsg.builder().build();
        modelMapper.map(repayApply,repayResultMsg);

        repayResultMsg.setPlanIncomeInfoList(refreshPlanIncome(incomeDetailList));
        repayResultMsg.setOrderNoList(repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList()));
        repayResultMsg.setPlanNoList(repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStagePlanNo).distinct().collect(Collectors.toList()));
        repayengineApiRabbitTemplate.sendMessage(MessageTopic.EXCHANGE_REPAY_RESULT,null,repayResultMsg);
    }

    /**
     * 分期维度还款入账明细
     * @param incomeDetailList 入账明细
     * @return 分期维度还款入账明细
     */
    private List<PlanIncomeInfo> refreshPlanIncome(List<IncomeOrderDetail> incomeDetailList) {
        if(CollectionUtils.isEmpty(incomeDetailList)){
            return Lists.newArrayList();
        }
        //扣款流水号维度，一个扣款流水号可以入账多笔订单
        List<PlanIncomeInfo> planIncomeInfos = Lists.newArrayList();
        Map<String, List<IncomeOrderDetail>> incomeDetailBydeductBillNoMap = incomeDetailList.stream().collect(Collectors.groupingBy(IncomeOrderDetail::getDeductBillNo));
        for (Map.Entry<String, List<IncomeOrderDetail>> e : incomeDetailBydeductBillNoMap.entrySet()) {
            String deductBillNo = e.getKey();
            List<IncomeOrderDetail> incomeDetails = e.getValue();
            //订单维度
            Map<String, List<IncomeOrderDetail>> incomeDetailByOrderNoMap = incomeDetails.stream().collect(Collectors.groupingBy(IncomeOrderDetail::getStageOrderNo));
            for (Map.Entry<String, List<IncomeOrderDetail>> entry : incomeDetailByOrderNoMap.entrySet()) {
                String orderNo = entry.getKey();
                List<IncomeOrderDetail> orderIncomeDetails = entry.getValue();
                List<IncomePlanDetail> incomePlanDetails = orderIncomeDetails.stream().map(IncomeOrderDetail::getPlanDetailList).flatMap(Collection::stream).collect(Collectors.toList());
                List<PlanIncomeInfo> planIncomeInfoList = RepayMapping.INSTANCE.convertPlanIncomes(incomePlanDetails);
                planIncomeInfoList.forEach(item -> {
                    item.setStageOrderNo(orderNo);
                    item.setDeductBillNo(deductBillNo);
                });
                if(CollectionUtils.isNotEmpty(planIncomeInfoList)){
                    planIncomeInfos.addAll(planIncomeInfoList);
                }
            }
        }
        return planIncomeInfos;
    }
}
