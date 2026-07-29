package cn.caijiajia.fundcore.job.afterloan;

import cn.caijiajia.fundcore.bo.afterloan.AfterLoanFileBo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandAfterLoanFileHandler;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author : majunchi
 * create at:  2022/11/14  18:06
 * @description: 贷后文件，通用入口
 */
@Slf4j
@JobInfo(jobName = "fundStandAfterLoanFileJob")
public class FundStandAfterLoanFileJob extends JobExecutor {


    @Autowired
    private FundStandAfterLoanFileHandler fundStandAfterLoanFileHandler;

    @Override
    public JobResult execute(String externalData) {
        try {
            AfterLoanFileBo afterLoanFileBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), AfterLoanFileBo.class);
            DbKeyThreadlocalStore.setBankThreadLocal(afterLoanFileBo.getBank());
            fundStandAfterLoanFileHandler.execute(afterLoanFileBo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();

        }
    }

}
