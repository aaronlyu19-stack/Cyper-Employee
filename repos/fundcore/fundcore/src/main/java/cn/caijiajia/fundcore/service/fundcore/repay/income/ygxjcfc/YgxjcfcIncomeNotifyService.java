package cn.caijiajia.fundcore.service.fundcore.repay.income.ygxjcfc;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.channel.YillionRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNofityServiceImpl;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-04-26.
 */
@Service
@SupportBank(value = BankEnum.YGXJCFC)
public class YgxjcfcIncomeNotifyService extends IncomeNofityServiceImpl {

    @Autowired
    private YillionRepayTrialService yillionRepayTrialService;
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
        Integer fee2 = 0;
        String onLine = "ONLINE";
        Date now = new Date();
        JSONObject extJson = JSONObject.parseObject(incomeNotify.getExt());
        if (extJson != null && extJson.containsKey("online") && Boolean.FALSE.equals(extJson.getBoolean("online"))) {
            onLine = "OFFLINE";
        }

        // 判断入账通知的时间是否有跨天
        StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());

        // 只要是结清，都调用资方试算接口
        if (order.getTotalStage().equals(notifyPlan.getStageNo())
                && DateUtils.compareDate(stagePlan.getHbRepaidTime() != null ? stagePlan.getHbRepaidTime() : incomeNotify.getRepaymentDate(), stagePlan.getRepayDate()) < 0) {
            fee2 = yillionRepayTrialService.getRepayTrial(incomeNotify.getStageOrderNo());


            // 如果存在跨天通知，判断还款时间和当前时间是否一致，不一致以当前时间更新还呗还款时间
            if (DateUtils.compareDate(stagePlan.getHbRepaidTime() != null ? stagePlan.getHbRepaidTime() : incomeNotify.getRepaymentDate(), now) != 0) {
                StagePlan plan = new StagePlan();
                plan.setHbRepaidTime(now);

                List<Integer> integerList = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
                stagePlanService.updatePlanByOrderNoAndStageNoList(plan, order.getStageOrderNo(), integerList);
            }
        }


        if (fee2 == null) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }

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
        repayDetail.setCreatedAt(now);
        repayDetail.setRsvFee2(fee2);
        // 线上线下标志
        repayDetail.setRsvTxt1(onLine);
        repayDetail.setFund(order.getFund());
        repayDetail.setAssetId(order.getAssetId());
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

    }
}
