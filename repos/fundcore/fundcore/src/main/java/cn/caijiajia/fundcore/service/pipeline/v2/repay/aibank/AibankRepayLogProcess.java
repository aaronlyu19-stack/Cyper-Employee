package cn.caijiajia.fundcore.service.pipeline.v2.repay.aibank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 还款日志处理
 * @Author wangjingyuan
 * @Date 2019-06-05 15:35
 * @Version 1.0
 **/
@Slf4j
@Service
public class AibankRepayLogProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ApplicationContext applicationContext;


    /**
     * 还款transLog处理
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            // 获取资方返回的分期还款金额明细
            List<RepayResult.RepayStagePlan> repayStagePlanList = repayTransBo.getRepayResult().getRepayStagePlanList();
            // 更新还款日志
            repayStagePlanList.forEach(repayStagePlan -> updateTransLog(repayTransBo, repayStagePlan));

            /*CreditAvailableLimitBo creditAvailableLimitBo = new CreditAvailableLimitBo();
            creditAvailableLimitBo.setUid(repayTransBo.getUid());
            creditAvailableLimitBo.setCreditOperateType(CreditOperateType.CREDIT_RECOVERY);
            creditAvailableLimitBo.setAmount(new BigDecimal(String.valueOf(repayTransBo.getAmount())));
            log.info("bank:{},发送可用额度变更事件：{}",repayTransBo.getBank(),JSONObject.toJSONString(creditAvailableLimitBo));
            applicationContext.publishEvent(new CreditAvailableLimitEvent<>(repayTransBo.getBank(),creditAvailableLimitBo));*/
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("还款结果日志更新失败", e);
            return createPausedProcessResult("还款结果日志更新失败");
        }
    }

    private void updateTransLog(RepayTransBo repayTransBo, RepayResult.RepayStagePlan repayStagePlan) {
        // 还款成功的期数
        List<Integer> planNos = repayTransBo.getStageNoList();
        // 这个bizSerial必须跟创建还款日志流水的那个bizSerial保持一致
        String bizSerial = repayTransBo.getOrderNo() + planNos.get(planNos.size()-1) + "-" + planNos.get(planNos.size()-1);
        log.info("百信更新还款日志--bizSerial:{}",bizSerial);
        TransLog transLogByBizSerial = transLogService.findTransLogByBizSerial(bizSerial);
        if (repayTransBo.getStageNoList().contains(repayStagePlan.getStageNo()) && transLogByBizSerial != null ) {
            if (transLogByBizSerial.getResult().equals("FAILED") || transLogByBizSerial.getResult().equals("SUCCESS")) {
                log.info("updateTransLog bizSerial={} is finished status={}", bizSerial, transLogByBizSerial.getResult());
                return;
            }
            RepayResult repayResult = repayTransBo.getRepayResult();
            TransLog updateTransLog = new TransLog();
            if (repayResult.getStatus() == StatusEnum.SUCCESS) {
                updateTransLog.setResult(TransResultStatus.SUCCESS.toString());
                BigDecimal repayTotalAmt = null;
                if (planNos.size()>1){
                    // 提前结清的金额
                    repayTotalAmt = repayTransBo.getRepayTrialResp().getTrialAmount();
                }else{
                    // 单期的金额
                    repayTotalAmt = repayStagePlan.getRepaidTotalAmt();
                }
                updateTransLog.setAmount(repayTotalAmt.intValue());
            } else {
                updateTransLog.setResult(TransResultStatus.FAILED.toString());
            }
            Optional.ofNullable(repayResult.getRetCode()).ifPresent(retCode -> updateTransLog.setRespCode(repayResult.getRetCode()));
            Optional.ofNullable(repayResult.getRetMsg()).ifPresent(retMsg -> {
                updateTransLog.setRespInfo(JSONObject.toJSONString(repayResult));
                updateTransLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
            });
            updateTransLog.setMerchDate(new Date());
            transLogService.updateTransLogByBizSerial(updateTransLog, bizSerial);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
