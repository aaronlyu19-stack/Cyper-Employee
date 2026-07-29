package cn.caijiajia.fundcore.job.fix.incomeNotify;

import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author 黄士民
 * @date 2026/6/4 09:45
 */
@JobInfo
public class FocusLoanXdWdbEntryNotifyRePushJob extends JobExecutor {

    @Autowired
    protected FundCoreService fundCoreService;

    @Override
    public JobResult execute(String jobScheduleId, String externalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FOCUS_LOAN_XD.name());
            EntryNotifyDto entryNotifyDto = JSONObject.parseObject(externalData, EntryNotifyDto.class);
            fundCoreService.entryNotify(entryNotifyDto);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
