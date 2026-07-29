package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author liuchenglong
 * @date 2022/01/04 下午3:46
 */
@Service
public class FundStrandardRepaySuccessService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        if (CollectionUtils.isEmpty(stagePlans)) {
            return;
        }
        StagePlan stagePlan = stagePlans.get(0);
        boolean isSettleAdvance = false;
        if (new Date().before(stagePlan.getRepayDate())) {
            //资方不支持提前还款，暂时不发起信息流
            if (!stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                return;
            }
            //提前结清
            isSettleAdvance = true;
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(repaySuccessInfo.getOrderNo()).andRepayDateGreaterThan(new Date())
                    .andFundEqualTo(repaySuccessInfo.getBank().name());
            stagePlanExample.setOrderByClause("stage_no");
            stagePlans = stagePlanService.selectByExample(stagePlanExample);
        }

        TransLog transLog = createTransLogOrUpdateMerchDate(repaySuccessInfo, stagePlans, stagePlan, isSettleAdvance);

        createRepayBizFlowTask(repaySuccessInfo, stagePlans, transLog.getBizSerial(), transLog.getAmount(), isSettleAdvance);
    }

    private TransLog createTransLogOrUpdateMerchDate(RepaySuccessInfo repaySuccessInfo, List<StagePlan> stagePlans, StagePlan stagePlan, boolean isSettleAdvance) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(repaySuccessInfo.getOrderNo()).andTransTypeEqualTo(TranType.REPAY.toString());
        List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample).stream().filter(transLog ->
                repaySuccessInfo.getStageList().contains(transLog.getEndStage()) && !TransResultStatus.FAILED.name().equals(transLog.getResult())
        ).collect(Collectors.toList());

        TransLog transLog;
        if (CollectionUtils.isEmpty(transLogs)) {
            transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(UUID.randomUUID().toString());
            transLog.setUid(repaySuccessInfo.getUid());
            transLog.setEndStage(stagePlan.getStageNo());
            if (!isSettleAdvance) {
                transLog.setBeginStage(stagePlan.getStageNo());
                transLog.setAmount(stagePlan.getTotalAmount());
            } else {
                transLog.setBeginStage(stagePlans.get(0).getStageNo());
                transLog.setAmount(stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum());
            }
            transLog.setMerchDate(new Date());
            transLog.setStageOrderNo(repaySuccessInfo.getOrderNo());
            transLog.setTransType(TranType.REPAY.toString());
            transLog.setSubTransType(repaySuccessInfo.getBank() + "_" + TranType.REPAY.toString());
            transLog.setResult(TransResultStatus.SUCCESS.toString());
            transLog.setBank(repaySuccessInfo.getBank().name());
            this.transLogService.insertSelective(transLog);
            return transLog;
        }
        transLog = transLogs.get(0);
        TransLog newTransLog = new TransLog();
        newTransLog.setTransSerial(transLog.getTransSerial());
        newTransLog.setResult(TransResultStatus.SUCCESS.toString());
        newTransLog.setMerchDate(new Date());
        transLogService.updateByPrimaryKeySelective(newTransLog);
        return transLog;
    }
}
