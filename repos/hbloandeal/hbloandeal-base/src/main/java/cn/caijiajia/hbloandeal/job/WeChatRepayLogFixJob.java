package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.hbloandeal.bo.repay.WeChatLogFixBo;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.service.RepayLogService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.loanproduct.common.constant.LoanProductConstants;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JobInfo(jobName = "WeChatRepayLogFixJob")
@Slf4j
public class WeChatRepayLogFixJob extends JobExecutor {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private TransLogService transLogService;

    @Override
    public JobResult execute(String repayLogInfo) {

        weChatRepayLogFix(repayLogInfo);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void weChatRepayLogFix(String repayLogInfo) {
        WeChatLogFixBo weChatLogFixBo = JSONObject.parseObject(repayLogInfo, WeChatLogFixBo.class);
        if (weChatLogFixBo != null && StringUtils.isNotEmpty(weChatLogFixBo.getBizSerial())) {
            PaymentResultResp resultResp = getPayResult(weChatLogFixBo.getBizSerial());
            RepayLog repayLog = repayLogService.queryByRepayLogId(weChatLogFixBo.getBizSerial());
            updateRepayLogStatus(resultResp.getResult(), repayLog);
        } else if (weChatLogFixBo != null && CollectionUtils.isNotEmpty(weChatLogFixBo.getDateList())) {
            weChatLogFixBo.getDateList().parallelStream().forEach(date -> {
                List<RepayLog> repayLogList = repayLogService.getWeChatUnknownList(date);
                log.info("更新微信还款流水开始执行,date:{}", date);
                if (CollectionUtils.isNotEmpty(repayLogList)) {
                    repayLogList.parallelStream().forEach(repayLog -> {
                        if (BooleanUtils.isNotTrue(repayLog.getIsPack()) || StringUtils.isNotEmpty(repayLog.getParentLogId()) ) {
                            try {
                                PaymentResultResp resultResp = getPayResult(repayLog.getRepayLogId());
                                updateRepayLogStatus(resultResp.getResult(), repayLog);
                            } catch (Exception e) {
                                log.warn("更新微信还款流水失败，repayLogId:{},uid:{}", repayLog.getRepayLogId(), repayLog.getUid());
                            }
                        }
                    });
                }
            });
        }
    }

    private void updateRepayLogStatus(TransResultStatus status, RepayLog repayLog) {
        if (TransResultStatus.SUCCESS.equals(status) || TransResultStatus.FAILED.equals(status)
                || TransResultStatus.LIMIT_FAILED.equals(status)) {
            if (TransResultStatus.SUCCESS.equals(status)) {
                repayLog.setStatus(TransStatusEnum.PAY_SUCCESS.name());
                repayLog.setSuccessAmount(repayLog.getRepayAmount());
            } else {
                repayLog.setStatus(TransStatusEnum.PAY_FAILED.name());
                repayLog.setSuccessAmount(0);
            }
            repayLogService.updateRepayLogStatus(repayLog);
            transLogService.updateLpTransLog(repayLog);
            log.info("更新微信还款流水状态成功，repayLogId:{},status:{}", repayLog.getRepayLogId(), status);
            if (BooleanUtils.isTrue(repayLog.getIsPack())) {
                String parentLogId = repayLog.getParentLogId();
                List<RepayLog> repayLogs = repayLogService.queryByParentLogId(parentLogId);
                if (CollectionUtils.isEmpty(repayLogs)) {
                    return;
                }
                //父还款交易下的所有子还款交易的状态都已更新，则更新父还款交易状态
                boolean sonRepayLogNotUpdated = repayLogs.stream().anyMatch(sonRepayLog -> TransStatusEnum.REPAYMENT_UNKNOWN.name().equals(sonRepayLog.getStatus()));
                if (sonRepayLogNotUpdated) {
                    return;
                }
                RepayLog parentRepayLog = repayLogService.queryByRepayLogId(parentLogId);
                TransStatusEnum parentStatus = TransStatusEnum.PAY_SUCCESS;
                final Integer[] successAmount = {0};
                repayLogs.forEach(repayLog1 -> successAmount[0] = successAmount[0] + LoandealUtils.nvl(repayLog1.getSuccessAmount(), 0));
                if (successAmount[0] == 0) {
                    parentStatus = TransStatusEnum.PAY_FAILED;
                } else if (successAmount[0] > 0 && successAmount[0] < parentRepayLog.getRepayAmount()) {
                    parentStatus = TransStatusEnum.PAY_PART_SUCCESS;
                }

                parentRepayLog.setStatus(parentStatus.name());
                parentRepayLog.setSuccessAmount(successAmount[0]);

                repayLogService.updateRepayLogStatus(parentRepayLog);
                //更新loanproduct的trans_log数据
                transLogService.updateLpTransLog(parentRepayLog);
            }
        }
    }

    private PaymentResultResp getPayResult(String bizSerial) {
        Map<String, String> requestParams = new HashMap<>();
        requestParams.put("bizSerial", bizSerial);
        requestParams.put("forceQuery", String.valueOf(true));
        //以下是默认值
        HttpClientThreadLocal.setConnectTimeout(LoanProductConstants.SYNC_LOG_TIMEOUT);
        HttpClientThreadLocal.setReadTimeout(LoanProductConstants.SYNC_LOG_TIMEOUT);

        return paymentFeignClient.getPaymentResult(requestParams);
    }

}
