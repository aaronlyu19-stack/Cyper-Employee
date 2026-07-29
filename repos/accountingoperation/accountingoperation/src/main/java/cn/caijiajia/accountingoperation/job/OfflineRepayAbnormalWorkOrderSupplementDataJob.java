package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.bizflow.offlinerepay.OfflineRepayResultProcess;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveInfoService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo
public class OfflineRepayAbnormalWorkOrderSupplementDataJob extends JobExecutor {

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private ChargeOffService chargeOffService;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private OfflineRepayReserveInfoService reserveInfoService;

    @Autowired
    private OfflineRepayResultProcess offlineRepayResultProcess;

    @Override
    public JobResult execute(String externalData) {
        log.info("修复线下还款入账和销帐数据开始！！externalData:{}", externalData);
        long startTime = System.currentTimeMillis();
        if (StringUtils.isNotBlank(externalData)) {
            String[] dataArray = externalData.split("&");
            boolean processChargeUp = true;//是否处理挂帐信息
            if (dataArray.length > 1) {
                if ("false".equals(dataArray[1])) {
                    processChargeUp = false;
                }
            }
            String workOrderNoString = dataArray[0];
            String[] workOrderNos = workOrderNoString.split(",");
            if (workOrderNos.length > 0) {
                for (String workOrderNo : workOrderNos) {
                    try {
                        OfflineRepayWorkOrderWithBLOBs workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
                        if (workOrder == null) {
                            log.warn("没有找到工单信息！！");
                            continue;
                        }
                        // 预约单是否已经生成了线下还款工单号
                        OfflineRepayReserveProcess offlineRepayReserveProcesses = reserveInfoService.finReserveInfoByWorkOrderNo(workOrderNo);
                        offlineRepayService.offlineRepaySupplementDataNew(workOrder);
                        log.info("进行销帐处理！！");
                        chargeOffService.offlineRepayAbnormalWorkOrderSupplementDataNew(workOrder,offlineRepayReserveProcesses);
                        if (offlineRepayReserveProcesses != null) {
                            workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
                            offlineRepayResultProcess.handleResult(offlineRepayReserveProcesses, workOrder);
                        }
                    } catch (Exception e) {
                        log.info("修复入账销帐数据异常！！", e);
                    }
                }
            }
        }
        long endTime = System.currentTimeMillis();
        log.info("修复线下还款入账和销帐数据结束！！耗时:{}", endTime - startTime);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
