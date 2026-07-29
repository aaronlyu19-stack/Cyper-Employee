package cn.caijiajia.fundcore.service.fundcore.common.impl.creditfly;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.infrustracture.mq.producer.OrderPayOffProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 *
 * 轻资产信用飞更新stagePlan和stageOrder的service
 * 含部分还款场景
 */
@Service
@SupportBank(value = BankEnum.CREDITFLY,supportBanks = {BankEnum.YQGFUND, BankEnum.SGFQ,BankEnum.JRFUND,BankEnum.ORANGEFUND,
        BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.XHQB, BankEnum.YXHFUND,BankEnum.WXQZC,BankEnum.QMQB,BankEnum.HXHFUND,BankEnum.ORANGEFUNDJJFF,
        BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.HAIERGXJ,BankEnum.XHYFUND,BankEnum.GOMEFUND,
        BankEnum.ZHONGANDAI,BankEnum.XIAOHUIFU,BankEnum.LXJFUND,BankEnum.SMYFUNDV2})
public class CreditFlyOperatorDataService implements IRepayLogService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private OrderPayOffProducer orderPayOffProducer;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {

        //1.查询订单表
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        //2.获取本地stagePlan信息,且与还款请求取交集
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getRepayReq().getStagePlans());
        //判断是否包含部分还款标志
        boolean isRepayPart = Optional.ofNullable(result.getRepayPart()).orElse(Boolean.FALSE);
        //3.调用资方接口获取还款计划
        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(stageOrder);
        List<RepayPlanStoreResult.RepayPlan> repayPlans = repayPlanStoreResult.getPlans();
        //如果是部分还款,则stagePlan以还款计划为依据进行更新
        if (isRepayPart){
            //4.处理还款计划,更新实际还款金额
            for (int i=0; i<stagePlans.size();i++){
                StagePlan updatePlan = new StagePlan();
                StagePlan stagePlan = stagePlans.get(i);
                Optional<RepayPlanStoreResult.RepayPlan> repayPlan = repayPlans.stream().filter(plan -> plan.getStageNo().equals(stagePlan.getStageNo())).findFirst();
                updatePlan.setId(stagePlan.getId());
                if (repayPlan.isPresent() && repayPlan.get().getPaidAmount() != null){
                    updatePlan.setActualAmount(repayPlan.get().getPaidAmount());
                    stagePlanService.updateByPrimaryKeySelective(updatePlan);
                }
            }
            //部分还款不会存在结清情况,直接结束
            return;
        }
        //如果是非部分还款,则按照结清逻辑处理
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        for (int i = 0; i < stagePlans.size(); i++) {
            StagePlan updatePlan = new StagePlan();
            StagePlan stagePlan = stagePlans.get(i);
            updatePlan.setId(stagePlan.getId());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setHbRepaidTime(repayTime);
            Optional<RepayPlanStoreResult.RepayPlan> repayPlan = repayPlans.stream().filter(plan -> plan.getStageNo().equals(stagePlan.getStageNo())).findFirst();
            updatePlan.setId(stagePlan.getId());
            if (repayPlan.isPresent()){
                updatePlan.setActualAmount(repayPlan.get().getPaidAmount());
            }
            stagePlanService.updateByPrimaryKeySelective(updatePlan);
        }
        // 如果还款计划全部结清，则订单结清
        String orderNo = repayTransBo.getRepayReq().getOrderNo();
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
            sendOrderPayOffMessage(orderNo);
        }
    }

    /**
     * 发送轻资产订单结清消息
     * @param orderNo
     */
    private void sendOrderPayOffMessage(String orderNo) {
        orderPayOffProducer.sendOrderPayOffMessage(orderNo);
    }

    @Override
    public String getBank() {
        return BankEnum.CREDITFLY.toString();
    }
}
