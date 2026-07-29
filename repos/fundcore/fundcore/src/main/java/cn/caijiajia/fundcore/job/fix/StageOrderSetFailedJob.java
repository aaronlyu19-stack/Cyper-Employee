package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.setResult.SetResultReq;
import cn.caijiajia.fundcore.bo.setResult.SetResultResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.SetResultService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * 放款订单置失败任务
 * @description 通过传入参数实现通过执行任务的方式将放款单置失败
 * @author bazhandao
 * @date 2023-05-04
 */
@Slf4j
@JobInfo(jobName = "stageOrderSetFailedJob")
public class StageOrderSetFailedJob extends JobExecutor {

    @Resource
    private SetResultService setResultService;

    @Resource
    private StageOrderService stageOrderService;

    /**
     * 执行放款卡单置失败任务
     * @description 入参格式：资方编码,放款单号
     * 例：（英文逗号分割,每行一条）
     * CZBANK,CH202303241000011
     * RIZHAOBANK,CH202303241000010
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            log.error("任务入参为空,externalData={}", externalData);
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE,JobCodeMessages.FAIL_MESSAGE);
        }
        String [] lines = externalData.split("\n");
        for (String str : lines) {
            if (StringUtils.isBlank(str)) {
                continue;
            }
            String [] arr = str.trim().split(",");
            if (arr.length == 2) {
                doExecute(arr[0], arr[1]);
            } else {
                log.warn("非法参数,不是（资方编码,放款单号）格式, line={}", str);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE,JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 对每一行执行置失败操作
     *
     * @author bazhandao
     * @date 2023-05-04
     * @param bank
     * @param stageOrderNo
     */
    public void doExecute(String bank, String stageOrderNo) {
        log.info("放款卡单直失败,bank={}, stageOrderNo={}", bank, stageOrderNo);
        if (isValidBank(bank)) {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            StageOrder stageOrder = stageOrderService.getStageOrderByOrderAndFund(stageOrderNo, bank);
            if (stageOrder == null || !StageOrderStatus.UNKNOWN.name().equalsIgnoreCase(stageOrder.getHbStatus())) {
                log.warn("放款订单不存在或状态不是UNKNOWN,stageOrderNo={},bank={}", stageOrderNo, bank);
                return;
            }
            SetResultReq resultReq = new SetResultReq();
            resultReq.setBank(bank);
            resultReq.setBizSerialList(Collections.singletonList(stageOrder.getBizSerial()));
            resultReq.setMessage("放款卡单直失败(" + stageOrderNo + ")");
            resultReq.setOperator("stageOrderSetFailedJob");
            resultReq.setStatus(StageOrderStatus.FAILED.name());
            SetResultResp resultResp = setResultService.setResult(resultReq);
            log.info("放款卡单直失败执行结果:{},{},{}", resultResp.getCode(), resultResp.getMessage(), resultResp.getData());
        } else {
            log.warn("放款卡单直失败,资方不存在,bank={}, stageOrderNo={}", bank, stageOrderNo);
        }
    }

    /**
     * 判断是否是合法的资方
     * @author bazhandao
     * @date 2023-05-04
     * @param bank
     * @return
     */
    private boolean isValidBank(String bank) {
        for (BankEnum value : BankEnum.values()) {
            if (value.name().equals(bank)){
                return true;
            }
        }
        return false;
    }

}
