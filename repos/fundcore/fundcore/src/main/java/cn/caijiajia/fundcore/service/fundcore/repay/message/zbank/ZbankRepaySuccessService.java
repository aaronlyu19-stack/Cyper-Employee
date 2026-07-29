package cn.caijiajia.fundcore.service.fundcore.repay.message.zbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 众邦还款成功处理
 *
 * @Author wangjingyuan
 * @Date 2019-08-20 15:47
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.ZBANK)
public class ZbankRepaySuccessService extends AbstractRepaySuccessService {

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StagePlanMapper stagePlanMapper;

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
            stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        }

        TransLog transLog = createTransLogOrUpdateMerchDate(repaySuccessInfo, stagePlans, stagePlan, isSettleAdvance);

        createRepayBizFlowTask(repaySuccessInfo, stagePlans, transLog.getBizSerial(), transLog.getAmount(), isSettleAdvance);
    }

    private TransLog createTransLogOrUpdateMerchDate(RepaySuccessInfo repaySuccessInfo, List<StagePlan> stagePlans, StagePlan stagePlan, boolean isSettleAdvance) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(repaySuccessInfo.getOrderNo()).andTransTypeEqualTo(TranType.REPAY.toString());
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample).stream().filter(transLog ->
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
        } else {
            transLog = transLogs.get(0);
            TransLog newTransLog = new TransLog();
            newTransLog.setTransSerial(transLog.getTransSerial());
            newTransLog.setResult(TransResultStatus.SUCCESS.toString());
            newTransLog.setMerchDate(new Date());
            transLogService.updateByPrimaryKeySelective(newTransLog);
        }
        return transLog;
    }


}
