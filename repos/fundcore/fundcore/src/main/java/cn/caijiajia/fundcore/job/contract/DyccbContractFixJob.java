package cn.caijiajia.fundcore.job.contract;


import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;

/**
 * 东营修复协议补传job
 *
 * @Author yuboyang
 * @Date 2022-08-25 11:03
 * @Version 1.0
 **/
@Slf4j
@Service
@JobInfo(jobName = "dyccbContractFixJob")
public class DyccbContractFixJob extends JobExecutor {

    @Autowired
    private DyccbRechargeFixService dyccbRechargeFixService;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (StringUtils.isNotEmpty(externalData)) {
                ArrayList<String> strings = Lists.newArrayList(Splitter.on(",").split(externalData));
                Date Dt = DateUtils.stringToDate(strings.get(3), "yyyyMMdd");
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYCCB.name());
                dyccbRechargeFixService.transferFix(strings.get(0), strings.get(1), Lists.newArrayList(Splitter.on("=").split(strings.get(2))), Dt);
            }

        } catch (Exception e) {
            log.warn("东营修复协议补传异常", e);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
