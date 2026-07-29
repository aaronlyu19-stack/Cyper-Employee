package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2020-12-25.
 */
@Service
@SupportBank(value = BankEnum.XZTRUST)
public class XzTrustIncomeNotifyService extends IncomeNofityServiceImpl {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 接收到消息，写入还款详情表。还款文件数据从这里面取
     *
     * @param incomeNotify
     * @param notifyPlan   请求参数还款计划
     * @return
     */
    @Override
    public RepayDetailLogWithBLOBs buildRepayDetailLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {

        TransLog transLog = transLogService.selectTransLogByBizSerial(incomeNotify.getBizSerial());

//        String date = DateUtils.dateToString(incomeNotify.getRepaymentDate(), DateStyle.YYYYMMDD);
        RepayDetailLogWithBLOBs repayDetail = new RepayDetailLogWithBLOBs();
        repayDetail.setIncomeSerial(incomeNotify.getBizSerial());
        repayDetail.setStageOrderNo(notifyPlan.getStageOrderNo());
        repayDetail.setStageNo(notifyPlan.getStageNo());
        repayDetail.setStagePlanNo(notifyPlan.getStageOrderNo() + notifyPlan.getStageNo());
        repayDetail.setRepayAmount(notifyPlan.getTotalAmount()); // 分期应还总金额
        repayDetail.setRealRepayAmount(notifyPlan.getRealRepayAmount()); // 分期实还总金额
        repayDetail.setRsvFee1(notifyPlan.getLeftAmount());  // 分期剩余应还金额
        repayDetail.setPrinciple(notifyPlan.getPrinciple()); // 分期应还本金
        repayDetail.setInterest(notifyPlan.getFee()); // 分期应还利息
        repayDetail.setWarrantyFee(notifyPlan.getWarrantyFee()); // 分期应还保费
        repayDetail.setFee(notifyPlan.getInterest());  // 分期应还罚息
        repayDetail.setLateFee(notifyPlan.getLateFee());  // 分期应还滞纳金
        repayDetail.setMerchantFee(notifyPlan.getMerchantFee());  // 还款服务费
        repayDetail.setPrepaymentFee(notifyPlan.getPrepaymentFee());  // 还款提前结清手续费
        // 记录还款时间
//        repayDetail.setRsvFee3(Integer.valueOf(date));
        repayDetail.setCreatedAt(transLog != null ? transLog.getMerchDate() : new Date());
        repayDetail.setFund(order.getFund());
        repayDetail.setAssetId(order.getAssetId());
        repayDetail.setRsvTxt1(JSONObject.toJSONString(notifyPlan));
        return repayDetail;
    }


    @Override
    public List<TransLog> buildTransLog(IncomeNotify incomeNotify, StageOrder order) {
        return null;
    }

    @Override
    public void recordIncomeNotify(IncomeNotify incomeNotify) {


    }

    @Override
    public void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<Integer> payOffPlanNoList = notifyPlans.stream().filter(notifyPlan -> StagePlanStatusEnum.PAY_OFF.name().equals(notifyPlan.getStatus())).map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(payOffPlanNoList)) {
            return;
        }

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());


        if (CollectionUtils.isNotEmpty(payOffPlanNoList)) {
            StagePlan payOffLocalPlan = new StagePlan();
            payOffLocalPlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
            payOffLocalPlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
            stagePlanService.updatePlanByOrderNoAndStageNoList(payOffLocalPlan, incomeNotify.getStageOrderNo(), payOffPlanNoList);
            if (Collections.max(payOffPlanNoList).equals(order.getTotalStage())) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }
    }

}
