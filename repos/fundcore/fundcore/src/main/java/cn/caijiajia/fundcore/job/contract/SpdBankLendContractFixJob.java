package cn.caijiajia.fundcore.job.contract;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.repair.contract.SpdBankLendContractRepairService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @desc ：浦发放款协议修复任务
 * @auth ：majc
 * @date ：2024/3/13
 **/
@Slf4j
@JobInfo(jobName = "spdBankLendContractFixJob")
public class SpdBankLendContractFixJob extends JobExecutor {

    @Autowired
    private SpdBankLendContractRepairService spdBankLendContractRepairService;

    @Override
    public JobResult execute(String json) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SPDBANK.name());
            spdBankLendContractRepairService.repair(json);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("浦发放款协议异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
